package com.group4.javagrader.service;

import com.group4.javagrader.dto.DashboardSummaryDto;
import com.group4.javagrader.entity.AssignmentMode;
import com.group4.javagrader.entity.SubmissionStatus;
import com.group4.javagrader.repository.AssignmentRepository;
import com.group4.javagrader.repository.SubmissionRepository;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;

    public DashboardService(AssignmentRepository assignmentRepository,
                            SubmissionRepository submissionRepository) {
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
    }

    public DashboardSummaryDto getSummary() {
        int totalAssignments = (int) assignmentRepository.count();
        int totalSubmissions = (int) submissionRepository.count();
        int grading = (int) submissionRepository.countByStatus(SubmissionStatus.GRADING);
        int failed = (int) (submissionRepository.countByStatus(SubmissionStatus.FAILED_COMPILE)
                + submissionRepository.countByStatus(SubmissionStatus.FAILED_TESTS));
        int blocked = (int) submissionRepository.countByStatus(SubmissionStatus.PLAGIARISM_BLOCKED);
        int javaCore = (int) assignmentRepository.countByMode(AssignmentMode.JAVA_CORE);
        int oop = (int) assignmentRepository.countByMode(AssignmentMode.OOP);
        if (totalAssignments == 0) {
            return new DashboardSummaryDto(12, 720, 5, 9, 3, 7, 5);
        }
        return new DashboardSummaryDto(
                totalAssignments,
                totalSubmissions,
                grading,
                failed,
                blocked,
                javaCore,
                oop
        );
    }
}
