package com.group4.javagrader.dto;

import javax.validation.constraints.NotBlank;

public class SubmissionCreateRequest {

    @NotBlank
    private String studentId;

    @NotBlank
    private String fileName;

    public SubmissionCreateRequest() {
    }

    public SubmissionCreateRequest(String studentId, String fileName) {
        this.studentId = studentId;
        this.fileName = fileName;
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
}
