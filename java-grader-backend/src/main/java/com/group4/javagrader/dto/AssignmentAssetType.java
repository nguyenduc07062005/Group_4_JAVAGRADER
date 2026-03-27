package com.group4.javagrader.dto;

public enum AssignmentAssetType {
    DESCRIPTION("description"),
    RULE_CONFIG("rule-config");

    private final String storageFolder;

    AssignmentAssetType(String storageFolder) {
        this.storageFolder = storageFolder;
    }

    public String getStorageFolder() {
        return storageFolder;
    }
}
