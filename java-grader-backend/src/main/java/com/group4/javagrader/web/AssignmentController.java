package com.group4.javagrader.web;

import com.group4.javagrader.dto.*;
import com.group4.javagrader.entity.AssignmentMode;
import com.group4.javagrader.service.AssignmentService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
@Validated
public class AssignmentController {

    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @GetMapping
    @Operation(summary = "List assignments with optional filters")
    public List<AssignmentSummaryDto> listAssignments(@RequestParam(required = false) String semester,
                                                      @RequestParam(required = false) AssignmentMode mode) {
        return assignmentService.listAssignments(semester, mode);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get assignment detail")
    public AssignmentDetailDto getAssignment(@PathVariable Long id) {
        return assignmentService.getAssignment(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create assignment")
    public AssignmentDetailDto createAssignment(@Valid @RequestBody AssignmentCreateRequest request) {
        return assignmentService.createAssignment(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update assignment")
    public AssignmentDetailDto updateAssignment(@PathVariable Long id,
                                                @Valid @RequestBody AssignmentUpdateRequest request) {
        return assignmentService.updateAssignment(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete assignment")
    public void deleteAssignment(@PathVariable Long id) {
        assignmentService.deleteAssignment(id);
    }
}
