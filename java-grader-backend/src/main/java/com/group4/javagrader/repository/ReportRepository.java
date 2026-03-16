package com.group4.javagrader.repository;

import com.group4.javagrader.entity.Report;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportRepository extends JpaRepository<Report, Long> {
}
