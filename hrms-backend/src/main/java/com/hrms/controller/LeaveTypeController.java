package com.hrms.controller;

import com.hrms.dto.common.ApiResponse;
import com.hrms.dto.leave.LeaveTypeRequest;
import com.hrms.dto.leave.LeaveTypeResponse;
import com.hrms.service.LeaveTypeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leave-types")
public class LeaveTypeController {

    private final LeaveTypeService leaveTypeService;

    public LeaveTypeController(LeaveTypeService leaveTypeService) {
        this.leaveTypeService = leaveTypeService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<ApiResponse<List<LeaveTypeResponse>>> findAllActive() {
        return ResponseEntity.ok(ApiResponse.success(leaveTypeService.findAllActive()));
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<List<LeaveTypeResponse>>> findAll() {
        return ResponseEntity.ok(ApiResponse.success(leaveTypeService.findAll()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<LeaveTypeResponse>> create(@Valid @RequestBody LeaveTypeRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Leave type created", leaveTypeService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<LeaveTypeResponse>> update(
            @PathVariable Long id, @Valid @RequestBody LeaveTypeRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Leave type updated", leaveTypeService.update(id, request)));
    }
}
