package com.hrms.controller;

import com.hrms.dto.common.ApiResponse;
import com.hrms.dto.pms.GoalRequest;
import com.hrms.dto.pms.GoalResponse;
import com.hrms.dto.pms.GoalStatusUpdateRequest;
import com.hrms.dto.pms.KeyResultProgressRequest;
import com.hrms.security.CustomUserDetails;
import com.hrms.service.EmployeeService;
import com.hrms.service.GoalService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pms/goals")
public class GoalController {

    private final GoalService goalService;
    private final EmployeeService employeeService;

    public GoalController(GoalService goalService, EmployeeService employeeService) {
        this.goalService = goalService;
        this.employeeService = employeeService;
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<ApiResponse<List<GoalResponse>>> mine(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(ApiResponse.success(goalService.getForEmployee(currentEmployeeId(principal))));
    }

    @GetMapping("/team")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER')")
    public ResponseEntity<ApiResponse<List<GoalResponse>>> team(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(ApiResponse.success(goalService.getForTeam(currentEmployeeId(principal))));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<ApiResponse<GoalResponse>> create(
            @AuthenticationPrincipal CustomUserDetails principal, @Valid @RequestBody GoalRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Goal created", goalService.create(currentEmployeeId(principal), request)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<ApiResponse<GoalResponse>> updateStatus(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody GoalStatusUpdateRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Goal status updated", goalService.updateStatus(id, currentEmployeeId(principal), request.status())));
    }

    @PatchMapping("/{id}/key-results/{keyResultId}")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<ApiResponse<GoalResponse>> updateKeyResultProgress(
            @PathVariable Long id,
            @PathVariable Long keyResultId,
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody KeyResultProgressRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                "Key result updated",
                goalService.updateKeyResultProgress(id, keyResultId, currentEmployeeId(principal), request.currentValue())));
    }

    private Long currentEmployeeId(CustomUserDetails principal) {
        return employeeService.findByUserId(principal.getId()).id();
    }
}
