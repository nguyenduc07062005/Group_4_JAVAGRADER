package com.group4.javagrader.web;

import com.group4.javagrader.dto.ReportDto;
import com.group4.javagrader.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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

    @GetMapping("/{id}/report/download")
    @Operation(summary = "Download text report bundle for submission")
    public ResponseEntity<byte[]> downloadReport(@PathVariable Long id) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=submission-" + id + "-report.txt")
                .contentType(MediaType.TEXT_PLAIN)
                .body(reportService.downloadReport(id));
    }
}
