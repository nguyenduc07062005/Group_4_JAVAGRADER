package com.group4.javagrader.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class ProblemRequest {

    private Long id;

    @NotBlank
    private String title;

    @NotBlank
    private String description;

    @NotBlank
    private String entryPoint;

    @NotNull
    private Integer testCaseCount;

    @NotNull
    private Double logicWeight;

    @NotNull
    private Double oopWeight;

    private String configJson;

    public ProblemRequest() {
    }

    public ProblemRequest(Long id,
                          String title,
                          String description,
                          String entryPoint,
                          Integer testCaseCount,
                          Double logicWeight,
                          Double oopWeight,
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

    public Integer getTestCaseCount() {
        return testCaseCount;
    }

    public void setTestCaseCount(Integer testCaseCount) {
        this.testCaseCount = testCaseCount;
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

    public String getConfigJson() {
        return configJson;
    }

    public void setConfigJson(String configJson) {
        this.configJson = configJson;
    }
}
