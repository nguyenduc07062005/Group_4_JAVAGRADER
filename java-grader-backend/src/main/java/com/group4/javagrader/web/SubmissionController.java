package com.group4.javagrader.web;

import com.group4.javagrader.dto.SubmissionCreateRequest;
import com.group4.javagrader.dto.SubmissionDto;
import com.group4.javagrader.dto.SubmissionStatusUpdateRequest;
import com.group4.javagrader.service.SubmissionService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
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
