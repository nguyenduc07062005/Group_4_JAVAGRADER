package com.group4.javagrader.grading.config;

import com.group4.javagrader.entity.AssignmentMode;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AssignmentConfig {

    private String assignmentCode;
    private AssignmentMode mode;
    private List<String> requiredFiles = new ArrayList<>();
    private List<ProblemExecutionConfig> problems = new ArrayList<>();
    private String packageFormat = "{studentId}";
    private Map<String, Double> weights = new HashMap<>();
    private String outputComparison = "EXACT";

    public String getAssignmentCode() {
        return assignmentCode;
    }

    public void setAssignmentCode(String assignmentCode) {
        this.assignmentCode = assignmentCode;
    }

    public AssignmentMode getMode() {
        return mode;
    }

    public void setMode(AssignmentMode mode) {
        this.mode = mode;
    }

    public List<String> getRequiredFiles() {
        return requiredFiles;
    }

    public void setRequiredFiles(List<String> requiredFiles) {
        this.requiredFiles = requiredFiles;
    }

    public List<ProblemExecutionConfig> getProblems() {
        return problems;
    }

    public void setProblems(List<ProblemExecutionConfig> problems) {
        this.problems = problems;
    }

    public String getPackageFormat() {
        return packageFormat;
    }

    public void setPackageFormat(String packageFormat) {
        this.packageFormat = packageFormat;
    }

    public Map<String, Double> getWeights() {
        return weights;
    }

    public void setWeights(Map<String, Double> weights) {
        this.weights = weights;
    }

    public String getOutputComparison() {
        return outputComparison;
    }

    public void setOutputComparison(String outputComparison) {
        this.outputComparison = outputComparison;
    }
}
