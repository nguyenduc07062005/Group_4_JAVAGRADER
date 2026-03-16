package com.group4.javagrader.service;

import com.group4.javagrader.dto.SubmissionCreateRequest;
import com.group4.javagrader.dto.SubmissionDto;
import com.group4.javagrader.dto.SubmissionStatusUpdateRequest;
import com.group4.javagrader.entity.Assignment;
import com.group4.javagrader.entity.Submission;
import com.group4.javagrader.entity.SubmissionStatus;
import com.group4.javagrader.exception.ResourceNotFoundException;
import com.group4.javagrader.repository.AssignmentRepository;
import com.group4.javagrader.repository.SubmissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class SubmissionService {

    private static final Pattern STUDENT_ID_PATTERN = Pattern.compile("SE\\d{5}");

    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;

    public SubmissionService(AssignmentRepository assignmentRepository, SubmissionRepository submissionRepository) {
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
    }

    @Transactional
    public SubmissionDto createSubmission(Long assignmentId, SubmissionCreateRequest request) {
        validateStudentId(request.studentId());
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));
        Submission submission = new Submission();
        submission.setAssignment(assignment);
        submission.setStudentId(request.studentId());
        submission.setFileName(request.fileName());
        submission.setSubmittedAt(Instant.now());
        submission.setStatus(SubmissionStatus.QUEUED);
        submission = submissionRepository.save(submission);
        return toDto(submission);
    }

    public List<SubmissionDto> listByAssignment(Long assignmentId) {
        return submissionRepository.findByAssignmentId(assignmentId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public SubmissionDto getSubmission(Long submissionId) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found"));
        return toDto(submission);
    }

    @Transactional
    public SubmissionDto updateStatus(Long submissionId, SubmissionStatusUpdateRequest request) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found"));
        submission.setStatus(request.status());
        submission.setRemarks(request.remarks());
        if (request.status() == SubmissionStatus.DONE && submission.getSubmittedAt() == null) {
            submission.setSubmittedAt(Instant.now());
        }
        return toDto(submission);
    }

    private void validateStudentId(String studentId) {
        if (!STUDENT_ID_PATTERN.matcher(studentId).matches()) {
            throw new IllegalArgumentException("Student ID must match pattern SE#####");
        }
    }

    private SubmissionDto toDto(Submission submission) {
        Assignment assignment = submission.getAssignment();
        return new SubmissionDto(
                submission.getId(),
                assignment != null ? assignment.getId() : null,
                assignment != null ? assignment.getName() : null,
                submission.getStudentId(),
                submission.getFileName(),
                submission.getSubmittedAt(),
                submission.getStatus(),
                submission.getScore(),
                submission.getRemarks()
        );
    }
}
