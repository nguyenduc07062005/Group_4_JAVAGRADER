package com.group4.javagrader.service;

import com.group4.javagrader.entity.Assignment;
import com.group4.javagrader.entity.Problem;
import com.group4.javagrader.entity.Submission;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
public class SubmissionArchiveValidationService {

    private static final Pattern PACKAGE_PATTERN =
            Pattern.compile("(?m)^\\s*package\\s+([a-zA-Z_][\\w.]*)\\s*;");

    private static final Set<String> BLOCKED_EXTENSIONS =
            Set.of(".class", ".jar", ".exe", ".bat", ".sh", ".zip");

    private final Path workspacesRoot;

    public SubmissionArchiveValidationService(@Value("${app.storage.workspaces-dir}") String workspacesDir) {
        this.workspacesRoot = Paths.get(workspacesDir).toAbsolutePath().normalize();
    }

    public ArchiveValidationResult validate(Assignment assignment, Submission submission, Path storedZipPath) {
        List<String> reasons = new ArrayList<>();
        Map<String, String> javaSources = new TreeMap<>();
        Set<String> detectedEntrypoints = new java.util.HashSet<>();
        int fileCount = 0;

        Path workspaceDir = workspacesRoot
                .resolve(safeDirectoryName(assignment.getAssignmentCode()))
                .resolve("submission-" + submission.getId())
                .normalize();

        try {
            Files.createDirectories(workspaceDir);
            try (ZipInputStream zipInputStream = new ZipInputStream(Files.newInputStream(storedZipPath))) {
                ZipEntry entry;
                while ((entry = zipInputStream.getNextEntry()) != null) {
                    if (entry.isDirectory()) {
                        continue;
                    }

                    String entryName = normalizeEntryName(entry.getName());
                    if (entryName.isBlank()) {
                        reasons.add("ZIP contains an unnamed entry.");
                        continue;
                    }
                    if (isUnsafeEntry(entryName)) {
                        reasons.add("ZIP contains an unsafe path: " + entryName);
                        continue;
                    }

                    fileCount++;
                    String lowerCaseEntry = entryName.toLowerCase(Locale.ROOT);
                    if (hasBlockedExtension(lowerCaseEntry)) {
                        reasons.add("ZIP contains blocked artifact: " + entryName);
                    }

                    Path extractedFile = workspaceDir.resolve(entryName).normalize();
                    if (!extractedFile.startsWith(workspaceDir)) {
                        reasons.add("ZIP entry escapes the workspace root: " + entryName);
                        continue;
                    }

                    if (extractedFile.getParent() != null) {
                        Files.createDirectories(extractedFile.getParent());
                    }

                    byte[] content = zipInputStream.readAllBytes();
                    Files.write(extractedFile, content);

                    if (!lowerCaseEntry.endsWith(".java")) {
                        continue;
                    }

                    String source = new String(content, StandardCharsets.UTF_8);
                    validatePackagePath(entryName, source, reasons);
                    javaSources.put(entryName, source);
                    detectedEntrypoints.add(fileNameWithoutExtension(entryName));
                }
            }
        } catch (IOException ex) {
            return ArchiveValidationResult.invalid(
                    workspaceDir.toString(),
                    "Rejected: failed to extract ZIP archive for validation."
            );
        }

        if (fileCount == 0) {
            reasons.add("ZIP does not contain any files.");
        }
        if (javaSources.isEmpty()) {
            reasons.add("ZIP does not contain any Java source files.");
        }

        List<String> missingEntrypoints = assignment.getProblems().stream()
                .map(Problem::getEntryPoint)
                .filter(entryPoint -> entryPoint != null && !entryPoint.isBlank())
                .distinct()
                .filter(entryPoint -> !detectedEntrypoints.contains(entryPoint))
                .sorted()
                .toList();
        if (!missingEntrypoints.isEmpty()) {
            reasons.add("Missing required entrypoint file(s): " + String.join(", ", missingEntrypoints) + ".");
        }

        if (!reasons.isEmpty()) {
            return ArchiveValidationResult.invalid(workspaceDir.toString(), String.join(" ", reasons));
        }

        String fingerprint = buildFingerprint(javaSources);
        String remarks = "Validated: "
                + fileCount
                + " file(s), "
                + javaSources.size()
                + " Java source file(s), "
                + assignment.getProblems().size()
                + " configured problem(s) matched.";
        return ArchiveValidationResult.valid(workspaceDir.toString(), fingerprint, remarks);
    }

    private void validatePackagePath(String entryName, String source, List<String> reasons) {
        Matcher matcher = PACKAGE_PATTERN.matcher(source);
        if (!matcher.find()) {
            return;
        }

        String packageName = matcher.group(1);
        String expectedSuffix = packageName.replace('.', '/') + "/" + fileName(entryName);
        if (!entryName.endsWith(expectedSuffix)) {
            reasons.add("Package path mismatch for " + entryName + " (expected suffix " + expectedSuffix + ").");
        }
    }

    private String buildFingerprint(Map<String, String> javaSources) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            javaSources.entrySet().stream()
                    .sorted(Comparator.comparing(Map.Entry::getKey))
                    .forEach(entry -> {
                        digest.update(entry.getKey().getBytes(StandardCharsets.UTF_8));
                        digest.update((byte) '\n');
                        digest.update(normalizeSource(entry.getValue()).getBytes(StandardCharsets.UTF_8));
                    });
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 digest is not available.", ex);
        }
    }

    private String normalizeSource(String source) {
        String withoutBlockComments = source.replaceAll("(?s)/\\*.*?\\*/", "");
        String withoutLineComments = withoutBlockComments.replaceAll("(?m)//.*$", "");
        return withoutLineComments.replaceAll("\\s+", "");
    }

    private String normalizeEntryName(String entryName) {
        return entryName == null ? "" : entryName.replace('\\', '/').trim();
    }

    private boolean isUnsafeEntry(String entryName) {
        return entryName.startsWith("/")
                || entryName.contains("../")
                || entryName.contains("..\\")
                || entryName.contains(":");
    }

    private boolean hasBlockedExtension(String entryName) {
        return BLOCKED_EXTENSIONS.stream().anyMatch(entryName::endsWith);
    }

    private String fileName(String entryName) {
        int slashIndex = entryName.lastIndexOf('/');
        return slashIndex >= 0 ? entryName.substring(slashIndex + 1) : entryName;
    }

    private String fileNameWithoutExtension(String entryName) {
        String fileName = fileName(entryName);
        int dotIndex = fileName.lastIndexOf('.');
        return dotIndex >= 0 ? fileName.substring(0, dotIndex) : fileName;
    }

    private String safeDirectoryName(String assignmentCode) {
        String sanitized = (assignmentCode == null ? "assignment" : assignmentCode).replaceAll("[^a-zA-Z0-9_-]", "_");
        return sanitized.isBlank() ? "assignment" : sanitized;
    }

    public static class ArchiveValidationResult {
        private final boolean valid;
        private final String workspacePath;
        private final String contentFingerprint;
        private final String remarks;

        private ArchiveValidationResult(boolean valid, String workspacePath, String contentFingerprint, String remarks) {
            this.valid = valid;
            this.workspacePath = workspacePath;
            this.contentFingerprint = contentFingerprint;
            this.remarks = remarks;
        }

        public static ArchiveValidationResult valid(String workspacePath, String contentFingerprint, String remarks) {
            return new ArchiveValidationResult(true, workspacePath, contentFingerprint, remarks);
        }

        public static ArchiveValidationResult invalid(String workspacePath, String remarks) {
            return new ArchiveValidationResult(false, workspacePath, null, remarks);
        }

        public boolean isValid() {
            return valid;
        }

        public String getWorkspacePath() {
            return workspacePath;
        }

        public String getContentFingerprint() {
            return contentFingerprint;
        }

        public String getRemarks() {
            return remarks;
        }
    }
}
