package com.hrms.controller;

import com.hrms.dto.ats.JobPostingRequest;
import com.hrms.dto.ats.JobPostingResponse;
import com.hrms.dto.common.ApiResponse;
import com.hrms.service.JobPostingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ats/job-postings")
public class JobPostingController {

    private final JobPostingService jobPostingService;

    public JobPostingController(JobPostingService jobPostingService) {
        this.jobPostingService = jobPostingService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<ApiResponse<List<JobPostingResponse>>> findAll() {
        return ResponseEntity.ok(ApiResponse.success(jobPostingService.findAll()));
    }

    @GetMapping("/open")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<ApiResponse<List<JobPostingResponse>>> findOpen() {
        return ResponseEntity.ok(ApiResponse.success(jobPostingService.findOpen()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<JobPostingResponse>> create(@Valid @RequestBody JobPostingRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Job posting created", jobPostingService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<JobPostingResponse>> update(
            @PathVariable Long id, @Valid @RequestBody JobPostingRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Job posting updated", jobPostingService.update(id, request)));
    }
}
