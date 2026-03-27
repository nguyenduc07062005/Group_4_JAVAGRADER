package com.group4.javagrader.dto;

public class AssignmentAssetDto {

    private AssignmentAssetType assetType;
    private String fileName;
    private String downloadUrl;

    public AssignmentAssetDto() {
    }

    public AssignmentAssetDto(AssignmentAssetType assetType, String fileName, String downloadUrl) {
        this.assetType = assetType;
        this.fileName = fileName;
        this.downloadUrl = downloadUrl;
    }

    public AssignmentAssetType getAssetType() {
        return assetType;
    }

    public void setAssetType(AssignmentAssetType assetType) {
        this.assetType = assetType;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }

    public void setDownloadUrl(String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }
}
