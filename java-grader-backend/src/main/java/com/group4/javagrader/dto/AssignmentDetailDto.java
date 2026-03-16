package com.group4.javagrader.dto;

import com.group4.javagrader.entity.AssignmentMode;

import java.util.List;

public class AssignmentDetailDto {

    private Long id;
    private String name;
    private String semester;
    private AssignmentMode mode;
    private String description;
    private int plagiarismThreshold;
    private String status;
    private List<ProblemDto> problems;
    private SubmissionSnapshotDto submissionSnapshot;

    public AssignmentDetailDto() {
    }

    public AssignmentDetailDto(Long id,
                               String name,
                               String semester,
                               AssignmentMode mode,
                               String description,
                               int plagiarismThreshold,
                               String status,
                               List<ProblemDto> problems,
                               SubmissionSnapshotDto submissionSnapshot) {
        this.id = id;
        this.name = name;
        this.semester = semester;
        this.mode = mode;
        this.description = description;
        this.plagiarismThreshold = plagiarismThreshold;
        this.status = status;
        this.problems = problems;
        this.submissionSnapshot = submissionSnapshot;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public int getPlagiarismThreshold() {
        return plagiarismThreshold;
    }

    public void setPlagiarismThreshold(int plagiarismThreshold) {
        this.plagiarismThreshold = plagiarismThreshold;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<ProblemDto> getProblems() {
        return problems;
    }

    public void setProblems(List<ProblemDto> problems) {
        this.problems = problems;
    }

    public SubmissionSnapshotDto getSubmissionSnapshot() {
        return submissionSnapshot;
    }

    public void setSubmissionSnapshot(SubmissionSnapshotDto submissionSnapshot) {
        this.submissionSnapshot = submissionSnapshot;
    }
}
