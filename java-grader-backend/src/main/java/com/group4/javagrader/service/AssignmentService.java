package com.group4.javagrader.service;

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

    public AssignmentService(AssignmentRepository assignmentRepository, SubmissionRepository submissionRepository) {
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
    }

    public List<AssignmentSummaryDto> listAssignments(String semester, AssignmentMode mode) {
        List<Assignment> assignments;
        if (semester != null && mode != null) {
            assignments = assignmentRepository.findBySemesterAndMode(semester, mode);
        } else {
            assignments = assignmentRepository.findAll();
        }
        return assignments.stream().map(this::toSummaryDto).collect(Collectors.toList());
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
                assignment.getName(),
                assignment.getSemester(),
                assignment.getMode(),
                assignment.getDescription(),
                assignment.getPlagiarismThreshold(),
                assignment.getStatus(),
                problems,
                snapshot
        );
    }

    @Transactional
    public AssignmentDetailDto createAssignment(AssignmentCreateRequest request) {
        Assignment assignment = applyAssignment(new Assignment(), request.name(), request.semester(),
                request.mode(), request.description(), request.plagiarismThreshold(), request.status(), request.problems());
        assignment = assignmentRepository.save(assignment);
        return getAssignment(assignment.getId());
    }

    @Transactional
    public AssignmentDetailDto updateAssignment(Long id, AssignmentUpdateRequest request) {
        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));
        assignment.getProblems().clear();
        applyAssignment(assignment, request.name(), request.semester(), request.mode(), request.description(),
                request.plagiarismThreshold(), request.status(), request.problems());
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

    private Assignment applyAssignment(Assignment assignment, String name, String semester, AssignmentMode mode,
                                       String description, int threshold, String status, List<ProblemRequest> problems) {
        assignment.setName(name);
        assignment.setSemester(semester);
        assignment.setMode(mode);
        assignment.setDescription(description);
        assignment.setPlagiarismThreshold(threshold);
        assignment.setStatus(status);
        assignment.getProblems().clear();
        for (ProblemRequest pr : problems) {
            Problem problem = new Problem();
            problem.setTitle(pr.title());
            problem.setDescription(pr.description());
            problem.setEntryPoint(pr.entryPoint());
            problem.setTestCaseCount(pr.testCaseCount());
            problem.setLogicWeight(pr.logicWeight());
            problem.setOopWeight(pr.oopWeight());
            problem.setConfigJson(pr.configJson());
            assignment.addProblem(problem);
        }
        return assignment;
    }

    private SubmissionSnapshotDto buildSnapshot(Long assignmentId) {
        Map<SubmissionStatus, Long> counts = submissionRepository.findByAssignmentId(assignmentId).stream()
                .collect(Collectors.groupingBy(Submission::getStatus, Collectors.counting()));
        return new SubmissionSnapshotDto(
                counts.getOrDefault(SubmissionStatus.QUEUED, 0L),
                counts.getOrDefault(SubmissionStatus.GRADING, 0L),
                counts.getOrDefault(SubmissionStatus.DONE, 0L),
                counts.getOrDefault(SubmissionStatus.FAILED_COMPILE, 0L) +
                        counts.getOrDefault(SubmissionStatus.FAILED_TESTS, 0L),
                counts.getOrDefault(SubmissionStatus.PLAGIARISM_BLOCKED, 0L)
        );
    }

    private AssignmentSummaryDto toSummaryDto(Assignment assignment) {
        return new AssignmentSummaryDto(
                assignment.getId(),
                assignment.getName(),
                assignment.getSemester(),
                assignment.getMode(),
                assignment.getSubmissions().size(),
                60,
                assignment.getStatus()
        );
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
