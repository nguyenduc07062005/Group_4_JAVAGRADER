package com.group4.javagrader.entity;

import javax.persistence.*;

import java.time.Instant;

@Entity
public class PlagiarismFlag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Assignment assignment;

    private Long leftSubmissionId;

    private Long rightSubmissionId;

    private String leftStudentId;

    private String rightStudentId;

    private int similarityPercent;

    @Enumerated(EnumType.STRING)
    private PlagiarismStatus status;

    @Column(length = 2000)
    private String notes;

    private Instant reviewedAt;

    // getters and setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Assignment getAssignment() {
        return assignment;
    }

    public void setAssignment(Assignment assignment) {
        this.assignment = assignment;
    }

    public Long getLeftSubmissionId() {
        return leftSubmissionId;
    }

    public void setLeftSubmissionId(Long leftSubmissionId) {
        this.leftSubmissionId = leftSubmissionId;
    }

    public Long getRightSubmissionId() {
        return rightSubmissionId;
    }

    public void setRightSubmissionId(Long rightSubmissionId) {
        this.rightSubmissionId = rightSubmissionId;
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
