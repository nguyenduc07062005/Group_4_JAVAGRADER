package com.group4.javagrader.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.group4.javagrader.dto.GradingDetailPayload;
import com.group4.javagrader.dto.ReportDto;
import com.group4.javagrader.entity.Report;
import com.group4.javagrader.entity.Submission;
import com.group4.javagrader.entity.SubmissionStatus;
import com.group4.javagrader.exception.ResourceNotFoundException;
import com.group4.javagrader.repository.SubmissionRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class ReportService {

    private final SubmissionRepository submissionRepository;
    private final ObjectMapper objectMapper;

    public ReportService(SubmissionRepository submissionRepository,
                         ObjectMapper objectMapper) {
        this.submissionRepository = submissionRepository;
        this.objectMapper = objectMapper;
    }

    public ReportDto getReportForSubmission(Long submissionId) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found"));
        Report report = submission.getReport();
        if (report == null) {
            throw new ResourceNotFoundException("Report not found for submission");
        }
        return toDto(submission, report);
    }

    public byte[] downloadReport(Long submissionId) {
        ReportDto report = getReportForSubmission(submissionId);
        StringBuilder builder = new StringBuilder();
        builder.append("Assignment: ").append(report.getAssignmentName()).append(System.lineSeparator());
        builder.append("Student: ").append(report.getStudentId()).append(System.lineSeparator());
        builder.append("Generated at: ").append(report.getGeneratedAt()).append(System.lineSeparator());
        builder.append("Score: ").append(report.getTotalScore()).append(" / ").append(report.getMaxScore()).append(System.lineSeparator());
        builder.append("Plagiarism: ").append(report.getPlagiarismStatus()).append(System.lineSeparator());
        builder.append(System.lineSeparator()).append("Problems").append(System.lineSeparator());
        for (ReportDto.ProblemBreakdown problem : report.getProblems()) {
            builder.append("- ")
                    .append(problem.getTitle())
                    .append(": ")
                    .append(problem.getScore())
                    .append(" / ")
                    .append(problem.getMaxScore())
                    .append(System.lineSeparator());
        }
        builder.append(System.lineSeparator()).append("Logs").append(System.lineSeparator());
        for (String line : report.getLogLines()) {
            builder.append(line).append(System.lineSeparator());
        }
        return builder.toString().getBytes(StandardCharsets.UTF_8);
    }

    private ReportDto toDto(Submission submission, Report report) {
        double totalScore = submission.getScore() == null ? 0.0d : submission.getScore();
        GradingDetailPayload payload = parsePayload(report.getDetailJson(), report.getDetailText());

        return new ReportDto(
                submission.getId(),
                submission.getAssignment() != null ? submission.getAssignment().getName() : null,
                submission.getStudentId(),
                report.getGeneratedAt(),
                totalScore,
                10.0,
                payload.getPassedTestCases(),
                payload.getTotalTestCases(),
                payload.getOopViolations().size(),
                submission.getStatus() == SubmissionStatus.PLAGIARISM_BLOCKED ? "Blocked" : "Clear",
                payload.getProblems(),
                payload.getTestCases(),
                payload.getOopViolations(),
                payload.getLogLines(),
                "/api/submissions/" + submission.getId() + "/report/download"
        );
    }

    private GradingDetailPayload parsePayload(String detailJson, String detailText) {
        if (detailJson == null || detailJson.isBlank()) {
            return fallbackPayload(detailText);
        }
        try {
            return objectMapper.readValue(detailJson, GradingDetailPayload.class);
        } catch (JsonProcessingException exception) {
            GradingDetailPayload fallback = fallbackPayload(detailText);
            fallback.getLogLines().add(0, "Failed to parse grading detail payload.");
            return fallback;
        }
    }

    private GradingDetailPayload fallbackPayload(String detailText) {
        GradingDetailPayload fallback = new GradingDetailPayload();
        if (detailText == null || detailText.isBlank()) {
            return fallback;
        }
        fallback.setLogLines(List.of(detailText.split("\\R")));
        return fallback;
    }
}
