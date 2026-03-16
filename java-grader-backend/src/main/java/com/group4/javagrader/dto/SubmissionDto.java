package com.group4.javagrader.dto;

import com.group4.javagrader.entity.SubmissionStatus;

import java.time.Instant;

public class SubmissionDto {

    private Long id;
    private Long assignmentId;
    private String assignmentName;
    private String studentId;
    private String fileName;
    private Instant submittedAt;
    private SubmissionStatus status;
    private Double score;
    private String remarks;

    public SubmissionDto() {
    }

    public SubmissionDto(Long id,
                         Long assignmentId,
                         String assignmentName,
                         String studentId,
                         String fileName,
                         Instant submittedAt,
                         SubmissionStatus status,
                         Double score,
                         String remarks) {
        this.id = id;
        this.assignmentId = assignmentId;
        this.assignmentName = assignmentName;
        this.studentId = studentId;
        this.fileName = fileName;
        this.submittedAt = submittedAt;
        this.status = status;
        this.score = score;
        this.remarks = remarks;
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

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(Instant submittedAt) {
        this.submittedAt = submittedAt;
    }

    public SubmissionStatus getStatus() {
        return status;
    }

    public void setStatus(SubmissionStatus status) {
        this.status = status;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
