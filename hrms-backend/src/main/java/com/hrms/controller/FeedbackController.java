package com.hrms.controller;

import com.hrms.dto.common.ApiResponse;
import com.hrms.dto.pms.FeedbackRequest;
import com.hrms.dto.pms.FeedbackResponse;
import com.hrms.security.CustomUserDetails;
import com.hrms.service.EmployeeService;
import com.hrms.service.FeedbackService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pms/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final EmployeeService employeeService;

    public FeedbackController(FeedbackService feedbackService, EmployeeService employeeService) {
        this.feedbackService = feedbackService;
        this.employeeService = employeeService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<ApiResponse<FeedbackResponse>> give(
            @AuthenticationPrincipal CustomUserDetails principal, @Valid @RequestBody FeedbackRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Feedback shared", feedbackService.give(currentEmployeeId(principal), request)));
    }

    @GetMapping("/received")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<ApiResponse<List<FeedbackResponse>>> received(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(ApiResponse.success(feedbackService.getReceived(currentEmployeeId(principal))));
    }

    @GetMapping("/given")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<ApiResponse<List<FeedbackResponse>>> given(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(ApiResponse.success(feedbackService.getGiven(currentEmployeeId(principal))));
    }

    private Long currentEmployeeId(CustomUserDetails principal) {
        return employeeService.findByUserId(principal.getId()).id();
    }
}
