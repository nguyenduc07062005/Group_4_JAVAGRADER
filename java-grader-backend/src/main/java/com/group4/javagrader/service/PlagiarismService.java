package com.group4.javagrader.service;

import com.group4.javagrader.dto.PlagiarismFlagDto;
import com.group4.javagrader.dto.PlagiarismRunResultDto;
import com.group4.javagrader.dto.PlagiarismReviewRequest;
import com.group4.javagrader.entity.Assignment;
import com.group4.javagrader.entity.PlagiarismFlag;
import com.group4.javagrader.entity.PlagiarismStatus;
import com.group4.javagrader.entity.Submission;
import com.group4.javagrader.entity.SubmissionStatus;
import com.group4.javagrader.exception.ResourceNotFoundException;
import com.group4.javagrader.repository.AssignmentRepository;
import com.group4.javagrader.repository.PlagiarismFlagRepository;
import com.group4.javagrader.repository.SubmissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PlagiarismService {

    private final AssignmentRepository assignmentRepository;
    private final PlagiarismFlagRepository flagRepository;
    private final SubmissionRepository submissionRepository;

    public PlagiarismService(AssignmentRepository assignmentRepository,
                             PlagiarismFlagRepository flagRepository,
                             SubmissionRepository submissionRepository) {
        this.assignmentRepository = assignmentRepository;
        this.flagRepository = flagRepository;
        this.submissionRepository = submissionRepository;
    }

    public List<PlagiarismFlagDto> listFlags(Long assignmentId, PlagiarismStatus status) {
        List<PlagiarismFlag> flags;
        if (assignmentId != null && status != null) {
            flags = flagRepository.findByAssignmentIdAndStatus(assignmentId, status);
        } else if (assignmentId != null) {
            flags = flagRepository.findByAssignmentId(assignmentId);
        } else if (status != null) {
            flags = flagRepository.findByStatus(status);
        } else {
            flags = flagRepository.findAll();
        }
        return flags.stream()
                .sorted(Comparator.comparing(PlagiarismFlag::getSimilarityPercent).reversed())
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public PlagiarismRunResultDto runCheck(Long assignmentId) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        List<Submission> comparableSubmissions = submissionRepository.findByAssignmentId(assignmentId).stream()
                .filter(this::isComparableSubmission)
                .collect(Collectors.toList());

        List<PlagiarismFlag> existingFlags = flagRepository.findByAssignmentId(assignmentId);
        Map<String, PlagiarismFlag> reviewedFlags = new HashMap<>();
        List<PlagiarismFlag> removableFlags = new ArrayList<>();
        for (PlagiarismFlag flag : existingFlags) {
            if (flag.getStatus() == PlagiarismStatus.REVIEWED) {
                reviewedFlags.put(flagKey(flag.getLeftSubmissionId(), flag.getRightSubmissionId()), flag);
            } else {
                removableFlags.add(flag);
            }
        }
        if (!removableFlags.isEmpty()) {
            flagRepository.deleteAll(removableFlags);
        }

        Set<Long> blockedSubmissionIds = new HashSet<>();
        List<PlagiarismFlag> generatedFlags = new ArrayList<>();
        for (int leftIndex = 0; leftIndex < comparableSubmissions.size(); leftIndex++) {
            Submission left = comparableSubmissions.get(leftIndex);
            for (int rightIndex = leftIndex + 1; rightIndex < comparableSubmissions.size(); rightIndex++) {
                Submission right = comparableSubmissions.get(rightIndex);
                int similarity = calculateSimilarity(left, right);
                if (similarity < assignment.getPlagiarismThreshold()) {
                    continue;
                }

                String flagKey = flagKey(left.getId(), right.getId());
                PlagiarismFlag flag = reviewedFlags.getOrDefault(flagKey, new PlagiarismFlag());
                flag.setAssignment(assignment);
                flag.setLeftSubmissionId(left.getId());
                flag.setRightSubmissionId(right.getId());
                flag.setLeftStudentId(left.getStudentId());
                flag.setRightStudentId(right.getStudentId());
                flag.setSimilarityPercent(similarity);
                if (flag.getStatus() != PlagiarismStatus.REVIEWED) {
                    flag.setStatus(PlagiarismStatus.BLOCKED);
                    flag.setNotes("Blocked by identical normalized Java source fingerprint.");
                    blockedSubmissionIds.add(left.getId());
                    blockedSubmissionIds.add(right.getId());
                }
                generatedFlags.add(flag);
            }
        }

        if (!generatedFlags.isEmpty()) {
            flagRepository.saveAll(generatedFlags);
        }

        int clearedSubmissions = releaseClearedSubmissions(comparableSubmissions, blockedSubmissionIds);
        int blockedSubmissions = blockFlaggedSubmissions(comparableSubmissions, blockedSubmissionIds);

        assignment.setStatus(blockedSubmissionIds.isEmpty() ? "READY_FOR_BATCH" : "PLAGIARISM_BLOCKED");
        assignmentRepository.save(assignment);

        return new PlagiarismRunResultDto(
                assignmentId,
                comparableSubmissions.size(),
                generatedFlags.size(),
                blockedSubmissions,
                clearedSubmissions,
                generatedFlags.isEmpty()
                        ? "No plagiarism matches were found above the configured threshold."
                        : "Plagiarism gate refreshed for the selected assignment."
        );
    }

    @Transactional
    public PlagiarismFlagDto reviewFlag(Long id, PlagiarismReviewRequest request) {
        PlagiarismFlag flag = flagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Plagiarism flag not found"));
        flag.setStatus(request.getStatus());
        flag.setNotes(request.getNotes());
        flag.setReviewedAt(Instant.now());
        syncSubmissionStatus(flag);
        refreshAssignmentStatus(flag.getAssignment());
        return toDto(flag);
    }

    private int blockFlaggedSubmissions(List<Submission> submissions, Set<Long> blockedSubmissionIds) {
        int blockedCount = 0;
        for (Submission submission : submissions) {
            if (!blockedSubmissionIds.contains(submission.getId())) {
                continue;
            }
            if (submission.getStatus() != SubmissionStatus.PLAGIARISM_BLOCKED) {
                blockedCount++;
            }
            submission.setStatus(SubmissionStatus.PLAGIARISM_BLOCKED);
            submission.setRemarks("Blocked by plagiarism gate pending teacher review.");
        }
        submissionRepository.saveAll(submissions);
        return blockedCount;
    }

    private int releaseClearedSubmissions(List<Submission> submissions, Set<Long> blockedSubmissionIds) {
        int clearedCount = 0;
        for (Submission submission : submissions) {
            if (blockedSubmissionIds.contains(submission.getId())) {
                continue;
            }
            if (submission.getStatus() == SubmissionStatus.PLAGIARISM_BLOCKED) {
                submission.setStatus(SubmissionStatus.VALIDATED);
                submission.setRemarks("Plagiarism gate cleared. Ready for batch grading.");
                clearedCount++;
            }
        }
        submissionRepository.saveAll(submissions);
        return clearedCount;
    }

    private void syncSubmissionStatus(PlagiarismFlag flag) {
        releaseSubmissionIfPossible(flag.getAssignment(), flag.getLeftSubmissionId(), flag.getId(), flag.getStatus());
        releaseSubmissionIfPossible(flag.getAssignment(), flag.getRightSubmissionId(), flag.getId(), flag.getStatus());
    }

    private void releaseSubmissionIfPossible(Assignment assignment,
                                             Long submissionId,
                                             Long currentFlagId,
                                             PlagiarismStatus currentStatus) {
        if (submissionId == null) {
            return;
        }
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found for plagiarism review"));

        boolean hasAnotherBlockingFlag = flagRepository.findByAssignmentId(assignment.getId()).stream()
                .filter(flag -> !Objects.equals(flag.getId(), currentFlagId))
                .filter(flag -> flag.getStatus() == PlagiarismStatus.BLOCKED)
                .anyMatch(flag -> Objects.equals(flag.getLeftSubmissionId(), submissionId)
                        || Objects.equals(flag.getRightSubmissionId(), submissionId));

        if (currentStatus == PlagiarismStatus.BLOCKED || hasAnotherBlockingFlag) {
            submission.setStatus(SubmissionStatus.PLAGIARISM_BLOCKED);
            submission.setRemarks("Blocked by plagiarism gate pending teacher review.");
        } else {
            submission.setStatus(SubmissionStatus.VALIDATED);
            submission.setRemarks("Plagiarism gate cleared by teacher review.");
        }
        submissionRepository.save(submission);
    }

    private void refreshAssignmentStatus(Assignment assignment) {
        boolean hasBlockedFlags = flagRepository.findByAssignmentIdAndStatus(assignment.getId(), PlagiarismStatus.BLOCKED)
                .stream()
                .findAny()
                .isPresent();
        assignment.setStatus(hasBlockedFlags ? "PLAGIARISM_BLOCKED" : "READY_FOR_BATCH");
        assignmentRepository.save(assignment);
    }

    private boolean isComparableSubmission(Submission submission) {
        return submission.getContentFingerprint() != null
                && !submission.getContentFingerprint().isBlank()
                && submission.getStatus() != SubmissionStatus.REJECTED;
    }

    private int calculateSimilarity(Submission left, Submission right) {
        return left.getContentFingerprint().equals(right.getContentFingerprint()) ? 96 : 0;
    }

    private String flagKey(Long leftSubmissionId, Long rightSubmissionId) {
        long low = Math.min(leftSubmissionId, rightSubmissionId);
        long high = Math.max(leftSubmissionId, rightSubmissionId);
        return low + ":" + high;
    }

    private PlagiarismFlagDto toDto(PlagiarismFlag flag) {
        return new PlagiarismFlagDto(
                flag.getId(),
                flag.getAssignment() != null ? flag.getAssignment().getId() : null,
                flag.getAssignment() != null ? flag.getAssignment().getName() : null,
                flag.getLeftStudentId(),
                flag.getRightStudentId(),
                flag.getSimilarityPercent(),
                flag.getStatus(),
                flag.getNotes(),
                flag.getReviewedAt()
        );
    }
}
