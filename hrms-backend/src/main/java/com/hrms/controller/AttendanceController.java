package com.hrms.controller;

import com.hrms.dto.attendance.AttendanceResponse;
import com.hrms.dto.attendance.ClockInRequest;
import com.hrms.dto.attendance.ClockOutRequest;
import com.hrms.dto.common.ApiResponse;
import com.hrms.dto.common.PageResponse;
import com.hrms.security.CustomUserDetails;
import com.hrms.service.AttendanceService;
import com.hrms.service.EmployeeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final EmployeeService employeeService;

    public AttendanceController(AttendanceService attendanceService, EmployeeService employeeService) {
        this.attendanceService = attendanceService;
        this.employeeService = employeeService;
    }

    @PostMapping("/clock-in")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<ApiResponse<AttendanceResponse>> clockIn(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestBody(required = false) ClockInRequest request,
            HttpServletRequest httpRequest) {
        Long employeeId = currentEmployeeId(principal);
        AttendanceResponse response = attendanceService.clockIn(employeeId, request, clientIp(httpRequest));
        return ResponseEntity.ok(ApiResponse.success("Clocked in", response));
    }

    @PostMapping("/clock-out")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<ApiResponse<AttendanceResponse>> clockOut(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestBody(required = false) ClockOutRequest request,
            HttpServletRequest httpRequest) {
        Long employeeId = currentEmployeeId(principal);
        AttendanceResponse response = attendanceService.clockOut(employeeId, request, clientIp(httpRequest));
        return ResponseEntity.ok(ApiResponse.success("Clocked out", response));
    }

    @GetMapping("/today")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<ApiResponse<AttendanceResponse>> today(@AuthenticationPrincipal CustomUserDetails principal) {
        Long employeeId = currentEmployeeId(principal);
        return ResponseEntity.ok(ApiResponse.success(attendanceService.getToday(employeeId)));
    }

    @GetMapping("/history")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<ApiResponse<PageResponse<AttendanceResponse>>> history(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PageableDefault(size = 30) Pageable pageable) {
        Long employeeId = currentEmployeeId(principal);
        return ResponseEntity.ok(ApiResponse.success(attendanceService.getHistory(employeeId, pageable)));
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER')")
    public ResponseEntity<ApiResponse<PageResponse<AttendanceResponse>>> historyForEmployee(
            @PathVariable Long employeeId,
            @PageableDefault(size = 30) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(attendanceService.getHistory(employeeId, pageable)));
    }

    @GetMapping("/team")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER')")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> team(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        Long managerId = currentEmployeeId(principal);
        return ResponseEntity.ok(ApiResponse.success(attendanceService.getTeamAttendance(managerId, start, end)));
    }

    private Long currentEmployeeId(CustomUserDetails principal) {
        return employeeService.findByUserId(principal.getId()).id();
    }

    private String clientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
