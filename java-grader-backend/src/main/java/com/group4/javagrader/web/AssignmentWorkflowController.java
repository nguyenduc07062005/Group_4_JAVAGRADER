package com.group4.javagrader.web;

import com.group4.javagrader.dto.AssignmentAssetDto;
import com.group4.javagrader.dto.AssignmentAssetType;
import com.group4.javagrader.dto.BatchRunResultDto;
import com.group4.javagrader.dto.GeneratedExportDto;
import com.group4.javagrader.service.AssignmentAssetService;
import com.group4.javagrader.service.AssignmentExportService;
import com.group4.javagrader.service.BatchGradingService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/api/assignments")
@Validated
public class AssignmentWorkflowController {

    private final BatchGradingService batchGradingService;
    private final AssignmentExportService assignmentExportService;
    private final AssignmentAssetService assignmentAssetService;

    public AssignmentWorkflowController(BatchGradingService batchGradingService,
                                        AssignmentExportService assignmentExportService,
                                        AssignmentAssetService assignmentAssetService) {
        this.batchGradingService = batchGradingService;
        this.assignmentExportService = assignmentExportService;
        this.assignmentAssetService = assignmentAssetService;
    }

    @PostMapping("/{assignmentId}/batch/start")
    @Operation(summary = "Start batch grading for an assignment")
    public BatchRunResultDto startBatch(@PathVariable Long assignmentId) {
        return batchGradingService.startBatch(assignmentId);
    }

    @PostMapping("/{assignmentId}/exports/generate")
    @Operation(summary = "Generate export files for an assignment")
    public List<GeneratedExportDto> generateExports(@PathVariable Long assignmentId) {
        return assignmentExportService.generateExports(assignmentId);
    }

    @GetMapping("/{assignmentId}/exports/download")
    @Operation(summary = "Download generated export file")
    public ResponseEntity<UrlResource> downloadExport(@PathVariable Long assignmentId,
                                                      @RequestParam String fileName) throws IOException {
        Path file = assignmentExportService.resolveGeneratedExport(assignmentId, fileName);
        UrlResource resource = new UrlResource(file.toUri());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + file.getFileName())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    @PostMapping(value = "/{assignmentId}/assets/{assetType}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload assignment asset")
    public AssignmentAssetDto uploadAssignmentAsset(@PathVariable Long assignmentId,
                                                    @PathVariable AssignmentAssetType assetType,
                                                    @RequestPart("file") MultipartFile file) {
        return assignmentAssetService.uploadAsset(assignmentId, assetType, file);
    }

    @GetMapping("/{assignmentId}/assets/{assetType}/download")
    @Operation(summary = "Download assignment asset")
    public ResponseEntity<UrlResource> downloadAssignmentAsset(@PathVariable Long assignmentId,
                                                               @PathVariable AssignmentAssetType assetType) throws IOException {
        Path file = assignmentAssetService.resolveAsset(assignmentId, assetType);
        UrlResource resource = new UrlResource(file.toUri());
        String contentType = Files.probeContentType(file);
        MediaType mediaType = contentType == null
                ? MediaType.APPLICATION_OCTET_STREAM
                : MediaType.parseMediaType(contentType);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + file.getFileName())
                .contentType(mediaType)
                .body(resource);
    }
}
