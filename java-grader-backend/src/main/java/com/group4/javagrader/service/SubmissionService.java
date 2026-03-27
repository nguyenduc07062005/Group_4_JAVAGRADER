package com.group4.javagrader.service;

import com.group4.javagrader.dto.SubmissionCreateRequest;
import com.group4.javagrader.dto.SubmissionDto;
import com.group4.javagrader.dto.SubmissionStatusUpdateRequest;
import com.group4.javagrader.entity.Assignment;
import com.group4.javagrader.entity.Submission;
import com.group4.javagrader.entity.SubmissionStatus;
import com.group4.javagrader.exception.ResourceNotFoundException;
import com.group4.javagrader.repository.AssignmentRepository;
import com.group4.javagrader.repository.SubmissionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class SubmissionService {

    private static final Pattern STUDENT_ID_PATTERN = Pattern.compile("SE\\d{5}");
    private static final Pattern STUDENT_ID_IN_FILE_PATTERN = Pattern.compile("SE\\d{5}");

    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;
    private final SubmissionArchiveValidationService archiveValidationService;
    private final Path uploadsRoot;

    public SubmissionService(AssignmentRepository assignmentRepository,
                             SubmissionRepository submissionRepository,
                             SubmissionArchiveValidationService archiveValidationService,
                             @Value("${app.storage.uploads-dir}") String uploadsDir) {
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
        this.archiveValidationService = archiveValidationService;
        this.uploadsRoot = Paths.get(uploadsDir).toAbsolutePath().normalize();
    }

    @Transactional
    public SubmissionDto createSubmission(Long assignmentId, SubmissionCreateRequest request) {
        validateStudentId(request.getStudentId());
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));
        Submission submission = new Submission();
        submission.setAssignment(assignment);
        submission.setStudentId(request.getStudentId());
        submission.setFileName(request.getFileName());
        submission.setStoragePath(null);
        submission.setWorkspacePath(null);
        submission.setContentFingerprint(null);
        submission.setSubmittedAt(Instant.now());
        submission.setStatus(SubmissionStatus.QUEUED);
        submission = submissionRepository.save(submission);
        return toDto(submission);
    }

    @Transactional
    public List<SubmissionDto> uploadSubmissions(Long assignmentId, MultipartFile[] files) {
        if (files == null || files.length == 0) {
            throw new IllegalArgumentException("At least one ZIP file is required.");
        }

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        List<SubmissionDto> uploaded = new ArrayList<>();
        for (MultipartFile file : files) {
            uploaded.add(handleSingleUpload(assignment, file));
        }
        return uploaded;
    }

    public List<SubmissionDto> listByAssignment(Long assignmentId) {
        return submissionRepository.findByAssignmentId(assignmentId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public SubmissionDto getSubmission(Long submissionId) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found"));
        return toDto(submission);
    }

    @Transactional
    public SubmissionDto updateStatus(Long submissionId, SubmissionStatusUpdateRequest request) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found"));
        submission.setStatus(request.getStatus());
        submission.setRemarks(request.getRemarks());
        if (request.getStatus() == SubmissionStatus.DONE && submission.getSubmittedAt() == null) {
            submission.setSubmittedAt(Instant.now());
        }
        return toDto(submission);
    }

    private void validateStudentId(String studentId) {
        if (!STUDENT_ID_PATTERN.matcher(studentId).matches()) {
            throw new IllegalArgumentException("Student ID must match pattern SE#####");
        }
    }

    private SubmissionDto handleSingleUpload(Assignment assignment, MultipartFile file) {
        String originalName = sanitizeFilename(file != null ? file.getOriginalFilename() : null);
        String studentId = extractStudentId(originalName);
        Submission submission = new Submission();
        submission.setAssignment(assignment);
        submission.setStudentId(studentId);
        submission.setFileName(originalName);
        submission.setSubmittedAt(Instant.now());
        submission.setStatus(SubmissionStatus.UPLOADED);
        submission = submissionRepository.save(submission);

        if (file == null || file.isEmpty()) {
            return rejectSubmission(submission, assignment, "Rejected: uploaded file is empty.");
        }

        if (!looksLikeZip(originalName)) {
            return rejectSubmission(submission, assignment, "Rejected: only .zip files are accepted.");
        }

        if (!hasZipSignature(file)) {
            return rejectSubmission(submission, assignment, "Rejected: file content is not a valid ZIP signature.");
        }

        try {
            Path assignmentDir = uploadsRoot.resolve(safeDirectoryName(assignment.getAssignmentCode()));
            Files.createDirectories(assignmentDir);
            String storedName = UUID.randomUUID() + "-" + originalName;
            Path storedPath = assignmentDir.resolve(storedName).normalize();
            if (!storedPath.startsWith(assignmentDir)) {
                throw new IllegalArgumentException("Resolved upload path is invalid.");
            }
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, storedPath, StandardCopyOption.REPLACE_EXISTING);
            }
            submission.setStoragePath(storedPath.toString());
            SubmissionArchiveValidationService.ArchiveValidationResult validationResult =
                    archiveValidationService.validate(assignment, submission, storedPath);
            submission.setWorkspacePath(validationResult.getWorkspacePath());
            submission.setContentFingerprint(validationResult.getContentFingerprint());
            submission.setStatus(validationResult.isValid() ? SubmissionStatus.VALIDATED : SubmissionStatus.REJECTED);
            submission.setRemarks(validationResult.getRemarks());
            assignment.setStatus(validationResult.isValid() ? "SUBMISSIONS_VALIDATED" : "VALIDATION_ISSUES");
            assignmentRepository.save(assignment);
            return toDto(submissionRepository.save(submission));
        } catch (IOException ex) {
            return rejectSubmission(submission, assignment, "Rejected: failed to store file.");
        }
    }

    private SubmissionDto rejectSubmission(Submission submission, Assignment assignment, String remarks) {
        submission.setStatus(SubmissionStatus.REJECTED);
        submission.setRemarks(remarks);
        assignment.setStatus("VALIDATION_ISSUES");
        assignmentRepository.save(assignment);
        return toDto(submissionRepository.save(submission));
    }

    private boolean looksLikeZip(String fileName) {
        return fileName.toLowerCase(Locale.ROOT).endsWith(".zip");
    }

    private boolean hasZipSignature(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            byte[] header = inputStream.readNBytes(4);
            return header.length >= 2 && header[0] == 'P' && header[1] == 'K';
        } catch (IOException ex) {
            return false;
        }
    }

    private String sanitizeFilename(String originalName) {
        String candidate = originalName == null ? "submission.zip" : Paths.get(originalName).getFileName().toString();
        String sanitized = candidate.replaceAll("[^a-zA-Z0-9._-]", "_");
        return sanitized.isBlank() ? "submission.zip" : sanitized;
    }

    private String safeDirectoryName(String assignmentCode) {
        String sanitized = (assignmentCode == null ? "assignment" : assignmentCode).replaceAll("[^a-zA-Z0-9_-]", "_");
        return sanitized.isBlank() ? "assignment" : sanitized;
    }

    private String extractStudentId(String fileName) {
        var matcher = STUDENT_ID_IN_FILE_PATTERN.matcher(fileName);
        return matcher.find() ? matcher.group() : "UNMAPPED";
    }

    private SubmissionDto toDto(Submission submission) {
        Assignment assignment = submission.getAssignment();
        return new SubmissionDto(
                submission.getId(),
                assignment != null ? assignment.getId() : null,
                assignment != null ? assignment.getName() : null,
                submission.getStudentId(),
                submission.getFileName(),
                submission.getStoragePath(),
                submission.getSubmittedAt(),
                submission.getStatus(),
                submission.getScore(),
                submission.getRemarks()
        );
    }
}
