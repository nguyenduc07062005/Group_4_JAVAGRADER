package com.group4.javagrader.dto;

import com.group4.javagrader.entity.AssignmentMode;

public class AssignmentSummaryDto {

    private Long id;
    private String assignmentCode;
    private String name;
    private String semester;
    private AssignmentMode mode;
    private int submittedCount;
    private int studentCount;
    private String status;

    public AssignmentSummaryDto() {
    }

    public AssignmentSummaryDto(Long id,
                                String assignmentCode,
                                String name,
                                String semester,
                                AssignmentMode mode,
                                int submittedCount,
                                int studentCount,
                                String status) {
        this.id = id;
        this.assignmentCode = assignmentCode;
        this.name = name;
        this.semester = semester;
        this.mode = mode;
        this.submittedCount = submittedCount;
        this.studentCount = studentCount;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAssignmentCode() {
        return assignmentCode;
    }

    public void setAssignmentCode(String assignmentCode) {
        this.assignmentCode = assignmentCode;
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

    public int getSubmittedCount() {
        return submittedCount;
    }

    public void setSubmittedCount(int submittedCount) {
        this.submittedCount = submittedCount;
    }

    public int getStudentCount() {
        return studentCount;
    }

    public void setStudentCount(int studentCount) {
        this.studentCount = studentCount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
