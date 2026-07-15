package com.hrms.controller;

import com.hrms.dto.common.ApiResponse;
import com.hrms.dto.pms.AppraisalResponse;
import com.hrms.dto.pms.HrCalibrationRequest;
import com.hrms.dto.pms.ManagerReviewRequest;
import com.hrms.dto.pms.SelfAssessmentRequest;
import com.hrms.security.CustomUserDetails;
import com.hrms.service.AppraisalService;
import com.hrms.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pms/appraisals")
public class AppraisalController {

    private final AppraisalService appraisalService;
    private final EmployeeService employeeService;

    public AppraisalController(AppraisalService appraisalService, EmployeeService employeeService) {
        this.appraisalService = appraisalService;
        this.employeeService = employeeService;
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<ApiResponse<List<AppraisalResponse>>> mine(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(ApiResponse.success(appraisalService.getMine(currentEmployeeId(principal))));
    }

    @GetMapping("/team")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER')")
    public ResponseEntity<ApiResponse<List<AppraisalResponse>>> team(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(ApiResponse.success(appraisalService.getForTeam(currentEmployeeId(principal))));
    }

    @GetMapping("/cycle/{cycleId}")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<List<AppraisalResponse>>> forCycle(@PathVariable Long cycleId) {
        return ResponseEntity.ok(ApiResponse.success(appraisalService.getForCycle(cycleId)));
    }

    @PostMapping("/{id}/self-assessment")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<ApiResponse<AppraisalResponse>> submitSelfAssessment(
            @PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal, @Valid @RequestBody SelfAssessmentRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                "Self-assessment submitted",
                appraisalService.submitSelfAssessment(id, currentEmployeeId(principal), request.selfAssessment())));
    }

    @PostMapping("/{id}/manager-review")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER')")
    public ResponseEntity<ApiResponse<AppraisalResponse>> submitManagerReview(
            @PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal, @Valid @RequestBody ManagerReviewRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                "Manager review submitted",
                appraisalService.submitManagerReview(id, currentEmployeeId(principal), request.managerReview(), request.managerScore())));
    }

    @PostMapping("/{id}/hr-calibration")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<AppraisalResponse>> submitHrCalibration(
            @PathVariable Long id, @Valid @RequestBody HrCalibrationRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                "HR calibration submitted",
                appraisalService.submitHrCalibration(id, request.hrCalibrationComments(), request.hrScore())));
    }

    private Long currentEmployeeId(CustomUserDetails principal) {
        return employeeService.findByUserId(principal.getId()).id();
    }
}
