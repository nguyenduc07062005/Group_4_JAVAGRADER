package com.group4.javagrader.dto;

import java.time.Instant;
import java.util.List;

public class ReportDto {

    private Long submissionId;
    private String assignmentName;
    private String studentId;
    private Instant generatedAt;
    private double totalScore;
    private double maxScore;
    private int passedTestCases;
    private int totalTestCases;
    private int oopViolations;
    private String plagiarismStatus;
    private List<ProblemBreakdown> problems;
    private List<TestCaseResult> testCases;
    private List<OopViolation> oopViolationsDetail;
    private List<String> logLines;
    private String downloadUrl;

    public ReportDto() {
    }

    public ReportDto(Long submissionId,
                     String assignmentName,
                     String studentId,
                     Instant generatedAt,
                     double totalScore,
                     double maxScore,
                     int passedTestCases,
                     int totalTestCases,
                     int oopViolations,
                     String plagiarismStatus,
                     List<ProblemBreakdown> problems,
                     List<TestCaseResult> testCases,
                     List<OopViolation> oopViolationsDetail,
                     List<String> logLines,
                     String downloadUrl) {
        this.submissionId = submissionId;
        this.assignmentName = assignmentName;
        this.studentId = studentId;
        this.generatedAt = generatedAt;
        this.totalScore = totalScore;
        this.maxScore = maxScore;
        this.passedTestCases = passedTestCases;
        this.totalTestCases = totalTestCases;
        this.oopViolations = oopViolations;
        this.plagiarismStatus = plagiarismStatus;
        this.problems = problems;
        this.testCases = testCases;
        this.oopViolationsDetail = oopViolationsDetail;
        this.logLines = logLines;
        this.downloadUrl = downloadUrl;
    }

    public Long getSubmissionId() {
        return submissionId;
    }

    public void setSubmissionId(Long submissionId) {
        this.submissionId = submissionId;
    }

    public String getAssignmentName() {
        return assignmentName;
    }

    public void setAssignmentName(String assignmentName) {
        this.assignmentName = assignmentName;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public Instant getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(Instant generatedAt) {
        this.generatedAt = generatedAt;
    }

    public double getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(double totalScore) {
        this.totalScore = totalScore;
    }

    public double getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(double maxScore) {
        this.maxScore = maxScore;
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

    public int getOopViolations() {
        return oopViolations;
    }

    public void setOopViolations(int oopViolations) {
        this.oopViolations = oopViolations;
    }

    public String getPlagiarismStatus() {
        return plagiarismStatus;
    }

    public void setPlagiarismStatus(String plagiarismStatus) {
        this.plagiarismStatus = plagiarismStatus;
    }

    public List<ProblemBreakdown> getProblems() {
        return problems;
    }

    public void setProblems(List<ProblemBreakdown> problems) {
        this.problems = problems;
    }

    public List<TestCaseResult> getTestCases() {
        return testCases;
    }

    public void setTestCases(List<TestCaseResult> testCases) {
        this.testCases = testCases;
    }

    public List<OopViolation> getOopViolationsDetail() {
        return oopViolationsDetail;
    }

    public void setOopViolationsDetail(List<OopViolation> oopViolationsDetail) {
        this.oopViolationsDetail = oopViolationsDetail;
    }

    public List<String> getLogLines() {
        return logLines;
    }

    public void setLogLines(List<String> logLines) {
        this.logLines = logLines;
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }

    public void setDownloadUrl(String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }

    public static class ProblemBreakdown {
        private String title;
        private String description;
        private double score;
        private double maxScore;

        public ProblemBreakdown() {
        }

        public ProblemBreakdown(String title, String description, double score, double maxScore) {
            this.title = title;
            this.description = description;
            this.score = score;
            this.maxScore = maxScore;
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

        public double getScore() {
            return score;
        }

        public void setScore(double score) {
            this.score = score;
        }

        public double getMaxScore() {
            return maxScore;
        }

        public void setMaxScore(double maxScore) {
            this.maxScore = maxScore;
        }
    }

    public static class TestCaseResult {
        private String testCaseId;
        private String result;
        private String expected;
        private String actual;
        private int weightPercent;

        public TestCaseResult() {
        }

        public TestCaseResult(String testCaseId,
                              String result,
                              String expected,
                              String actual,
                              int weightPercent) {
            this.testCaseId = testCaseId;
            this.result = result;
            this.expected = expected;
            this.actual = actual;
            this.weightPercent = weightPercent;
        }

        public String getTestCaseId() {
            return testCaseId;
        }

        public void setTestCaseId(String testCaseId) {
            this.testCaseId = testCaseId;
        }

        public String getResult() {
            return result;
        }

        public void setResult(String result) {
            this.result = result;
        }

        public String getExpected() {
            return expected;
        }

        public void setExpected(String expected) {
            this.expected = expected;
        }

        public String getActual() {
            return actual;
        }

        public void setActual(String actual) {
            this.actual = actual;
        }

        public int getWeightPercent() {
            return weightPercent;
        }

        public void setWeightPercent(int weightPercent) {
            this.weightPercent = weightPercent;
        }
    }

    public static class OopViolation {
        private String rule;
        private String detail;
        private String severity;
        private double penalty;

        public OopViolation() {
        }

        public OopViolation(String rule, String detail, String severity, double penalty) {
            this.rule = rule;
            this.detail = detail;
            this.severity = severity;
            this.penalty = penalty;
        }

        public String getRule() {
            return rule;
        }

        public void setRule(String rule) {
            this.rule = rule;
        }

        public String getDetail() {
            return detail;
        }

        public void setDetail(String detail) {
            this.detail = detail;
        }

        public String getSeverity() {
            return severity;
        }

        public void setSeverity(String severity) {
            this.severity = severity;
        }

        public double getPenalty() {
            return penalty;
        }

        public void setPenalty(double penalty) {
            this.penalty = penalty;
        }
    }
}
