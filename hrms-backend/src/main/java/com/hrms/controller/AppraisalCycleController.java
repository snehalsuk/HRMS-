package com.hrms.controller;

import com.hrms.dto.common.ApiResponse;
import com.hrms.dto.pms.AppraisalCycleRequest;
import com.hrms.dto.pms.AppraisalCycleResponse;
import com.hrms.service.AppraisalCycleService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pms/cycles")
public class AppraisalCycleController {

    private final AppraisalCycleService appraisalCycleService;

    public AppraisalCycleController(AppraisalCycleService appraisalCycleService) {
        this.appraisalCycleService = appraisalCycleService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<ApiResponse<List<AppraisalCycleResponse>>> findAll() {
        return ResponseEntity.ok(ApiResponse.success(appraisalCycleService.findAll()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<AppraisalCycleResponse>> create(@Valid @RequestBody AppraisalCycleRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Appraisal cycle created", appraisalCycleService.create(request)));
    }

    @PostMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<AppraisalCycleResponse>> activate(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Cycle activated", appraisalCycleService.activate(id)));
    }

    @PostMapping("/{id}/close")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<AppraisalCycleResponse>> close(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Cycle closed", appraisalCycleService.close(id)));
    }
}
