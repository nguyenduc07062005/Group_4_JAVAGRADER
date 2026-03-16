package com.group4.javagrader.repository;

import com.group4.javagrader.entity.Submission;
import com.group4.javagrader.entity.SubmissionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByAssignmentId(Long assignmentId);

    List<Submission> findTop5ByAssignmentIdOrderBySubmittedAtDesc(Long assignmentId);

    long countByStatus(SubmissionStatus status);
}
