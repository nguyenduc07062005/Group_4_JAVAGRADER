package com.group4.javagrader.web;

import com.group4.javagrader.dto.SubmissionCreateRequest;
import com.group4.javagrader.dto.SubmissionDto;
import com.group4.javagrader.dto.SubmissionStatusUpdateRequest;
import com.group4.javagrader.service.SubmissionService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api")
@Validated
public class SubmissionController {

    private final SubmissionService submissionService;

    public SubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @PostMapping("/assignments/{assignmentId}/submissions")
    @Operation(summary = "Create submission for assignment")
    public SubmissionDto createSubmission(@PathVariable Long assignmentId,
                                          @Valid @RequestBody SubmissionCreateRequest request) {
        return submissionService.createSubmission(assignmentId, request);
    }

    @PostMapping(value = "/assignments/{assignmentId}/submissions/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload one or more ZIP submissions")
    public List<SubmissionDto> uploadSubmissions(@PathVariable Long assignmentId,
                                                 @RequestPart("files") MultipartFile[] files) {
        return submissionService.uploadSubmissions(assignmentId, files);
    }

    @GetMapping("/assignments/{assignmentId}/submissions")
    @Operation(summary = "List submissions for assignment")
    public List<SubmissionDto> listByAssignment(@PathVariable Long assignmentId) {
        return submissionService.listByAssignment(assignmentId);
    }

    @GetMapping("/submissions/{id}")
    @Operation(summary = "Get submission")
    public SubmissionDto getSubmission(@PathVariable Long id) {
        return submissionService.getSubmission(id);
    }

    @PatchMapping("/submissions/{id}/status")
    @Operation(summary = "Update submission status")
    public SubmissionDto updateStatus(@PathVariable Long id,
                                      @Valid @RequestBody SubmissionStatusUpdateRequest request) {
        return submissionService.updateStatus(id, request);
    }
}
