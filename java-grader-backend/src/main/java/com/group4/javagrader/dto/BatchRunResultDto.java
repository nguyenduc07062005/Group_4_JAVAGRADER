package com.group4.javagrader.dto;

public class BatchRunResultDto {

    private Long assignmentId;
    private int eligibleSubmissions;
    private int completedSubmissions;
    private int failedSubmissions;
    private int generatedReports;
    private String message;

    public BatchRunResultDto() {
    }

    public BatchRunResultDto(Long assignmentId,
                             int eligibleSubmissions,
                             int completedSubmissions,
                             int failedSubmissions,
                             int generatedReports,
                             String message) {
        this.assignmentId = assignmentId;
        this.eligibleSubmissions = eligibleSubmissions;
        this.completedSubmissions = completedSubmissions;
        this.failedSubmissions = failedSubmissions;
        this.generatedReports = generatedReports;
        this.message = message;
    }

    public Long getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(Long assignmentId) {
        this.assignmentId = assignmentId;
    }

    public int getEligibleSubmissions() {
        return eligibleSubmissions;
    }

    public void setEligibleSubmissions(int eligibleSubmissions) {
        this.eligibleSubmissions = eligibleSubmissions;
    }

    public int getCompletedSubmissions() {
        return completedSubmissions;
    }

    public void setCompletedSubmissions(int completedSubmissions) {
        this.completedSubmissions = completedSubmissions;
    }

    public int getFailedSubmissions() {
        return failedSubmissions;
    }

    public void setFailedSubmissions(int failedSubmissions) {
        this.failedSubmissions = failedSubmissions;
    }

    public int getGeneratedReports() {
        return generatedReports;
    }

    public void setGeneratedReports(int generatedReports) {
        this.generatedReports = generatedReports;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
