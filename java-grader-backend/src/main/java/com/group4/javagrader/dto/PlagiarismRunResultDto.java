package com.group4.javagrader.dto;

public class PlagiarismRunResultDto {

    private Long assignmentId;
    private int comparedSubmissions;
    private int generatedFlags;
    private int blockedSubmissions;
    private int clearedSubmissions;
    private String message;

    public PlagiarismRunResultDto() {
    }

    public PlagiarismRunResultDto(Long assignmentId,
                                  int comparedSubmissions,
                                  int generatedFlags,
                                  int blockedSubmissions,
                                  int clearedSubmissions,
                                  String message) {
        this.assignmentId = assignmentId;
        this.comparedSubmissions = comparedSubmissions;
        this.generatedFlags = generatedFlags;
        this.blockedSubmissions = blockedSubmissions;
        this.clearedSubmissions = clearedSubmissions;
        this.message = message;
    }

    public Long getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(Long assignmentId) {
        this.assignmentId = assignmentId;
    }

    public int getComparedSubmissions() {
        return comparedSubmissions;
    }

    public void setComparedSubmissions(int comparedSubmissions) {
        this.comparedSubmissions = comparedSubmissions;
    }

    public int getGeneratedFlags() {
        return generatedFlags;
    }

    public void setGeneratedFlags(int generatedFlags) {
        this.generatedFlags = generatedFlags;
    }

    public int getBlockedSubmissions() {
        return blockedSubmissions;
    }

    public void setBlockedSubmissions(int blockedSubmissions) {
        this.blockedSubmissions = blockedSubmissions;
    }

    public int getClearedSubmissions() {
        return clearedSubmissions;
    }

    public void setClearedSubmissions(int clearedSubmissions) {
        this.clearedSubmissions = clearedSubmissions;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
