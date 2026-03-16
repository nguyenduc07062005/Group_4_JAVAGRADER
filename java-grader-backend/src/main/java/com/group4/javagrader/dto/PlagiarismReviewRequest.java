package com.group4.javagrader.dto;

import com.group4.javagrader.entity.PlagiarismStatus;
import javax.validation.constraints.NotNull;

public class PlagiarismReviewRequest {

    @NotNull
    private PlagiarismStatus status;

    private String notes;

    public PlagiarismReviewRequest() {
    }

    public PlagiarismReviewRequest(PlagiarismStatus status, String notes) {
        this.status = status;
        this.notes = notes;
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
}
