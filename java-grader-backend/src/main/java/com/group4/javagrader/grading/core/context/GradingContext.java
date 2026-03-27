package com.group4.javagrader.grading.core.context;

import com.group4.javagrader.grading.config.AssignmentConfig;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GradingContext {

    private String studentId;
    private String assignmentCode;
    private Path rawZip;
    private Path innerZip;
    private Path workingDirectory;
    private Path compiledOutputDirectory;
    private AssignmentConfig assignmentConfig;
    private final Map<String, Object> metadata = new HashMap<>();
    private final Map<String, Double> phaseScores = new HashMap<>();
    private final List<String> logs = new ArrayList<>();
    private boolean valid = true;

    public void log(String message) {
        logs.add(message);
    }

    public void invalidate(String message) {
        valid = false;
        logs.add(message);
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getAssignmentCode() {
        return assignmentCode;
    }

    public void setAssignmentCode(String assignmentCode) {
        this.assignmentCode = assignmentCode;
    }

    public Path getRawZip() {
        return rawZip;
    }

    public void setRawZip(Path rawZip) {
        this.rawZip = rawZip;
    }

    public Path getInnerZip() {
        return innerZip;
    }

    public void setInnerZip(Path innerZip) {
        this.innerZip = innerZip;
    }

    public Path getWorkingDirectory() {
        return workingDirectory;
    }

    public void setWorkingDirectory(Path workingDirectory) {
        this.workingDirectory = workingDirectory;
    }

    public Path getCompiledOutputDirectory() {
        return compiledOutputDirectory;
    }

    public void setCompiledOutputDirectory(Path compiledOutputDirectory) {
        this.compiledOutputDirectory = compiledOutputDirectory;
    }

    public AssignmentConfig getAssignmentConfig() {
        return assignmentConfig;
    }

    public void setAssignmentConfig(AssignmentConfig assignmentConfig) {
        this.assignmentConfig = assignmentConfig;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public Map<String, Double> getPhaseScores() {
        return phaseScores;
    }

    public List<String> getLogs() {
        return logs;
    }

    public boolean isValid() {
        return valid;
    }
}
