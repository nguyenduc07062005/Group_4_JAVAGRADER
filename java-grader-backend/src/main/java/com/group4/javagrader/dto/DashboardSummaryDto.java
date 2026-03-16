package com.group4.javagrader.dto;

public class DashboardSummaryDto {

    private int totalAssignments;
    private int totalSubmissions;
    private int gradingCount;
    private int failedCount;
    private int plagiarismBlockedCount;
    private int javaCoreCount;
    private int oopCount;

    public DashboardSummaryDto() {
    }

    public DashboardSummaryDto(int totalAssignments,
                               int totalSubmissions,
                               int gradingCount,
                               int failedCount,
                               int plagiarismBlockedCount,
                               int javaCoreCount,
                               int oopCount) {
        this.totalAssignments = totalAssignments;
        this.totalSubmissions = totalSubmissions;
        this.gradingCount = gradingCount;
        this.failedCount = failedCount;
        this.plagiarismBlockedCount = plagiarismBlockedCount;
        this.javaCoreCount = javaCoreCount;
        this.oopCount = oopCount;
    }

    public int getTotalAssignments() {
        return totalAssignments;
    }

    public void setTotalAssignments(int totalAssignments) {
        this.totalAssignments = totalAssignments;
    }

    public int getTotalSubmissions() {
        return totalSubmissions;
    }

    public void setTotalSubmissions(int totalSubmissions) {
        this.totalSubmissions = totalSubmissions;
    }

    public int getGradingCount() {
        return gradingCount;
    }

    public void setGradingCount(int gradingCount) {
        this.gradingCount = gradingCount;
    }

    public int getFailedCount() {
        return failedCount;
    }

    public void setFailedCount(int failedCount) {
        this.failedCount = failedCount;
    }

    public int getPlagiarismBlockedCount() {
        return plagiarismBlockedCount;
    }

    public void setPlagiarismBlockedCount(int plagiarismBlockedCount) {
        this.plagiarismBlockedCount = plagiarismBlockedCount;
    }

    public int getJavaCoreCount() {
        return javaCoreCount;
    }

    public void setJavaCoreCount(int javaCoreCount) {
        this.javaCoreCount = javaCoreCount;
    }

    public int getOopCount() {
        return oopCount;
    }

    public void setOopCount(int oopCount) {
        this.oopCount = oopCount;
    }
}
