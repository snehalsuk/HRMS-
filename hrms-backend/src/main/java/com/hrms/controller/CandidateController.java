package com.hrms.controller;

import com.hrms.dto.ats.CandidateResponse;
import com.hrms.dto.ats.CandidateStageUpdateRequest;
import com.hrms.dto.common.ApiResponse;
import com.hrms.entity.Candidate;
import com.hrms.exception.BadRequestException;
import com.hrms.service.CandidateService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.util.List;

@RestController
@RequestMapping("/api/ats")
public class CandidateController {

    private final CandidateService candidateService;

    public CandidateController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @GetMapping("/job-postings/{jobPostingId}/candidates")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER')")
    public ResponseEntity<ApiResponse<List<CandidateResponse>>> findByJobPosting(@PathVariable Long jobPostingId) {
        return ResponseEntity.ok(ApiResponse.success(candidateService.findByJobPosting(jobPostingId)));
    }

    @PostMapping(value = "/job-postings/{jobPostingId}/candidates", consumes = "multipart/form-data")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<CandidateResponse>> create(
            @PathVariable Long jobPostingId,
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String source,
            @RequestParam(required = false) String notes,
            @RequestPart(required = false) MultipartFile resume) {
        CandidateResponse response = candidateService.create(jobPostingId, fullName, email, phone, source, notes, resume);
        return ResponseEntity.ok(ApiResponse.success("Candidate added", response));
    }

    @PatchMapping("/candidates/{id}/stage")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER')")
    public ResponseEntity<ApiResponse<CandidateResponse>> updateStage(
            @PathVariable Long id, @Valid @RequestBody CandidateStageUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Candidate stage updated", candidateService.updateStage(id, request.stage())));
    }

    @GetMapping("/candidates/{id}/resume")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER')")
    public ResponseEntity<Resource> downloadResume(@PathVariable Long id) {
        Candidate candidate = candidateService.getForResumeDownload(id);
        try {
            Resource resource = new UrlResource(candidateService.resolveResumePath(candidate.getResumePath()).toUri());
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
        } catch (MalformedURLException e) {
            throw new BadRequestException("Could not resolve resume file");
        }
    }
}
