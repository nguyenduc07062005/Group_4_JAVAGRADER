package com.group4.javagrader.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.group4.javagrader.dto.GradingDetailPayload;
import com.group4.javagrader.entity.Assignment;
import com.group4.javagrader.entity.Problem;
import com.group4.javagrader.entity.Submission;
import com.group4.javagrader.entity.SubmissionStatus;
import com.group4.javagrader.grading.config.AssignmentConfig;
import com.group4.javagrader.grading.config.ProblemExecutionConfig;
import com.group4.javagrader.grading.core.context.GradingContext;
import com.group4.javagrader.grading.core.pipeline.GradingPipeline;
import com.group4.javagrader.grading.modules.execution.CompilationStep;
import com.group4.javagrader.grading.modules.execution.ProblemExecutionStep;
import com.group4.javagrader.grading.modules.scoring.FinalScoreStep;
import com.group4.javagrader.grading.modules.scoring.ScoreCalculator;
import com.group4.javagrader.grading.modules.validation.StructureValidationStep;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class LocalJavaGradingEngine {

    private final ObjectMapper objectMapper;

    public LocalJavaGradingEngine(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public GradingRunResult grade(Assignment assignment, Submission submission) {
        if (submission.getWorkspacePath() == null || submission.getWorkspacePath().isBlank()) {
            List<String> logs = List.of("Workspace path is missing for submission " + submission.getId() + ".");
            return new GradingRunResult(
                    SubmissionStatus.FAILED_COMPILE,
                    null,
                    "Submission workspace is missing, so grading could not start.",
                    emptyDetailJson(logs),
                    joinLogs(logs)
            );
        }

        Path workspaceDirectory = Path.of(submission.getWorkspacePath());
        List<Path> sourceFiles = listSourceFiles(workspaceDirectory);

        GradingContext context = new GradingContext();
        context.setStudentId(submission.getStudentId());
        context.setAssignmentCode(assignment.getAssignmentCode());
        context.setRawZip(submission.getStoragePath() == null ? null : Path.of(submission.getStoragePath()));
        context.setWorkingDirectory(workspaceDirectory);
        context.setAssignmentConfig(buildAssignmentConfig(assignment));
        context.getMetadata().put("sourceFiles", sourceFiles);

        GradingPipeline pipeline = new GradingPipeline()
                .addStep(new StructureValidationStep())
                .addStep(new CompilationStep())
                .addStep(new ProblemExecutionStep())
                .addStep(new FinalScoreStep(new ScoreCalculator()));
        pipeline.execute(context);

        if (!context.isValid()) {
            return new GradingRunResult(
                    SubmissionStatus.FAILED_COMPILE,
                    null,
                    joinLogs(context.getLogs()),
                    emptyDetailJson(context.getLogs()),
                    joinLogs(context.getLogs())
            );
        }

        boolean failedTests = Boolean.TRUE.equals(context.getMetadata().get("hasFailedTests"));
        Double finalScore = (Double) context.getMetadata().get("finalScore");
        GradingDetailPayload detailPayload = (GradingDetailPayload) context.getMetadata().get("detailPayload");
        String detailJson = serializePayload(detailPayload, context.getLogs());
        String summary = failedTests
                ? "Compilation completed, but one or more configured test cases did not pass."
                : "Compilation and configured test cases completed successfully.";

        return new GradingRunResult(
                failedTests ? SubmissionStatus.FAILED_TESTS : SubmissionStatus.DONE,
                finalScore,
                summary,
                detailJson,
                joinLogs(context.getLogs())
        );
    }

    private AssignmentConfig buildAssignmentConfig(Assignment assignment) {
        AssignmentConfig config = new AssignmentConfig();
        config.setAssignmentCode(assignment.getAssignmentCode());
        config.setMode(assignment.getMode());
        config.setOutputComparison(assignment.getNormalizationRules());
        config.setRequiredFiles(assignment.getProblems().stream()
                .map(problem -> problem.getEntryPoint() + ".java")
                .distinct()
                .toList());
        config.setWeights(Map.of(
                "logic", assignment.getLogicWeight(),
                "oop", assignment.getOopWeight()
        ));
        config.setProblems(assignment.getProblems().stream()
                .map(this::toProblemExecutionConfig)
                .toList());
        return config;
    }

    private ProblemExecutionConfig toProblemExecutionConfig(Problem problem) {
        ProblemExecutionConfig config = new ProblemExecutionConfig();
        config.setTitle(problem.getTitle());
        config.setDescription(problem.getDescription());
        config.setEntryPoint(problem.getEntryPoint());
        config.setLogicWeight(problem.getLogicWeight());
        config.setOopWeight(problem.getOopWeight());

        JsonNode rawConfig = parseProblemConfig(problem.getConfigJson());
        config.setArgs(readStringList(rawConfig.path("args")));
        if (rawConfig.hasNonNull("expectedStdoutContains")) {
            config.setExpectedStdoutContains(rawConfig.path("expectedStdoutContains").asText());
        }
        if (rawConfig.hasNonNull("expectedExitCode")) {
            config.setExpectedExitCode(rawConfig.path("expectedExitCode").asInt());
        }
        if (rawConfig.hasNonNull("timeoutSeconds")) {
            config.setTimeoutSeconds(rawConfig.path("timeoutSeconds").asLong());
        }
        JsonNode oopRulesNode = rawConfig.path("oopRules");
        if (oopRulesNode.isObject()) {
            config.setOopRules(objectMapper.convertValue(oopRulesNode, ProblemExecutionConfig.OopRuleConfig.class));
        }

        List<ProblemExecutionConfig.ExecutionTestCase> testCases = extractTestCases(rawConfig);
        config.setTestCases(testCases);
        config.setTestCaseCount(testCases.isEmpty() ? problem.getTestCaseCount() : testCases.size());
        return config;
    }

    private JsonNode parseProblemConfig(String configJson) {
        if (configJson == null || configJson.isBlank()) {
            return objectMapper.createObjectNode();
        }
        try {
            JsonNode node = objectMapper.readTree(configJson);
            return node != null && node.isObject() ? node : objectMapper.createObjectNode();
        } catch (IOException exception) {
            return objectMapper.createObjectNode();
        }
    }

    private List<ProblemExecutionConfig.ExecutionTestCase> extractTestCases(JsonNode rawConfig) {
        JsonNode testCasesNode = rawConfig.path("testCases");
        if (!testCasesNode.isArray() || testCasesNode.isEmpty()) {
            return List.of(buildLegacyTestCase(rawConfig));
        }

        List<ProblemExecutionConfig.ExecutionTestCase> testCases = new ArrayList<>();
        int index = 1;
        for (JsonNode testCaseNode : testCasesNode) {
            ProblemExecutionConfig.ExecutionTestCase testCase =
                    objectMapper.convertValue(testCaseNode, ProblemExecutionConfig.ExecutionTestCase.class);
            if (testCase.getId() == null || testCase.getId().isBlank()) {
                testCase.setId("TC-" + String.format("%02d", index));
            }
            if (testCase.getArgs() == null) {
                testCase.setArgs(new ArrayList<>());
            }
            if (testCase.getTimeoutSeconds() <= 0) {
                testCase.setTimeoutSeconds(5L);
            }
            testCases.add(testCase);
            index++;
        }
        return testCases;
    }

    private ProblemExecutionConfig.ExecutionTestCase buildLegacyTestCase(JsonNode rawConfig) {
        ProblemExecutionConfig.ExecutionTestCase testCase = new ProblemExecutionConfig.ExecutionTestCase();
        testCase.setId("TC-01");
        testCase.setArgs(readStringList(rawConfig.path("args")));
        if (rawConfig.hasNonNull("stdin")) {
            testCase.setStdin(rawConfig.path("stdin").asText());
        }
        if (rawConfig.hasNonNull("expectedStdout")) {
            testCase.setExpectedStdout(rawConfig.path("expectedStdout").asText());
        }
        if (rawConfig.hasNonNull("expectedStdoutContains")) {
            testCase.setExpectedStdoutContains(rawConfig.path("expectedStdoutContains").asText());
        }
        if (rawConfig.hasNonNull("expectedExitCode")) {
            testCase.setExpectedExitCode(rawConfig.path("expectedExitCode").asInt());
        }
        if (rawConfig.hasNonNull("timeoutSeconds")) {
            testCase.setTimeoutSeconds(rawConfig.path("timeoutSeconds").asLong());
        }
        testCase.setWeightPercent(100);
        return testCase;
    }

    private List<String> readStringList(JsonNode node) {
        if (!node.isArray() || node.isEmpty()) {
            return new ArrayList<>();
        }
        List<String> values = new ArrayList<>();
        for (JsonNode item : node) {
            values.add(item.asText());
        }
        return values;
    }

    private List<Path> listSourceFiles(Path workspaceDirectory) {
        if (workspaceDirectory == null || !Files.exists(workspaceDirectory)) {
            return List.of();
        }
        try (var walk = Files.walk(workspaceDirectory)) {
            return walk.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".java"))
                    .sorted()
                    .toList();
        } catch (IOException exception) {
            return new ArrayList<>();
        }
    }

    private String serializePayload(GradingDetailPayload payload, List<String> pipelineLogs) {
        GradingDetailPayload safePayload = payload == null ? new GradingDetailPayload() : payload;
        if (safePayload.getLogLines().isEmpty()) {
            safePayload.setLogLines(new ArrayList<>(pipelineLogs));
        }
        try {
            return objectMapper.writeValueAsString(safePayload);
        } catch (IOException exception) {
            return emptyDetailJson(pipelineLogs);
        }
    }

    private String emptyDetailJson(List<String> pipelineLogs) {
        GradingDetailPayload payload = new GradingDetailPayload();
        payload.setLogLines(new ArrayList<>(pipelineLogs));
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (IOException exception) {
            return "{}";
        }
    }

    private String joinLogs(List<String> logs) {
        return String.join(System.lineSeparator(), logs);
    }

    public record GradingRunResult(SubmissionStatus status,
                                   Double score,
                                   String summary,
                                   String detailJson,
                                   String detailText) {
    }
}
