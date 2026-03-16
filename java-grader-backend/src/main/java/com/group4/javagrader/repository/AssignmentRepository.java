package com.group4.javagrader.repository;

import com.group4.javagrader.entity.Assignment;
import com.group4.javagrader.entity.AssignmentMode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findBySemesterAndMode(String semester, AssignmentMode mode);

    long countByMode(AssignmentMode mode);
}
