package com.group4.javagrader.web;

import com.group4.javagrader.dto.PlagiarismFlagDto;
import com.group4.javagrader.dto.PlagiarismRunResultDto;
import com.group4.javagrader.dto.PlagiarismReviewRequest;
import com.group4.javagrader.entity.PlagiarismStatus;
import com.group4.javagrader.service.PlagiarismService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/plagiarism")
@Validated
public class PlagiarismController {

    private final PlagiarismService plagiarismService;

    public PlagiarismController(PlagiarismService plagiarismService) {
        this.plagiarismService = plagiarismService;
    }

    @GetMapping("/flags")
    @Operation(summary = "List plagiarism flags")
    public List<PlagiarismFlagDto> listFlags(@RequestParam(required = false) Long assignmentId,
                                             @RequestParam(required = false) PlagiarismStatus status) {
        return plagiarismService.listFlags(assignmentId, status);
    }

    @PostMapping("/assignments/{assignmentId}/run")
    @Operation(summary = "Run plagiarism check for an assignment")
    public PlagiarismRunResultDto runCheck(@PathVariable Long assignmentId) {
        return plagiarismService.runCheck(assignmentId);
    }

    @PatchMapping("/flags/{id}/review")
    @Operation(summary = "Review plagiarism flag")
    public PlagiarismFlagDto reviewFlag(@PathVariable Long id,
                                        @Valid @RequestBody PlagiarismReviewRequest request) {
        return plagiarismService.reviewFlag(id, request);
    }
}
