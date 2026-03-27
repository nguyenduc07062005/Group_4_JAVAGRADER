package com.group4.javagrader.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.group4.javagrader.dto.*;
import com.group4.javagrader.entity.Assignment;
import com.group4.javagrader.entity.AssignmentMode;
import com.group4.javagrader.entity.Problem;
import com.group4.javagrader.entity.Submission;
import com.group4.javagrader.entity.SubmissionStatus;
import com.group4.javagrader.exception.ResourceNotFoundException;
import com.group4.javagrader.repository.AssignmentRepository;
import com.group4.javagrader.repository.SubmissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;
    private final ObjectMapper objectMapper;

    public AssignmentService(AssignmentRepository assignmentRepository,
                             SubmissionRepository submissionRepository,
                             ObjectMapper objectMapper) {
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
        this.objectMapper = objectMapper;
    }

    public List<AssignmentSummaryDto> listAssignments(String semester, AssignmentMode mode) {
        return assignmentRepository.findAll().stream()
                .filter(assignment -> semester == null || semester.isBlank() || semester.equals(assignment.getSemester()))
                .filter(assignment -> mode == null || mode == assignment.getMode())
                .map(this::toSummaryDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public AssignmentDetailDto getAssignment(Long id) {
        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));
        List<ProblemDto> problems = assignment.getProblems().stream()
                .map(this::toProblemDto)
                .collect(Collectors.toList());
        SubmissionSnapshotDto snapshot = buildSnapshot(id);
        return new AssignmentDetailDto(
                assignment.getId(),
                assignment.getAssignmentCode(),
                assignment.getName(),
                assignment.getSemester(),
                assignment.getMode(),
                assignment.getDescription(),
                assignment.getDescriptionFileName(),
                assignment.getNormalizationRules(),
                assignment.getPlagiarismThreshold(),
                assignment.getLogicWeight(),
                assignment.getOopWeight(),
                assignment.getRuleConfigFileName(),
                assignment.getStatus(),
                problems,
                snapshot
        );
    }

    @Transactional
    public AssignmentDetailDto createAssignment(AssignmentCreateRequest request) {
        Assignment assignment = applyAssignment(
                new Assignment(),
                request.getAssignmentCode(),
                request.getName(),
                request.getSemester(),
                request.getMode(),
                request.getDescription(),
                request.getDescriptionFileName(),
                request.getNormalizationRules(),
                request.getPlagiarismThreshold(),
                request.getLogicWeight(),
                request.getOopWeight(),
                request.getRuleConfigFileName(),
                request.getStatus(),
                request.getProblems()
        );
        assignment = assignmentRepository.save(assignment);
        return getAssignment(assignment.getId());
    }

    @Transactional
    public AssignmentDetailDto updateAssignment(Long id, AssignmentUpdateRequest request) {
        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));
        assignment.getProblems().clear();
        applyAssignment(
                assignment,
                request.getAssignmentCode(),
                request.getName(),
                request.getSemester(),
                request.getMode(),
                request.getDescription(),
                request.getDescriptionFileName(),
                request.getNormalizationRules(),
                request.getPlagiarismThreshold(),
                request.getLogicWeight(),
                request.getOopWeight(),
                request.getRuleConfigFileName(),
                request.getStatus(),
                request.getProblems()
        );
        assignmentRepository.save(assignment);
        return getAssignment(id);
    }

    @Transactional
    public void deleteAssignment(Long id) {
        if (!assignmentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Assignment not found");
        }
        assignmentRepository.deleteById(id);
    }

    private Assignment applyAssignment(Assignment assignment,
                                       String assignmentCode,
                                       String name,
                                       String semester,
                                       AssignmentMode mode,
                                       String description,
                                       String descriptionFileName,
                                       String normalizationRules,
                                       int threshold,
                                       double logicWeight,
                                       double oopWeight,
                                       String ruleConfigFileName,
                                       String status,
                                       List<ProblemRequest> problems) {
        validateWeightSplit(logicWeight, oopWeight);
        assignment.setAssignmentCode(cleanRequired(assignmentCode, "Assignment code is required."));
        assignment.setName(name);
        assignment.setSemester(semester);
        assignment.setMode(mode);
        assignment.setDescription(description);
        assignment.setDescriptionFileName(blankToNull(descriptionFileName));
        assignment.setNormalizationRules(cleanRequired(normalizationRules, "Output normalization policy is required."));
        assignment.setPlagiarismThreshold(threshold);
        assignment.setLogicWeight(logicWeight);
        assignment.setOopWeight(oopWeight);
        assignment.setRuleConfigFileName(blankToNull(ruleConfigFileName));
        assignment.setStatus(status);
        assignment.getProblems().clear();
        for (ProblemRequest pr : problems) {
            Problem problem = new Problem();
            problem.setTitle(pr.getTitle());
            problem.setDescription(pr.getDescription());
            problem.setEntryPoint(pr.getEntryPoint());
            problem.setTestCaseCount(pr.getTestCaseCount());
            problem.setLogicWeight(pr.getLogicWeight());
            problem.setOopWeight(pr.getOopWeight());
            problem.setConfigJson(normalizeProblemConfigJson(pr.getConfigJson()));
            assignment.addProblem(problem);
        }
        return assignment;
    }

    private SubmissionSnapshotDto buildSnapshot(Long assignmentId) {
        Map<SubmissionStatus, Long> counts = submissionRepository.findByAssignmentId(assignmentId).stream()
                .collect(Collectors.groupingBy(Submission::getStatus, Collectors.counting()));
        return new SubmissionSnapshotDto(
                counts.getOrDefault(SubmissionStatus.UPLOADED, 0L) +
                        counts.getOrDefault(SubmissionStatus.VALIDATED, 0L) +
                        counts.getOrDefault(SubmissionStatus.QUEUED, 0L),
                counts.getOrDefault(SubmissionStatus.GRADING, 0L),
                counts.getOrDefault(SubmissionStatus.DONE, 0L),
                counts.getOrDefault(SubmissionStatus.REJECTED, 0L) +
                counts.getOrDefault(SubmissionStatus.FAILED_COMPILE, 0L) +
                        counts.getOrDefault(SubmissionStatus.FAILED_TESTS, 0L),
                counts.getOrDefault(SubmissionStatus.PLAGIARISM_BLOCKED, 0L)
        );
    }

    private AssignmentSummaryDto toSummaryDto(Assignment assignment) {
        int distinctStudents = (int) assignment.getSubmissions().stream()
                .map(Submission::getStudentId)
                .filter(studentId -> studentId != null && !studentId.isBlank())
                .distinct()
                .count();
        return new AssignmentSummaryDto(
                assignment.getId(),
                assignment.getAssignmentCode(),
                assignment.getName(),
                assignment.getSemester(),
                assignment.getMode(),
                assignment.getSubmissions().size(),
                distinctStudents,
                assignment.getStatus()
        );
    }

    private void validateWeightSplit(double logicWeight, double oopWeight) {
        double total = logicWeight + oopWeight;
        if (logicWeight < 0 || oopWeight < 0 || Math.abs(total - 1.0d) > 0.001d) {
            throw new IllegalArgumentException("Logic/OOP weight split must sum to 1.0.");
        }
    }

    private String cleanRequired(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String normalizeProblemConfigJson(String configJson) {
        String normalized = configJson == null || configJson.isBlank() ? "{}" : configJson.trim();
        try {
            JsonNode node = objectMapper.readTree(normalized);
            if (node == null || !node.isObject()) {
                throw new IllegalArgumentException("Problem config JSON must be a JSON object.");
            }
            return objectMapper.writeValueAsString(node);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Problem config JSON must be valid JSON.");
        }
    }

    private ProblemDto toProblemDto(Problem problem) {
        return new ProblemDto(
                problem.getId(),
                problem.getTitle(),
                problem.getDescription(),
                problem.getEntryPoint(),
                problem.getTestCaseCount(),
                problem.getLogicWeight(),
                problem.getOopWeight(),
                problem.getConfigJson()
        );
    }
}
