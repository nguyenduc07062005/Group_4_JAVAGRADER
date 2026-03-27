package com.group4.javagrader.service;

import com.group4.javagrader.dto.BatchRunResultDto;
import com.group4.javagrader.entity.Assignment;
import com.group4.javagrader.entity.Report;
import com.group4.javagrader.entity.Submission;
import com.group4.javagrader.entity.SubmissionStatus;
import com.group4.javagrader.exception.ResourceNotFoundException;
import com.group4.javagrader.repository.AssignmentRepository;
import com.group4.javagrader.repository.SubmissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class BatchGradingService {

    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;
    private final LocalJavaGradingEngine localJavaGradingEngine;

    public BatchGradingService(AssignmentRepository assignmentRepository,
                               SubmissionRepository submissionRepository,
                               LocalJavaGradingEngine localJavaGradingEngine) {
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
        this.localJavaGradingEngine = localJavaGradingEngine;
    }

    @Transactional
    public BatchRunResultDto startBatch(Long assignmentId) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        List<Submission> eligibleSubmissions = submissionRepository.findByAssignmentId(assignmentId).stream()
                .filter(this::isEligibleForBatch)
                .toList();

        if (eligibleSubmissions.isEmpty()) {
            assignment.setStatus("READY_FOR_BATCH");
            assignmentRepository.save(assignment);
            return new BatchRunResultDto(
                    assignmentId,
                    0,
                    0,
                    0,
                    0,
                    "No validated submissions are ready for batch grading."
            );
        }

        assignment.setStatus("GRADING");
        int completed = 0;
        int failed = 0;
        int reports = 0;

        for (Submission submission : eligibleSubmissions) {
            submission.setStatus(SubmissionStatus.GRADING);
            LocalJavaGradingEngine.GradingRunResult outcome = localJavaGradingEngine.grade(assignment, submission);
            submission.setStatus(outcome.status());
            submission.setScore(outcome.score());
            submission.setRemarks(outcome.summary());

            if (outcome.status() == SubmissionStatus.DONE) {
                completed++;
            } else {
                failed++;
            }

            if (attachOrRefreshReport(submission, outcome)) {
                reports++;
            }
        }

        assignment.setStatus("REVIEW_READY");
        assignmentRepository.save(assignment);
        submissionRepository.saveAll(eligibleSubmissions);

        return new BatchRunResultDto(
                assignmentId,
                eligibleSubmissions.size(),
                completed,
                failed,
                reports,
                "Batch grading completed for " + eligibleSubmissions.size() + " submission(s)."
        );
    }

    private boolean isEligibleForBatch(Submission submission) {
        boolean readyStatus = submission.getStatus() == SubmissionStatus.VALIDATED
                || submission.getStatus() == SubmissionStatus.QUEUED;
        return readyStatus
                && submission.getWorkspacePath() != null
                && !submission.getWorkspacePath().isBlank();
    }

    private boolean attachOrRefreshReport(Submission submission, LocalJavaGradingEngine.GradingRunResult outcome) {
        Report report = submission.getReport();
        if (report == null) {
            report = new Report();
        }
        report.setGeneratedAt(Instant.now());
        report.setSummary(outcome.summary());
        report.setDownloadUrl("/api/submissions/" + submission.getId() + "/report/download");
        report.setDetailJson(outcome.detailJson());
        report.setDetailText(outcome.detailText());
        submission.attachReport(report);
        return true;
    }
}
