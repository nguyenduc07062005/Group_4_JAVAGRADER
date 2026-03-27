package com.group4.javagrader.grading.config;

public class SystemConfig {

    private int timeoutSeconds = 5;
    private int maxThreads = 8;
    private double plagiarismThreshold = 0.8;

    public int getTimeoutSeconds() {
        return timeoutSeconds;
    }

    public void setTimeoutSeconds(int timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
    }

    public int getMaxThreads() {
        return maxThreads;
    }

    public void setMaxThreads(int maxThreads) {
        this.maxThreads = maxThreads;
    }

    public double getPlagiarismThreshold() {
        return plagiarismThreshold;
    }

    public void setPlagiarismThreshold(double plagiarismThreshold) {
        this.plagiarismThreshold = plagiarismThreshold;
    }
}
