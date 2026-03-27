package com.group4.javagrader.entity;

public enum SubmissionStatus {
    UPLOADED,
    VALIDATED,
    REJECTED,
    QUEUED,
    GRADING,
    DONE,
    FAILED_COMPILE,
    FAILED_TESTS,
    PLAGIARISM_BLOCKED
}
