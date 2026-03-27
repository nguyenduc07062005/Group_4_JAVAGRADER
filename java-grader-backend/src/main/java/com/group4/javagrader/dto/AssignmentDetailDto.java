package com.group4.javagrader.dto;

import com.group4.javagrader.entity.AssignmentMode;

import java.util.List;

public class AssignmentDetailDto {

    private Long id;
    private String assignmentCode;
    private String name;
    private String semester;
    private AssignmentMode mode;
    private String description;
    private String descriptionFileName;
    private String normalizationRules;
    private int plagiarismThreshold;
    private double logicWeight;
    private double oopWeight;
    private String ruleConfigFileName;
    private String status;
    private List<ProblemDto> problems;
    private SubmissionSnapshotDto submissionSnapshot;

    public AssignmentDetailDto() {
    }

    public AssignmentDetailDto(Long id,
                               String assignmentCode,
                               String name,
                               String semester,
                               AssignmentMode mode,
                               String description,
                               String descriptionFileName,
                               String normalizationRules,
                               int plagiarismThreshold,
                               double logicWeight,
                               double oopWeight,
                               String ruleConfigFileName,
                               String status,
                               List<ProblemDto> problems,
                               SubmissionSnapshotDto submissionSnapshot) {
        this.id = id;
        this.assignmentCode = assignmentCode;
        this.name = name;
        this.semester = semester;
        this.mode = mode;
        this.description = description;
        this.descriptionFileName = descriptionFileName;
        this.normalizationRules = normalizationRules;
        this.plagiarismThreshold = plagiarismThreshold;
        this.logicWeight = logicWeight;
        this.oopWeight = oopWeight;
        this.ruleConfigFileName = ruleConfigFileName;
        this.status = status;
        this.problems = problems;
        this.submissionSnapshot = submissionSnapshot;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDescriptionFileName() {
        return descriptionFileName;
    }

    public void setDescriptionFileName(String descriptionFileName) {
        this.descriptionFileName = descriptionFileName;
    }

    public String getNormalizationRules() {
        return normalizationRules;
    }

    public void setNormalizationRules(String normalizationRules) {
        this.normalizationRules = normalizationRules;
    }

    public int getPlagiarismThreshold() {
        return plagiarismThreshold;
    }

    public void setPlagiarismThreshold(int plagiarismThreshold) {
        this.plagiarismThreshold = plagiarismThreshold;
    }

    public double getLogicWeight() {
        return logicWeight;
    }

    public void setLogicWeight(double logicWeight) {
        this.logicWeight = logicWeight;
    }

    public double getOopWeight() {
        return oopWeight;
    }

    public void setOopWeight(double oopWeight) {
        this.oopWeight = oopWeight;
    }

    public String getRuleConfigFileName() {
        return ruleConfigFileName;
    }

    public void setRuleConfigFileName(String ruleConfigFileName) {
        this.ruleConfigFileName = ruleConfigFileName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<ProblemDto> getProblems() {
        return problems;
    }

    public void setProblems(List<ProblemDto> problems) {
        this.problems = problems;
    }

    public SubmissionSnapshotDto getSubmissionSnapshot() {
        return submissionSnapshot;
    }

    public void setSubmissionSnapshot(SubmissionSnapshotDto submissionSnapshot) {
        this.submissionSnapshot = submissionSnapshot;
    }
}
