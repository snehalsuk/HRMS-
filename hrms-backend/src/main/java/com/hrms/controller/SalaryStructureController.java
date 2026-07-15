package com.hrms.controller;

import com.hrms.dto.common.ApiResponse;
import com.hrms.dto.payroll.SalaryStructureRequest;
import com.hrms.dto.payroll.SalaryStructureResponse;
import com.hrms.service.SalaryStructureService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payroll/salary-structures")
public class SalaryStructureController {

    private final SalaryStructureService salaryStructureService;

    public SalaryStructureController(SalaryStructureService salaryStructureService) {
        this.salaryStructureService = salaryStructureService;
    }

    @GetMapping("/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<SalaryStructureResponse>> getByEmployee(@PathVariable Long employeeId) {
        return ResponseEntity.ok(ApiResponse.success(salaryStructureService.getByEmployee(employeeId)));
    }

    @PutMapping("/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<SalaryStructureResponse>> upsert(
            @PathVariable Long employeeId, @Valid @RequestBody SalaryStructureRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Salary structure saved", salaryStructureService.upsert(employeeId, request)));
    }
}
