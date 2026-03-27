package com.group4.javagrader.grading.modules.execution;

import com.group4.javagrader.dto.GradingDetailPayload;
import com.group4.javagrader.dto.ReportDto;
import com.group4.javagrader.entity.AssignmentMode;
import com.group4.javagrader.grading.config.AssignmentConfig;
import com.group4.javagrader.grading.config.ProblemExecutionConfig;
import com.group4.javagrader.grading.core.context.GradingContext;
import com.group4.javagrader.grading.core.pipeline.PipelineStep;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ProblemExecutionStep implements PipelineStep {

    private static final Pattern PACKAGE_PATTERN =
            Pattern.compile("(?m)^\\s*package\\s+([a-zA-Z_][\\w.]*)\\s*;");
    private static final Pattern CLASS_DECLARATION_PATTERN =
            Pattern.compile("(?m)^\\s*(public\\s+)?(abstract\\s+)?(class|record)\\s+[A-Za-z_][\\w]*\\b");
    private static final Pattern INHERITANCE_PATTERN =
            Pattern.compile("\\b(class|record)\\s+[A-Za-z_][\\w]*\\s+(extends|implements)\\s+[A-Za-z_][\\w<>,\\s]*");
    private static final Pattern OVERRIDE_PATTERN =
            Pattern.compile("(?m)^\\s*@Override\\b");
    private static final Pattern PUBLIC_FIELD_PATTERN =
            Pattern.compile("(?m)^\\s*public\\s+(?!static\\s+final\\b)(?!class\\b)(?!interface\\b)(?!enum\\b)(?!record\\b)[\\w<>,\\[\\]\\?\\s]+\\s+([A-Za-z_][\\w]*)\\s*(=|;)");

    @Override
    @SuppressWarnings("unchecked")
    public void process(GradingContext context) {
        AssignmentConfig assignmentConfig = context.getAssignmentConfig();
        Path compiledOutputDirectory = context.getCompiledOutputDirectory();
        if (assignmentConfig == null) {
            context.invalidate("Problem execution cannot run without assignment configuration.");
            return;
        }
        if (compiledOutputDirectory == null || !Files.exists(compiledOutputDirectory)) {
            context.invalidate("Problem execution cannot run because compilation output is missing.");
            return;
        }

        List<Path> sourceFiles = (List<Path>) context.getMetadata().get("sourceFiles");
        if (sourceFiles == null || sourceFiles.isEmpty()) {
            context.invalidate("Problem execution cannot run because source files were not recorded.");
            return;
        }

        GradingDetailPayload payload = new GradingDetailPayload();
        List<ReportDto.ProblemBreakdown> problemBreakdowns = new ArrayList<>();
        List<ReportDto.TestCaseResult> testCases = new ArrayList<>();
        List<ReportDto.OopViolation> oopViolations = new ArrayList<>();
        List<String> logs = new ArrayList<>();

        int totalTestCases = 0;
        int passedTestCases = 0;
        double totalLogicMax = 0.0d;
        double achievedLogic = 0.0d;
        double totalOopMax = 0.0d;
        double achievedOop = 0.0d;

        List<ProblemExecutionConfig> problems = assignmentConfig.getProblems();
        int problemCount = problems.isEmpty() ? 1 : problems.size();
        double problemMaxScore = 10.0d / problemCount;
        double oopCreditFactor = calculateOopCredit(assignmentConfig.getMode(), problems, sourceFiles, oopViolations);

        for (ProblemExecutionConfig problem : problems) {
            List<WeightedExecutionCase> executionCases = normalizeTestCases(problem);
            totalTestCases += executionCases.size();

            double logicMax = problemMaxScore * problem.getLogicWeight();
            double oopMax = problemMaxScore * problem.getOopWeight();
            totalLogicMax += logicMax;
            totalOopMax += oopMax;

            int passedCasesForProblem = 0;
            int passedWeight = 0;
            for (WeightedExecutionCase executionCase : executionCases) {
                ExecutionResult result = executeTestCase(
                        problem,
                        executionCase.testCase(),
                        sourceFiles,
                        compiledOutputDirectory,
                        assignmentConfig.getOutputComparison()
                );
                logs.addAll(result.logLines());
                if (result.passed()) {
                    passedCasesForProblem++;
                    passedTestCases++;
                    passedWeight += executionCase.weightPercent();
                }

                testCases.add(new ReportDto.TestCaseResult(
                        executionCase.testCase().getId(),
                        result.timeout() ? "TIMEOUT" : result.passed() ? "PASS" : "FAIL",
                        result.expectedText(),
                        result.actualText(),
                        executionCase.weightPercent()
                ));
            }

            double passRatio = executionCases.isEmpty() ? 0.0d : passedWeight / 100.0d;
            double logicScore = logicMax * passRatio;
            double oopScore = oopMax * passRatio * oopCreditFactor;
            achievedLogic += logicScore;
            achievedOop += oopScore;

            problemBreakdowns.add(new ReportDto.ProblemBreakdown(
                    problem.getTitle(),
                    problem.getDescription(),
                    round(logicScore + oopScore),
                    round(problemMaxScore)
            ));
            logs.add("[EXECUTE] Problem " + problem.getEntryPoint() + " passed "
                    + passedCasesForProblem + " of " + executionCases.size() + " testcase(s).");
        }

        payload.setProblems(problemBreakdowns);
        payload.setTestCases(testCases);
        payload.setOopViolations(oopViolations);
        payload.setLogLines(logs);
        payload.setPassedTestCases(passedTestCases);
        payload.setTotalTestCases(totalTestCases);

        context.getMetadata().put("detailPayload", payload);
        context.getMetadata().put("hasFailedTests", passedTestCases < totalTestCases);
        context.getPhaseScores().put("logic", totalLogicMax == 0.0d ? 100.0d : (achievedLogic / totalLogicMax) * 100.0d);
        context.getPhaseScores().put("oop", totalOopMax == 0.0d ? 100.0d : (achievedOop / totalOopMax) * 100.0d);
        context.log("[EXECUTE] Passed " + passedTestCases + " of " + totalTestCases + " testcase(s).");
    }

    private double calculateOopCredit(AssignmentMode mode,
                                      List<ProblemExecutionConfig> problems,
                                      List<Path> sourceFiles,
                                      List<ReportDto.OopViolation> oopViolations) {
        if (mode != AssignmentMode.OOP) {
            return 1.0d;
        }

        OopRuleSummary rules = summarizeOopRules(problems);
        SourceAnalysis analysis = analyzeSources(sourceFiles);
        int passedChecks = 0;
        int activeChecks = 0;

        if (rules.minClassCount() > 0) {
            activeChecks++;
            if (analysis.classCount() >= rules.minClassCount()) {
                passedChecks++;
            } else {
                oopViolations.add(new ReportDto.OopViolation(
                        "Class decomposition",
                        "Expected at least " + rules.minClassCount() + " classes or records but found " + analysis.classCount() + ".",
                        "Minor",
                        -0.5d
                ));
            }
        }

        if (rules.requirePackageDeclaration()) {
            activeChecks++;
            if (analysis.hasPackageDeclaration()) {
                passedChecks++;
            } else {
                oopViolations.add(new ReportDto.OopViolation(
                        "Package organization",
                        "No package declaration was detected in the source set.",
                        "Minor",
                        -0.5d
                ));
            }
        }

        if (rules.forbidPublicFields()) {
            activeChecks++;
            if (analysis.publicFieldNames().isEmpty()) {
                passedChecks++;
            } else {
                oopViolations.add(new ReportDto.OopViolation(
                        "Encapsulation",
                        "Public fields detected: " + String.join(", ", analysis.publicFieldNames()),
                        "Major",
                        -1.0d
                ));
            }
        }

        if (rules.requireInheritance()) {
            activeChecks++;
            if (analysis.hasInheritance()) {
                passedChecks++;
            } else {
                oopViolations.add(new ReportDto.OopViolation(
                        "Inheritance or interface usage",
                        "No extends/implements usage was detected in the submitted source set.",
                        "Major",
                        -1.0d
                ));
            }
        }

        if (rules.requireOverrideAnnotation()) {
            activeChecks++;
            if (analysis.hasOverrideAnnotation()) {
                passedChecks++;
            } else {
                oopViolations.add(new ReportDto.OopViolation(
                        "Polymorphic override",
                        "No @Override annotation was detected in the submitted source set.",
                        "Minor",
                        -0.5d
                ));
            }
        }

        if (activeChecks == 0) {
            return 1.0d;
        }

        return passedChecks / (double) activeChecks;
    }

    private OopRuleSummary summarizeOopRules(List<ProblemExecutionConfig> problems) {
        boolean hasExplicitRules = problems.stream()
                .map(ProblemExecutionConfig::getOopRules)
                .anyMatch(this::hasExplicitOopRules);

        int minClassCount = hasExplicitRules ? 0 : 2;
        boolean requirePackageDeclaration = !hasExplicitRules;
        boolean forbidPublicFields = false;
        boolean requireInheritance = false;
        boolean requireOverrideAnnotation = false;

        for (ProblemExecutionConfig problem : problems) {
            ProblemExecutionConfig.OopRuleConfig rules = problem.getOopRules();
            if (rules == null) {
                continue;
            }
            if (rules.getMinClassCount() != null) {
                minClassCount = Math.max(minClassCount, rules.getMinClassCount());
            }
            if (Boolean.TRUE.equals(rules.getRequirePackageDeclaration())) {
                requirePackageDeclaration = true;
            }
            if (Boolean.TRUE.equals(rules.getForbidPublicFields())) {
                forbidPublicFields = true;
            }
            if (Boolean.TRUE.equals(rules.getRequireInheritance())) {
                requireInheritance = true;
            }
            if (Boolean.TRUE.equals(rules.getRequireOverrideAnnotation())) {
                requireOverrideAnnotation = true;
            }
        }

        return new OopRuleSummary(
                minClassCount,
                requirePackageDeclaration,
                forbidPublicFields,
                requireInheritance,
                requireOverrideAnnotation
        );
    }

    private boolean hasExplicitOopRules(ProblemExecutionConfig.OopRuleConfig rules) {
        return rules != null
                && (rules.getMinClassCount() != null
                || rules.getRequirePackageDeclaration() != null
                || rules.getForbidPublicFields() != null
                || rules.getRequireInheritance() != null
                || rules.getRequireOverrideAnnotation() != null);
    }

    private SourceAnalysis analyzeSources(List<Path> sourceFiles) {
        int classCount = 0;
        boolean hasPackageDeclaration = false;
        boolean hasInheritance = false;
        boolean hasOverrideAnnotation = false;
        List<String> publicFieldNames = new ArrayList<>();

        for (Path sourceFile : sourceFiles) {
            try {
                String source = Files.readString(sourceFile);
                classCount += countMatches(CLASS_DECLARATION_PATTERN, source);
                hasPackageDeclaration = hasPackageDeclaration || PACKAGE_PATTERN.matcher(source).find();
                hasInheritance = hasInheritance || INHERITANCE_PATTERN.matcher(source).find();
                hasOverrideAnnotation = hasOverrideAnnotation || OVERRIDE_PATTERN.matcher(source).find();
                collectPublicFieldNames(source, publicFieldNames);
            } catch (IOException ignored) {
                // Keep analysis best-effort so grading can continue.
            }
        }

        return new SourceAnalysis(
                classCount,
                hasPackageDeclaration,
                hasInheritance,
                hasOverrideAnnotation,
                publicFieldNames
        );
    }

    private int countMatches(Pattern pattern, String source) {
        Matcher matcher = pattern.matcher(source);
        int count = 0;
        while (matcher.find()) {
            count++;
        }
        return count;
    }

    private void collectPublicFieldNames(String source, List<String> publicFieldNames) {
        Matcher matcher = PUBLIC_FIELD_PATTERN.matcher(source);
        while (matcher.find() && publicFieldNames.size() < 5) {
            publicFieldNames.add(matcher.group(1));
        }
    }

    private List<WeightedExecutionCase> normalizeTestCases(ProblemExecutionConfig problem) {
        List<ProblemExecutionConfig.ExecutionTestCase> rawCases = problem.getTestCases();
        if (rawCases == null || rawCases.isEmpty()) {
            rawCases = List.of(buildFallbackTestCase(problem));
        }

        double totalDeclaredWeight = rawCases.stream()
                .map(ProblemExecutionConfig.ExecutionTestCase::getWeightPercent)
                .filter(weight -> weight != null && weight > 0)
                .mapToInt(Integer::intValue)
                .sum();

        List<WeightedExecutionCase> normalizedCases = new ArrayList<>();
        int assignedWeight = 0;
        for (int index = 0; index < rawCases.size(); index++) {
            ProblemExecutionConfig.ExecutionTestCase testCase = rawCases.get(index);
            if (testCase.getId() == null || testCase.getId().isBlank()) {
                testCase.setId("TC-" + String.format("%02d", index + 1));
            }
            if (testCase.getArgs() == null) {
                testCase.setArgs(new ArrayList<>());
            }
            if (testCase.getTimeoutSeconds() <= 0) {
                testCase.setTimeoutSeconds(problem.getTimeoutSeconds() > 0 ? problem.getTimeoutSeconds() : 5L);
            }

            int weightPercent;
            if (index == rawCases.size() - 1) {
                weightPercent = 100 - assignedWeight;
            } else if (totalDeclaredWeight > 0) {
                Integer rawWeight = testCase.getWeightPercent();
                double share = rawWeight == null || rawWeight <= 0 ? 0.0d : rawWeight / totalDeclaredWeight;
                weightPercent = (int) Math.round(share * 100.0d);
            } else {
                weightPercent = 100 / rawCases.size();
            }
            weightPercent = Math.max(0, Math.min(weightPercent, 100 - assignedWeight));
            assignedWeight += weightPercent;
            normalizedCases.add(new WeightedExecutionCase(testCase, weightPercent));
        }

        if (!normalizedCases.isEmpty() && assignedWeight < 100) {
            WeightedExecutionCase lastCase = normalizedCases.get(normalizedCases.size() - 1);
            normalizedCases.set(
                    normalizedCases.size() - 1,
                    new WeightedExecutionCase(lastCase.testCase(), lastCase.weightPercent() + (100 - assignedWeight))
            );
        }
        return normalizedCases;
    }

    private ProblemExecutionConfig.ExecutionTestCase buildFallbackTestCase(ProblemExecutionConfig problem) {
        ProblemExecutionConfig.ExecutionTestCase testCase = new ProblemExecutionConfig.ExecutionTestCase();
        testCase.setId("TC-01");
        testCase.setArgs(new ArrayList<>(problem.getArgs()));
        testCase.setExpectedStdoutContains(problem.getExpectedStdoutContains());
        testCase.setExpectedExitCode(problem.getExpectedExitCode());
        testCase.setTimeoutSeconds(problem.getTimeoutSeconds());
        testCase.setWeightPercent(100);
        return testCase;
    }

    private ExecutionResult executeTestCase(ProblemExecutionConfig problem,
                                            ProblemExecutionConfig.ExecutionTestCase testCase,
                                            List<Path> sourceFiles,
                                            Path compiledOutputDirectory,
                                            String outputComparison) {
        Path sourceFile = sourceFiles.stream()
                .filter(path -> path.getFileName().toString().equals(problem.getEntryPoint() + ".java"))
                .min(Comparator.comparing(Path::toString))
                .orElse(null);
        if (sourceFile == null) {
            return new ExecutionResult(
                    false,
                    false,
                    expectedText(testCase),
                    "Missing entrypoint source file",
                    List.of("[EXECUTE] Missing source file for entrypoint "
                            + problem.getEntryPoint() + " in testcase " + testCase.getId())
            );
        }

        String fullyQualifiedClassName = resolveFullyQualifiedClassName(sourceFile, problem.getEntryPoint());
        List<String> command = new ArrayList<>();
        command.add(resolveJavaBinary());
        command.add("-cp");
        command.add(compiledOutputDirectory.toString());
        command.add(fullyQualifiedClassName);
        command.addAll(testCase.getArgs());

        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.redirectErrorStream(true);
        List<String> logLines = new ArrayList<>();
        logLines.add("[EXECUTE] Running " + fullyQualifiedClassName + " for " + testCase.getId()
                + " with args " + testCase.getArgs());

        try {
            Process process = processBuilder.start();
            writeToProcessInput(process, testCase.getStdin());

            boolean finished = process.waitFor(testCase.getTimeoutSeconds(), TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                logLines.add("[EXECUTE] Timeout after " + testCase.getTimeoutSeconds() + " second(s).");
                return new ExecutionResult(
                        false,
                        true,
                        expectedText(testCase),
                        "Execution timeout",
                        logLines
                );
            }

            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
            int exitCode = process.exitValue();
            logLines.add("[EXECUTE] Exit code: " + exitCode);
            if (!output.isBlank()) {
                logLines.add("[EXECUTE] Output: " + output);
            }

            boolean matchesExitCode = exitCode == testCase.getExpectedExitCode();
            boolean matchesStdout = matchesExpectedOutput(output, testCase, outputComparison);
            boolean passed = matchesExitCode && matchesStdout;

            return new ExecutionResult(
                    passed,
                    false,
                    expectedText(testCase),
                    buildActualText(exitCode, output),
                    logLines
            );
        } catch (IOException exception) {
            logLines.add("[EXECUTE] Failed to start JVM process: " + exception.getMessage());
            return new ExecutionResult(
                    false,
                    false,
                    expectedText(testCase),
                    "Failed to start execution process",
                    logLines
            );
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            logLines.add("[EXECUTE] Interrupted while waiting for process completion.");
            return new ExecutionResult(
                    false,
                    false,
                    expectedText(testCase),
                    "Execution interrupted",
                    logLines
            );
        }
    }

    private void writeToProcessInput(Process process, String stdin) throws IOException {
        try (OutputStreamWriter writer = new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8)) {
            if (stdin != null && !stdin.isBlank()) {
                writer.write(stdin);
            }
        }
    }

    private boolean matchesExpectedOutput(String output,
                                          ProblemExecutionConfig.ExecutionTestCase testCase,
                                          String outputComparison) {
        String normalizedOutput = normalizeOutput(output, outputComparison);
        if (testCase.getExpectedStdout() != null && !testCase.getExpectedStdout().isBlank()) {
            return normalizedOutput.equals(normalizeOutput(testCase.getExpectedStdout(), outputComparison));
        }
        if (testCase.getExpectedStdoutContains() != null && !testCase.getExpectedStdoutContains().isBlank()) {
            return normalizedOutput.contains(normalizeOutput(testCase.getExpectedStdoutContains(), outputComparison));
        }
        return true;
    }

    private boolean hasPackageDeclaration(Path sourceFile) {
        try {
            return PACKAGE_PATTERN.matcher(Files.readString(sourceFile)).find();
        } catch (IOException exception) {
            return false;
        }
    }

    private String resolveFullyQualifiedClassName(Path sourceFile, String entryPoint) {
        try {
            String source = Files.readString(sourceFile);
            Matcher matcher = PACKAGE_PATTERN.matcher(source);
            if (!matcher.find()) {
                return entryPoint;
            }
            return matcher.group(1) + "." + entryPoint;
        } catch (IOException exception) {
            return entryPoint;
        }
    }

    private String expectedText(ProblemExecutionConfig.ExecutionTestCase testCase) {
        if (testCase.getExpectedStdout() != null && !testCase.getExpectedStdout().isBlank()) {
            return testCase.getExpectedStdout();
        }
        if (testCase.getExpectedStdoutContains() != null && !testCase.getExpectedStdoutContains().isBlank()) {
            return "Contains: " + testCase.getExpectedStdoutContains();
        }
        return "Exit " + testCase.getExpectedExitCode();
    }

    private String buildActualText(int exitCode, String output) {
        if (output == null || output.isBlank()) {
            return "Exit " + exitCode;
        }
        return "Exit " + exitCode + " | " + output;
    }

    private String normalizeOutput(String value, String outputComparison) {
        if (value == null) {
            return "";
        }
        String normalized = value.replace("\r\n", "\n");
        String policy = outputComparison == null ? "" : outputComparison.toUpperCase(Locale.ROOT);
        if (policy.contains("TRIM")) {
            normalized = normalized.trim();
        }
        if (policy.contains("IGNORE_CASE")) {
            normalized = normalized.toLowerCase(Locale.ROOT);
        }
        return normalized;
    }

    private String resolveJavaBinary() {
        return Path.of(System.getProperty("java.home"), "bin", "java").toString();
    }

    private double round(double value) {
        return Math.round(value * 10.0d) / 10.0d;
    }

    private record ExecutionResult(boolean passed,
                                   boolean timeout,
                                   String expectedText,
                                   String actualText,
                                   List<String> logLines) {
    }

    private record WeightedExecutionCase(ProblemExecutionConfig.ExecutionTestCase testCase,
                                         int weightPercent) {
    }

    private record OopRuleSummary(int minClassCount,
                                  boolean requirePackageDeclaration,
                                  boolean forbidPublicFields,
                                  boolean requireInheritance,
                                  boolean requireOverrideAnnotation) {
    }

    private record SourceAnalysis(int classCount,
                                  boolean hasPackageDeclaration,
                                  boolean hasInheritance,
                                  boolean hasOverrideAnnotation,
                                  List<String> publicFieldNames) {
    }
}
