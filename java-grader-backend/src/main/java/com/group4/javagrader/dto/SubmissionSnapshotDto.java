package com.group4.javagrader.dto;

public class SubmissionSnapshotDto {

    private long queued;
    private long grading;
    private long done;
    private long failed;
    private long plagiarismBlocked;

    public SubmissionSnapshotDto() {
    }

    public SubmissionSnapshotDto(long queued, long grading, long done, long failed, long plagiarismBlocked) {
        this.queued = queued;
        this.grading = grading;
        this.done = done;
        this.failed = failed;
        this.plagiarismBlocked = plagiarismBlocked;
    }

    public long getQueued() {
        return queued;
    }

    public void setQueued(long queued) {
        this.queued = queued;
    }

    public long getGrading() {
        return grading;
    }

    public void setGrading(long grading) {
        this.grading = grading;
    }

    public long getDone() {
        return done;
    }

    public void setDone(long done) {
        this.done = done;
    }

    public long getFailed() {
        return failed;
    }

    public void setFailed(long failed) {
        this.failed = failed;
    }

    public long getPlagiarismBlocked() {
        return plagiarismBlocked;
    }

    public void setPlagiarismBlocked(long plagiarismBlocked) {
        this.plagiarismBlocked = plagiarismBlocked;
    }
}
