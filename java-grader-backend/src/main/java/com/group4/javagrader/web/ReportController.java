package com.group4.javagrader.web;

import com.group4.javagrader.dto.ReportDto;
import com.group4.javagrader.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/submissions")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/{id}/report")
    @Operation(summary = "Get report for submission")
    public ReportDto getReport(@PathVariable Long id) {
        return reportService.getReportForSubmission(id);
    }
}
