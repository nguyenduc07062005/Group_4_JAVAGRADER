package com.group4.javagrader.dto;

import com.group4.javagrader.entity.SubmissionStatus;
import javax.validation.constraints.NotNull;

public class SubmissionStatusUpdateRequest {

    @NotNull
    private SubmissionStatus status;

    private String remarks;

    public SubmissionStatusUpdateRequest() {
    }

    public SubmissionStatusUpdateRequest(SubmissionStatus status, String remarks) {
        this.status = status;
        this.remarks = remarks;
    }

    public SubmissionStatus getStatus() {
        return status;
    }

    public void setStatus(SubmissionStatus status) {
        this.status = status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
