package com.group4.javagrader.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.group4.javagrader.dto.AssignmentAssetDto;
import com.group4.javagrader.dto.AssignmentAssetType;
import com.group4.javagrader.entity.Assignment;
import com.group4.javagrader.exception.ResourceNotFoundException;
import com.group4.javagrader.repository.AssignmentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

@Service
public class AssignmentAssetService {

    private final AssignmentRepository assignmentRepository;
    private final ObjectMapper objectMapper;
    private final Path assetsRoot;

    public AssignmentAssetService(AssignmentRepository assignmentRepository,
                                  ObjectMapper objectMapper,
                                  @Value("${app.storage.assignment-assets-dir}") String assignmentAssetsDir) {
        this.assignmentRepository = assignmentRepository;
        this.objectMapper = objectMapper;
        this.assetsRoot = Paths.get(assignmentAssetsDir).toAbsolutePath().normalize();
    }

    @Transactional
    public AssignmentAssetDto uploadAsset(Long assignmentId, AssignmentAssetType assetType, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("A non-empty file is required.");
        }

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        String sanitizedFileName = sanitizeFilename(file.getOriginalFilename());
        validateAsset(assetType, sanitizedFileName, file);

        Path assetDir = resolveAssetDirectory(assignment, assetType);
        try {
            Files.createDirectories(assetDir);
            clearExistingFiles(assetDir);
            Path targetFile = assetDir.resolve(sanitizedFileName).normalize();
            if (!targetFile.startsWith(assetDir)) {
                throw new IllegalArgumentException("Resolved asset path is invalid.");
            }
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to store assignment asset.", ex);
        }

        updateAssignmentReference(assignment, assetType, sanitizedFileName);
        assignmentRepository.save(assignment);
        return toDto(assignment.getId(), assetType, sanitizedFileName);
    }

    public Path resolveAsset(Long assignmentId, AssignmentAssetType assetType) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));
        String fileName = currentFileName(assignment, assetType);
        if (fileName == null || fileName.isBlank()) {
            throw new ResourceNotFoundException("Assignment asset not found");
        }

        Path assetDir = resolveAssetDirectory(assignment, assetType);
        Path resolved = assetDir.resolve(fileName).normalize();
        if (!resolved.startsWith(assetDir) || !Files.exists(resolved) || !Files.isRegularFile(resolved)) {
            throw new ResourceNotFoundException("Assignment asset not found");
        }
        return resolved;
    }

    private void validateAsset(AssignmentAssetType assetType, String fileName, MultipartFile file) {
        String normalizedName = fileName.toLowerCase(Locale.ROOT);
        switch (assetType) {
            case DESCRIPTION -> validateDescriptionAsset(normalizedName);
            case RULE_CONFIG -> validateRuleConfigAsset(normalizedName, file);
            default -> throw new IllegalArgumentException("Unsupported assignment asset type.");
        }
    }

    private void validateDescriptionAsset(String fileName) {
        boolean allowed = fileName.endsWith(".pdf")
                || fileName.endsWith(".txt")
                || fileName.endsWith(".md")
                || fileName.endsWith(".doc")
                || fileName.endsWith(".docx");
        if (!allowed) {
            throw new IllegalArgumentException("Description document must be PDF, TXT, MD, DOC, or DOCX.");
        }
    }

    private void validateRuleConfigAsset(String fileName, MultipartFile file) {
        if (!fileName.endsWith(".json")) {
            throw new IllegalArgumentException("Rule config file must be a .json file.");
        }
        try {
            JsonNode node = objectMapper.readTree(file.getBytes());
            if (node == null || !node.isObject()) {
                throw new IllegalArgumentException("Rule config JSON must be a JSON object.");
            }
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (IOException ex) {
            throw new IllegalArgumentException("Rule config file must contain valid JSON.");
        }
    }

    private void clearExistingFiles(Path assetDir) throws IOException {
        if (!Files.exists(assetDir)) {
            return;
        }
        try (var files = Files.list(assetDir)) {
            files.filter(Files::isRegularFile).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException ex) {
                    throw new IllegalStateException("Failed to replace existing assignment asset.", ex);
                }
            });
        }
    }

    private void updateAssignmentReference(Assignment assignment, AssignmentAssetType assetType, String fileName) {
        switch (assetType) {
            case DESCRIPTION -> assignment.setDescriptionFileName(fileName);
            case RULE_CONFIG -> assignment.setRuleConfigFileName(fileName);
            default -> throw new IllegalArgumentException("Unsupported assignment asset type.");
        }
    }

    private String currentFileName(Assignment assignment, AssignmentAssetType assetType) {
        return switch (assetType) {
            case DESCRIPTION -> assignment.getDescriptionFileName();
            case RULE_CONFIG -> assignment.getRuleConfigFileName();
        };
    }

    private Path resolveAssetDirectory(Assignment assignment, AssignmentAssetType assetType) {
        return assetsRoot
                .resolve(safeDirectoryName(assignment.getAssignmentCode()))
                .resolve(assetType.getStorageFolder())
                .normalize();
    }

    private String sanitizeFilename(String originalName) {
        String candidate = originalName == null ? "asset.bin" : Paths.get(originalName).getFileName().toString();
        String sanitized = candidate.replaceAll("[^a-zA-Z0-9._-]", "_");
        return sanitized.isBlank() ? "asset.bin" : sanitized;
    }

    private String safeDirectoryName(String assignmentCode) {
        String sanitized = (assignmentCode == null ? "assignment" : assignmentCode).replaceAll("[^a-zA-Z0-9_-]", "_");
        return sanitized.isBlank() ? "assignment" : sanitized;
    }

    private AssignmentAssetDto toDto(Long assignmentId, AssignmentAssetType assetType, String fileName) {
        return new AssignmentAssetDto(
                assetType,
                fileName,
                "/api/assignments/" + assignmentId + "/assets/" + assetType.name() + "/download"
        );
    }
}
