package com.group4.javagrader.dto;

import com.group4.javagrader.entity.PlagiarismStatus;

import java.time.Instant;

public class PlagiarismFlagDto {

    private Long id;
    private Long assignmentId;
    private String assignmentName;
    private String leftStudentId;
    private String rightStudentId;
    private int similarityPercent;
    private PlagiarismStatus status;
    private String notes;
    private Instant reviewedAt;

    public PlagiarismFlagDto() {
    }

    public PlagiarismFlagDto(Long id,
                              Long assignmentId,
                              String assignmentName,
                              String leftStudentId,
                              String rightStudentId,
                              int similarityPercent,
                              PlagiarismStatus status,
                              String notes,
                              Instant reviewedAt) {
        this.id = id;
        this.assignmentId = assignmentId;
        this.assignmentName = assignmentName;
        this.leftStudentId = leftStudentId;
        this.rightStudentId = rightStudentId;
        this.similarityPercent = similarityPercent;
        this.status = status;
        this.notes = notes;
        this.reviewedAt = reviewedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(Long assignmentId) {
        this.assignmentId = assignmentId;
    }

    public String getAssignmentName() {
        return assignmentName;
    }

    public void setAssignmentName(String assignmentName) {
        this.assignmentName = assignmentName;
    }

    public String getLeftStudentId() {
        return leftStudentId;
    }

    public void setLeftStudentId(String leftStudentId) {
        this.leftStudentId = leftStudentId;
    }

    public String getRightStudentId() {
        return rightStudentId;
    }

    public void setRightStudentId(String rightStudentId) {
        this.rightStudentId = rightStudentId;
    }

    public int getSimilarityPercent() {
        return similarityPercent;
    }

    public void setSimilarityPercent(int similarityPercent) {
        this.similarityPercent = similarityPercent;
    }

    public PlagiarismStatus getStatus() {
        return status;
    }

    public void setStatus(PlagiarismStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Instant getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(Instant reviewedAt) {
        this.reviewedAt = reviewedAt;
    }
}
