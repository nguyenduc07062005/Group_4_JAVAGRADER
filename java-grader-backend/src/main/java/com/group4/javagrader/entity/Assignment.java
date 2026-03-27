package com.group4.javagrader.entity;

import javax.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Assignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String assignmentCode;

    private String name;

    private String semester;

    @Enumerated(EnumType.STRING)
    private AssignmentMode mode;

    @Column(length = 2000)
    private String description;

    private String descriptionFileName;

    private String normalizationRules;

    private int plagiarismThreshold;

    private double logicWeight;

    private double oopWeight;

    private String ruleConfigFileName;

    private Instant createdAt;

    private String status;

    @OneToMany(mappedBy = "assignment", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Problem> problems = new ArrayList<>();

    @OneToMany(mappedBy = "assignment", fetch = FetchType.LAZY)
    private List<Submission> submissions = new ArrayList<>();

    public void addProblem(Problem problem) {
        problems.add(problem);
        problem.setAssignment(this);
    }

    public void removeProblem(Problem problem) {
        problems.remove(problem);
        problem.setAssignment(null);
    }

    // getters and setters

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

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<Problem> getProblems() {
        return problems;
    }

    public void setProblems(List<Problem> problems) {
        this.problems = problems;
    }

    public List<Submission> getSubmissions() {
        return submissions;
    }

    public void setSubmissions(List<Submission> submissions) {
        this.submissions = submissions;
    }
}
