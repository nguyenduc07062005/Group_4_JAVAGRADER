package com.group4.javagrader.repository;

import com.group4.javagrader.entity.PlagiarismFlag;
import com.group4.javagrader.entity.PlagiarismStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlagiarismFlagRepository extends JpaRepository<PlagiarismFlag, Long> {
    long countByStatus(PlagiarismStatus status);

    List<PlagiarismFlag> findByStatus(PlagiarismStatus status);

    List<PlagiarismFlag> findByAssignmentId(Long assignmentId);

    List<PlagiarismFlag> findByAssignmentIdAndStatus(Long assignmentId, PlagiarismStatus status);
}
