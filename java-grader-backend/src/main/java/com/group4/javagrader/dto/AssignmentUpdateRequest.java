package com.group4.javagrader.dto;

import com.group4.javagrader.entity.AssignmentMode;
import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import java.util.List;

public class AssignmentUpdateRequest {

    @NotBlank
    private String assignmentCode;

    @NotBlank
    private String name;

    @NotBlank
    private String semester;

    @NotNull
    private AssignmentMode mode;

    @NotBlank
    private String description;

    private String descriptionFileName;

    @NotBlank
    private String normalizationRules;

    @NotNull
    @Min(0)
    @Max(100)
    private Integer plagiarismThreshold;

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("1.0")
    private Double logicWeight;

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("1.0")
    private Double oopWeight;

    private String ruleConfigFileName;

    @NotBlank
    private String status;

    @NotEmpty
    private List<ProblemRequest> problems;

    public AssignmentUpdateRequest() {
    }

    public AssignmentUpdateRequest(String assignmentCode,
                                   String name,
                                   String semester,
                                   AssignmentMode mode,
                                   String description,
                                   String descriptionFileName,
                                   String normalizationRules,
                                   Integer plagiarismThreshold,
                                   Double logicWeight,
                                   Double oopWeight,
                                   String ruleConfigFileName,
                                   String status,
                                   List<ProblemRequest> problems) {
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

    public Integer getPlagiarismThreshold() {
        return plagiarismThreshold;
    }

    public void setPlagiarismThreshold(Integer plagiarismThreshold) {
        this.plagiarismThreshold = plagiarismThreshold;
    }

    public Double getLogicWeight() {
        return logicWeight;
    }

    public void setLogicWeight(Double logicWeight) {
        this.logicWeight = logicWeight;
    }

    public Double getOopWeight() {
        return oopWeight;
    }

    public void setOopWeight(Double oopWeight) {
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

    public List<ProblemRequest> getProblems() {
        return problems;
    }

    public void setProblems(List<ProblemRequest> problems) {
        this.problems = problems;
    }
}
