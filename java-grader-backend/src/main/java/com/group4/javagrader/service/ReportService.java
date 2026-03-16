package com.group4.javagrader.service;

import com.group4.javagrader.dto.ReportDto;
import com.group4.javagrader.entity.Report;
import com.group4.javagrader.entity.Submission;
import com.group4.javagrader.exception.ResourceNotFoundException;
import com.group4.javagrader.repository.ReportRepository;
import com.group4.javagrader.repository.SubmissionRepository;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final SubmissionRepository submissionRepository;

    public ReportService(ReportRepository reportRepository, SubmissionRepository submissionRepository) {
        this.reportRepository = reportRepository;
        this.submissionRepository = submissionRepository;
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

    private ReportDto toDto(Submission submission, Report report) {
        List<ReportDto.ProblemBreakdown> problems = Arrays.asList(
                new ReportDto.ProblemBreakdown("Problem 1 · Class Design", "Encapsulation, constructor, field access", 3.0, 3.0),
                new ReportDto.ProblemBreakdown("Problem 2 · Inheritance", "Base class usage and overriding behavior", 2.5, 3.0),
                new ReportDto.ProblemBreakdown("Problem 3 · Collection Operations", "List handling and output formatting", 3.0, 4.0)
        );
        List<ReportDto.TestCaseResult> testCases = Arrays.asList(
                new ReportDto.TestCaseResult("TC-01", "PASS", "User Alice created.", "User Alice created.", 20),
                new ReportDto.TestCaseResult("TC-02", "PASS", "Invalid input error.", "Invalid input error.", 40),
                new ReportDto.TestCaseResult("TC-03", "FAIL", "Invalid input error.", "Input not valid", 40),
                new ReportDto.TestCaseResult("TC-04", "TLE", "Sorted output", "Execution timeout", 10)
        );
        List<String> logs = Arrays.asList(
                "[INFO] Compiling submission: " + submission.getFileName(),
                "[INFO] javac Main.java Student.java Manager.java",
                "[INFO] Compilation success.",
                "[INFO] Running testcase TC-01 ... PASS",
                "[INFO] Running testcase TC-02 ... PASS",
                "[INFO] Running testcase TC-03 ... FAIL",
                "[INFO] Expected: \"Invalid input error.\"",
                "[INFO] Actual : \"Input not valid\"",
                "[INFO] Runtime completed in 412 ms."
        );
        List<ReportDto.OopViolation> violations = Arrays.asList(
                new ReportDto.OopViolation("Encapsulation", "Field studentName is public instead of private.", "Minor", -0.5),
                new ReportDto.OopViolation("Override Annotation", "Missing @Override on overridden method toString().", "Minor", -1.0)
        );
        return new ReportDto(
                submission.getId(),
                submission.getAssignment() != null ? submission.getAssignment().getName() : null,
                submission.getStudentId(),
                report.getGeneratedAt(),
                8.5,
                10.0,
                7,
                9,
                violations.size(),
                "Clear",
                problems,
                testCases,
                violations,
                logs,
                "https://example.com/reports/" + submission.getId() + ".pdf"
        );
    }
}
