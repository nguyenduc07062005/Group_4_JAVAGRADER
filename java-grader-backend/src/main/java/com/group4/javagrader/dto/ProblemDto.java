package com.group4.javagrader.dto;

public class ProblemDto {

    private Long id;
    private String title;
    private String description;
    private String entryPoint;
    private int testCaseCount;
    private double logicWeight;
    private double oopWeight;
    private String configJson;

    public ProblemDto() {
    }

    public ProblemDto(Long id,
                      String title,
                      String description,
                      String entryPoint,
                      int testCaseCount,
                      double logicWeight,
                      double oopWeight,
                      String configJson) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.entryPoint = entryPoint;
        this.testCaseCount = testCaseCount;
        this.logicWeight = logicWeight;
        this.oopWeight = oopWeight;
        this.configJson = configJson;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
