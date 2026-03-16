package com.group4.javagrader.dto;

import com.group4.javagrader.entity.AssignmentMode;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import java.util.List;

public class AssignmentCreateRequest {

    @NotBlank
    private String name;

    @NotBlank
    private String semester;

    @NotNull
    private AssignmentMode mode;

    @NotBlank
    private String description;

    @NotNull
    @Min(0)
    @Max(100)
    private Integer plagiarismThreshold;

    @NotBlank
    private String status;

    @NotEmpty
    private List<ProblemRequest> problems;

    public AssignmentCreateRequest() {
    }

    public AssignmentCreateRequest(String name,
                                   String semester,
                                   AssignmentMode mode,
                                   String description,
                                   Integer plagiarismThreshold,
                                   String status,
                                   List<ProblemRequest> problems) {
        this.name = name;
        this.semester = semester;
        this.mode = mode;
        this.description = description;
        this.plagiarismThreshold = plagiarismThreshold;
        this.status = status;
        this.problems = problems;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public AssignmentMode getMode() {
        return mode;
    }

    public void setMode(AssignmentMode mode) {
        this.mode = mode;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getPlagiarismThreshold() {
        return plagiarismThreshold;
    }

    public void setPlagiarismThreshold(Integer plagiarismThreshold) {
        this.plagiarismThreshold = plagiarismThreshold;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<ProblemRequest> getProblems() {
        return problems;
    }

    public void setProblems(List<ProblemRequest> problems) {
        this.problems = problems;
    }
}
