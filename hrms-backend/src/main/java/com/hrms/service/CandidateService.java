package com.hrms.service;

import com.hrms.dto.ats.CandidateResponse;
import com.hrms.entity.Candidate;
import com.hrms.entity.CandidateStage;
import com.hrms.entity.JobPosting;
import com.hrms.exception.BadRequestException;
import com.hrms.exception.ResourceNotFoundException;
import com.hrms.mapper.AtsMapper;
import com.hrms.repository.CandidateRepository;
import com.hrms.repository.JobPostingRepository;
import com.hrms.storage.FileStorageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class CandidateService {

    private final CandidateRepository candidateRepository;
    private final JobPostingRepository jobPostingRepository;
    private final AtsMapper atsMapper;
    private final FileStorageService fileStorageService;

    public CandidateService(
            CandidateRepository candidateRepository,
            JobPostingRepository jobPostingRepository,
            AtsMapper atsMapper,
            FileStorageService fileStorageService
    ) {
        this.candidateRepository = candidateRepository;
        this.jobPostingRepository = jobPostingRepository;
        this.atsMapper = atsMapper;
        this.fileStorageService = fileStorageService;
    }

    @Transactional(readOnly = true)
    public List<CandidateResponse> findByJobPosting(Long jobPostingId) {
        return candidateRepository.findByJobPostingIdOrderByCreatedAtDesc(jobPostingId).stream()
                .map(atsMapper::toResponse)
                .toList();
    }

    @Transactional
    public CandidateResponse create(
            Long jobPostingId, String fullName, String email, String phone, String source, String notes, MultipartFile resume) {
        JobPosting jobPosting = jobPostingRepository.findById(jobPostingId)
                .orElseThrow(() -> new ResourceNotFoundException("Job posting not found with id: " + jobPostingId));

        Candidate candidate = new Candidate();
        candidate.setJobPosting(jobPosting);
        candidate.setFullName(fullName);
        candidate.setEmail(email);
        candidate.setPhone(phone);
        candidate.setSource(source);
        candidate.setNotes(notes);
        candidate.setStage(CandidateStage.APPLIED);

        if (resume != null && !resume.isEmpty()) {
            candidate.setResumePath(fileStorageService.store("resumes", resume));
        }

        return atsMapper.toResponse(candidateRepository.save(candidate));
    }

    @Transactional
    public CandidateResponse updateStage(Long candidateId, String stage) {
        Candidate candidate = getOrThrow(candidateId);
        candidate.setStage(parseStage(stage));
        return atsMapper.toResponse(candidateRepository.save(candidate));
    }

    @Transactional(readOnly = true)
    public Candidate getForResumeDownload(Long candidateId) {
        Candidate candidate = getOrThrow(candidateId);
        if (candidate.getResumePath() == null) {
            throw new ResourceNotFoundException("No resume attached to this candidate");
        }
        return candidate;
    }

    public java.nio.file.Path resolveResumePath(String relativePath) {
        return fileStorageService.resolve(relativePath);
    }

    private CandidateStage parseStage(String stage) {
        try {
            return CandidateStage.valueOf(stage.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid candidate stage: " + stage);
        }
    }

    private Candidate getOrThrow(Long id) {
        return candidateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate not found with id: " + id));
    }
}
