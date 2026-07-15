package com.hrms.controller;

import com.hrms.dto.ats.InterviewRequest;
import com.hrms.dto.ats.InterviewResponse;
import com.hrms.dto.ats.InterviewStatusUpdateRequest;
import com.hrms.dto.common.ApiResponse;
import com.hrms.service.InterviewService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ats/interviews")
public class InterviewController {

    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    @GetMapping("/candidate/{candidateId}")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER')")
    public ResponseEntity<ApiResponse<List<InterviewResponse>>> byCandidate(@PathVariable Long candidateId) {
        return ResponseEntity.ok(ApiResponse.success(interviewService.findByCandidate(candidateId)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<InterviewResponse>> schedule(@Valid @RequestBody InterviewRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Interview scheduled", interviewService.schedule(request)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER')")
    public ResponseEntity<ApiResponse<InterviewResponse>> updateStatus(
            @PathVariable Long id, @Valid @RequestBody InterviewStatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Interview status updated", interviewService.updateStatus(id, request.status())));
    }
}
