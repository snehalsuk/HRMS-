package com.hrms.controller;

import com.hrms.dto.analytics.AttendanceTrendPoint;
import com.hrms.dto.analytics.HeadcountByDepartmentResponse;
import com.hrms.dto.analytics.LeaveUsagePoint;
import com.hrms.dto.analytics.PayrollCostPoint;
import com.hrms.dto.common.ApiResponse;
import com.hrms.service.AnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@PreAuthorize("hasAnyRole('ADMIN','HR')")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/headcount-by-department")
    public ResponseEntity<ApiResponse<List<HeadcountByDepartmentResponse>>> headcountByDepartment() {
        return ResponseEntity.ok(ApiResponse.success(analyticsService.headcountByDepartment()));
    }

    @GetMapping("/attendance-trend")
    public ResponseEntity<ApiResponse<List<AttendanceTrendPoint>>> attendanceTrend(
            @RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(ApiResponse.success(analyticsService.attendanceTrend(days)));
    }

    @GetMapping("/leave-usage")
    public ResponseEntity<ApiResponse<List<LeaveUsagePoint>>> leaveUsage(
            @RequestParam(required = false) Integer year) {
        int resolvedYear = year != null ? year : LocalDate.now().getYear();
        return ResponseEntity.ok(ApiResponse.success(analyticsService.leaveUsage(resolvedYear)));
    }

    @GetMapping("/payroll-cost-trend")
    public ResponseEntity<ApiResponse<List<PayrollCostPoint>>> payrollCostTrend(
            @RequestParam(defaultValue = "6") int months) {
        return ResponseEntity.ok(ApiResponse.success(analyticsService.payrollCostTrend(months)));
    }
}
