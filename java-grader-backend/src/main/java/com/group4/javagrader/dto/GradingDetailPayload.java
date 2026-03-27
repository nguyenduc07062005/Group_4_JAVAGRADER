package com.group4.javagrader.dto;

import java.util.ArrayList;
import java.util.List;

public class GradingDetailPayload {

    private List<ReportDto.ProblemBreakdown> problems = new ArrayList<>();
    private List<ReportDto.TestCaseResult> testCases = new ArrayList<>();
    private List<ReportDto.OopViolation> oopViolations = new ArrayList<>();
    private List<String> logLines = new ArrayList<>();
    private int passedTestCases;
    private int totalTestCases;

    public List<ReportDto.ProblemBreakdown> getProblems() {
        return problems;
    }

    public void setProblems(List<ReportDto.ProblemBreakdown> problems) {
        this.problems = problems;
    }

    public List<ReportDto.TestCaseResult> getTestCases() {
        return testCases;
    }

    public void setTestCases(List<ReportDto.TestCaseResult> testCases) {
        this.testCases = testCases;
    }

    public List<ReportDto.OopViolation> getOopViolations() {
        return oopViolations;
    }

    public void setOopViolations(List<ReportDto.OopViolation> oopViolations) {
        this.oopViolations = oopViolations;
    }

    public List<String> getLogLines() {
        return logLines;
    }

    public void setLogLines(List<String> logLines) {
        this.logLines = logLines;
    }

    public int getPassedTestCases() {
        return passedTestCases;
    }

    public void setPassedTestCases(int passedTestCases) {
        this.passedTestCases = passedTestCases;
    }

    public int getTotalTestCases() {
        return totalTestCases;
    }

    public void setTotalTestCases(int totalTestCases) {
        this.totalTestCases = totalTestCases;
    }
}
