package com.group4.javagrader.entity;

import javax.persistence.*;

@Entity
public class Problem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Assignment assignment;

    private String title;

    @Column(length = 2000)
    private String description;

    private String entryPoint;

    private int testCaseCount;

    private double logicWeight;

    private double oopWeight;

    @Column(length = 4000)
    private String configJson;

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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getEntryPoint() {
        return entryPoint;
    }

    public void setEntryPoint(String entryPoint) {
        this.entryPoint = entryPoint;
    }

    public int getTestCaseCount() {
        return testCaseCount;
    }

    public void setTestCaseCount(int testCaseCount) {
        this.testCaseCount = testCaseCount;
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

    public String getConfigJson() {
        return configJson;
    }

    public void setConfigJson(String configJson) {
        this.configJson = configJson;
    }
}
