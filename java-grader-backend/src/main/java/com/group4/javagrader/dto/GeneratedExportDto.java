package com.group4.javagrader.dto;

import java.time.Instant;

public class GeneratedExportDto {

    private String fileName;
    private String description;
    private String format;
    private long sizeBytes;
    private Instant generatedAt;
    private String downloadUrl;

    public GeneratedExportDto() {
    }

    public GeneratedExportDto(String fileName,
                              String description,
                              String format,
                              long sizeBytes,
                              Instant generatedAt,
                              String downloadUrl) {
        this.fileName = fileName;
        this.description = description;
        this.format = format;
        this.sizeBytes = sizeBytes;
        this.generatedAt = generatedAt;
        this.downloadUrl = downloadUrl;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public long getSizeBytes() {
        return sizeBytes;
    }

    public void setSizeBytes(long sizeBytes) {
        this.sizeBytes = sizeBytes;
    }

    public Instant getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(Instant generatedAt) {
        this.generatedAt = generatedAt;
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }

    public void setDownloadUrl(String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }
}
