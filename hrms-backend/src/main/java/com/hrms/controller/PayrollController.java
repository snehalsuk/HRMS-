package com.hrms.controller;

import com.hrms.dto.common.ApiResponse;
import com.hrms.dto.common.PageResponse;
import com.hrms.dto.payroll.PayrollResponse;
import com.hrms.entity.Payroll;
import com.hrms.exception.BadRequestException;
import com.hrms.security.CustomUserDetails;
import com.hrms.service.EmployeeService;
import com.hrms.service.PayrollService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.MalformedURLException;
import java.util.List;

@RestController
@RequestMapping("/api/payroll")
public class PayrollController {

    private final PayrollService payrollService;
    private final EmployeeService employeeService;

    public PayrollController(PayrollService payrollService, EmployeeService employeeService) {
        this.payrollService = payrollService;
        this.employeeService = employeeService;
    }

    @PostMapping("/run")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<List<PayrollResponse>>> run(@RequestParam String payPeriod) {
        return ResponseEntity.ok(ApiResponse.success("Payroll run complete", payrollService.runForPeriod(payPeriod)));
    }

    @PostMapping("/{id}/mark-paid")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<PayrollResponse>> markPaid(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Payslip generated and marked as paid", payrollService.markPaid(id)));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<PayrollResponse>> reject(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Payroll record rejected", payrollService.reject(id)));
    }

    @GetMapping("/period/{payPeriod}")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<List<PayrollResponse>>> byPeriod(@PathVariable String payPeriod) {
        return ResponseEntity.ok(ApiResponse.success(payrollService.getByPeriod(payPeriod)));
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<ApiResponse<PageResponse<PayrollResponse>>> mine(
            @AuthenticationPrincipal CustomUserDetails principal, @PageableDefault(size = 12) Pageable pageable) {
        Long employeeId = employeeService.findByUserId(principal.getId()).id();
        return ResponseEntity.ok(ApiResponse.success(payrollService.getMine(employeeId, pageable)));
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER')")
    public ResponseEntity<ApiResponse<PageResponse<PayrollResponse>>> forEmployee(
            @PathVariable Long employeeId, @PageableDefault(size = 12) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(payrollService.getForEmployee(employeeId, pageable)));
    }

    @GetMapping("/{id}/payslip")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<Resource> downloadPayslip(
            @PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal) {
        Payroll payroll = payrollService.getPayslipRecord(id);
        Long currentEmployeeId = employeeService.findByUserId(principal.getId()).id();

        boolean isOwner = payroll.getEmployee().getId().equals(currentEmployeeId);
        boolean isPrivileged = principal.getRole().name().equals("ADMIN") || principal.getRole().name().equals("HR");
        if (!isOwner && !isPrivileged) {
            throw new AccessDeniedException("Not authorized to view this payslip");
        }

        try {
            Resource resource = new UrlResource(payrollService.resolvePayslipPath(payroll.getPayslipPath()).toUri());
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
        } catch (MalformedURLException e) {
            throw new BadRequestException("Could not resolve payslip file");
        }
    }
}
