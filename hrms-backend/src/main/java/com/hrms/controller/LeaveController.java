package com.hrms.controller;

import com.hrms.dto.common.ApiResponse;
import com.hrms.dto.common.PageResponse;
import com.hrms.dto.leave.LeaveBalanceResponse;
import com.hrms.dto.leave.LeaveDecisionRequest;
import com.hrms.dto.leave.LeaveRequestResponse;
import com.hrms.entity.LeaveRequest;
import com.hrms.exception.BadRequestException;
import com.hrms.security.CustomUserDetails;
import com.hrms.service.EmployeeService;
import com.hrms.service.LeaveService;
import jakarta.validation.constraints.NotNull;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/leave")
public class LeaveController {

    private final LeaveService leaveService;
    private final EmployeeService employeeService;

    public LeaveController(LeaveService leaveService, EmployeeService employeeService) {
        this.leaveService = leaveService;
        this.employeeService = employeeService;
    }

    @GetMapping("/balances")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<ApiResponse<List<LeaveBalanceResponse>>> myBalances(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestParam(required = false) Integer year) {
        Long employeeId = currentEmployeeId(principal);
        int resolvedYear = year != null ? year : LocalDate.now().getYear();
        return ResponseEntity.ok(ApiResponse.success(leaveService.getBalances(employeeId, resolvedYear)));
    }

    @GetMapping("/balances/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER')")
    public ResponseEntity<ApiResponse<List<LeaveBalanceResponse>>> balancesForEmployee(
            @PathVariable Long employeeId, @RequestParam(required = false) Integer year) {
        int resolvedYear = year != null ? year : LocalDate.now().getYear();
        return ResponseEntity.ok(ApiResponse.success(leaveService.getBalances(employeeId, resolvedYear)));
    }

    @PostMapping(value = "/requests", consumes = "multipart/form-data")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<ApiResponse<LeaveRequestResponse>> apply(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestParam @NotNull Long leaveTypeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam String reason,
            @RequestPart(required = false) MultipartFile document) {
        Long employeeId = currentEmployeeId(principal);
        LeaveRequestResponse response = leaveService.apply(employeeId, leaveTypeId, startDate, endDate, reason, document);
        return ResponseEntity.ok(ApiResponse.success("Leave request submitted", response));
    }

    @GetMapping("/requests/me")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<ApiResponse<PageResponse<LeaveRequestResponse>>> myRequests(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Long employeeId = currentEmployeeId(principal);
        return ResponseEntity.ok(ApiResponse.success(leaveService.getMyRequests(employeeId, pageable)));
    }

    @GetMapping("/requests/pending")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<PageResponse<LeaveRequestResponse>>> pending(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(leaveService.getPending(pageable)));
    }

    @GetMapping("/requests/pending/team")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER')")
    public ResponseEntity<ApiResponse<List<LeaveRequestResponse>>> pendingForTeam(
            @AuthenticationPrincipal CustomUserDetails principal) {
        Long managerId = currentEmployeeId(principal);
        return ResponseEntity.ok(ApiResponse.success(leaveService.getPendingForManager(managerId)));
    }

    @PostMapping("/requests/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER')")
    public ResponseEntity<ApiResponse<LeaveRequestResponse>> approve(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestBody(required = false) LeaveDecisionRequest request) {
        Long approverId = currentEmployeeId(principal);
        String comments = request != null ? request.comments() : null;
        return ResponseEntity.ok(ApiResponse.success("Leave request approved", leaveService.approve(id, approverId, comments)));
    }

    @PostMapping("/requests/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER')")
    public ResponseEntity<ApiResponse<LeaveRequestResponse>> reject(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestBody(required = false) LeaveDecisionRequest request) {
        Long approverId = currentEmployeeId(principal);
        String comments = request != null ? request.comments() : null;
        return ResponseEntity.ok(ApiResponse.success("Leave request rejected", leaveService.reject(id, approverId, comments)));
    }

    @PostMapping("/requests/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<ApiResponse<LeaveRequestResponse>> cancel(
            @PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal) {
        Long employeeId = currentEmployeeId(principal);
        return ResponseEntity.ok(ApiResponse.success("Leave request cancelled", leaveService.cancel(id, employeeId)));
    }

    @GetMapping("/team-calendar")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER')")
    public ResponseEntity<ApiResponse<List<LeaveRequestResponse>>> teamCalendar(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        Long managerId = currentEmployeeId(principal);
        return ResponseEntity.ok(ApiResponse.success(leaveService.getTeamCalendar(managerId, start, end)));
    }

    @GetMapping("/requests/{id}/document")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal) {
        LeaveRequest request = leaveService.getRequestForDocument(id);
        Long currentEmployeeId = currentEmployeeId(principal);
        boolean isOwner = request.getEmployee().getId().equals(currentEmployeeId);
        boolean isPrivileged = principal.getRole().name().equals("ADMIN") || principal.getRole().name().equals("HR")
                || (principal.getRole().name().equals("MANAGER") && request.getEmployee().getManager() != null
                        && request.getEmployee().getManager().getId().equals(currentEmployeeId));
        if (!isOwner && !isPrivileged) {
            throw new org.springframework.security.access.AccessDeniedException("Not authorized to view this document");
        }

        try {
            Resource resource = new UrlResource(leaveService.resolveDocumentPath(request.getDocumentPath()).toUri());
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
        } catch (MalformedURLException e) {
            throw new BadRequestException("Could not resolve document");
        }
    }

    @PostMapping("/accrual/run")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Integer>> runAccrual() {
        return ResponseEntity.ok(ApiResponse.success("Accrual run complete", leaveService.runAccrual()));
    }

    private Long currentEmployeeId(CustomUserDetails principal) {
        return employeeService.findByUserId(principal.getId()).id();
    }
}
