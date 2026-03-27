package com.group4.javagrader.grading.config;

import java.util.ArrayList;
import java.util.List;

public class ProblemExecutionConfig {

    private String title;
    private String description;
    private String entryPoint;
    private int testCaseCount;
    private double logicWeight;
    private double oopWeight;
    private List<String> args = new ArrayList<>();
    private String expectedStdoutContains;
    private int expectedExitCode = 0;
    private long timeoutSeconds = 5L;
    private List<ExecutionTestCase> testCases = new ArrayList<>();
    private OopRuleConfig oopRules = new OopRuleConfig();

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

    public List<String> getArgs() {
        return args;
    }

    public void setArgs(List<String> args) {
        this.args = args;
    }

    public String getExpectedStdoutContains() {
        return expectedStdoutContains;
    }

    public void setExpectedStdoutContains(String expectedStdoutContains) {
        this.expectedStdoutContains = expectedStdoutContains;
    }

    public int getExpectedExitCode() {
        return expectedExitCode;
    }

    public void setExpectedExitCode(int expectedExitCode) {
        this.expectedExitCode = expectedExitCode;
    }

    public long getTimeoutSeconds() {
        return timeoutSeconds;
    }

    public void setTimeoutSeconds(long timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
    }

    public List<ExecutionTestCase> getTestCases() {
        return testCases;
    }

    public void setTestCases(List<ExecutionTestCase> testCases) {
        this.testCases = testCases;
    }

    public OopRuleConfig getOopRules() {
        return oopRules;
    }

    public void setOopRules(OopRuleConfig oopRules) {
        this.oopRules = oopRules;
    }

    public static class ExecutionTestCase {
        private String id;
        private List<String> args = new ArrayList<>();
        private String stdin;
        private String expectedStdout;
        private String expectedStdoutContains;
        private int expectedExitCode = 0;
        private long timeoutSeconds = 5L;
        private Integer weightPercent;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public List<String> getArgs() {
            return args;
        }

        public void setArgs(List<String> args) {
            this.args = args;
        }

        public String getStdin() {
            return stdin;
        }

        public void setStdin(String stdin) {
            this.stdin = stdin;
        }

        public String getExpectedStdout() {
            return expectedStdout;
        }

        public void setExpectedStdout(String expectedStdout) {
            this.expectedStdout = expectedStdout;
        }

        public String getExpectedStdoutContains() {
            return expectedStdoutContains;
        }

        public void setExpectedStdoutContains(String expectedStdoutContains) {
            this.expectedStdoutContains = expectedStdoutContains;
        }

        public int getExpectedExitCode() {
            return expectedExitCode;
        }

        public void setExpectedExitCode(int expectedExitCode) {
            this.expectedExitCode = expectedExitCode;
        }

        public long getTimeoutSeconds() {
            return timeoutSeconds;
        }

        public void setTimeoutSeconds(long timeoutSeconds) {
            this.timeoutSeconds = timeoutSeconds;
        }

        public Integer getWeightPercent() {
            return weightPercent;
        }

        public void setWeightPercent(Integer weightPercent) {
            this.weightPercent = weightPercent;
        }
    }

    public static class OopRuleConfig {
        private Integer minClassCount;
        private Boolean requirePackageDeclaration;
        private Boolean forbidPublicFields;
        private Boolean requireInheritance;
        private Boolean requireOverrideAnnotation;

        public Integer getMinClassCount() {
            return minClassCount;
        }

        public void setMinClassCount(Integer minClassCount) {
            this.minClassCount = minClassCount;
        }

        public Boolean getRequirePackageDeclaration() {
            return requirePackageDeclaration;
        }

        public void setRequirePackageDeclaration(Boolean requirePackageDeclaration) {
            this.requirePackageDeclaration = requirePackageDeclaration;
        }

        public Boolean getForbidPublicFields() {
            return forbidPublicFields;
        }

        public void setForbidPublicFields(Boolean forbidPublicFields) {
            this.forbidPublicFields = forbidPublicFields;
        }

        public Boolean getRequireInheritance() {
            return requireInheritance;
        }

        public void setRequireInheritance(Boolean requireInheritance) {
            this.requireInheritance = requireInheritance;
        }

        public Boolean getRequireOverrideAnnotation() {
            return requireOverrideAnnotation;
        }

        public void setRequireOverrideAnnotation(Boolean requireOverrideAnnotation) {
            this.requireOverrideAnnotation = requireOverrideAnnotation;
        }
    }
}
