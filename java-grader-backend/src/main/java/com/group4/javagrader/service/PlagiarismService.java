package com.group4.javagrader.service;

import com.group4.javagrader.dto.PlagiarismFlagDto;
import com.group4.javagrader.dto.PlagiarismReviewRequest;
import com.group4.javagrader.entity.PlagiarismFlag;
import com.group4.javagrader.entity.PlagiarismStatus;
import com.group4.javagrader.exception.ResourceNotFoundException;
import com.group4.javagrader.repository.PlagiarismFlagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PlagiarismService {

    private final PlagiarismFlagRepository flagRepository;

    public PlagiarismService(PlagiarismFlagRepository flagRepository) {
        this.flagRepository = flagRepository;
    }

    public List<PlagiarismFlagDto> listFlags(PlagiarismStatus status) {
        List<PlagiarismFlag> flags = status == null ? flagRepository.findAll() : flagRepository.findByStatus(status);
        return flags.stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional
    public PlagiarismFlagDto reviewFlag(Long id, PlagiarismReviewRequest request) {
        PlagiarismFlag flag = flagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Plagiarism flag not found"));
        flag.setStatus(request.status());
        flag.setNotes(request.notes());
        flag.setReviewedAt(Instant.now());
        return toDto(flag);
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
