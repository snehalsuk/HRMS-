package com.hrms.controller;

import com.hrms.dto.common.ApiResponse;
import com.hrms.dto.common.PageResponse;
import com.hrms.dto.notification.NotificationResponse;
import com.hrms.security.CustomUserDetails;
import com.hrms.service.EmployeeService;
import com.hrms.service.NotificationService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final EmployeeService employeeService;

    public NotificationController(NotificationService notificationService, EmployeeService employeeService) {
        this.notificationService = notificationService;
        this.employeeService = employeeService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<ApiResponse<PageResponse<NotificationResponse>>> list(
            @AuthenticationPrincipal CustomUserDetails principal, @PageableDefault(size = 15) Pageable pageable) {
        Long employeeId = currentEmployeeId(principal);
        return ResponseEntity.ok(ApiResponse.success(notificationService.getForEmployee(employeeId, pageable)));
    }

    @GetMapping("/unread-count")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<ApiResponse<Long>> unreadCount(@AuthenticationPrincipal CustomUserDetails principal) {
        Long employeeId = currentEmployeeId(principal);
        return ResponseEntity.ok(ApiResponse.success(notificationService.getUnreadCount(employeeId)));
    }

    @PostMapping("/{id}/read")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<ApiResponse<Void>> markAsRead(
            @PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal) {
        notificationService.markAsRead(id, currentEmployeeId(principal));
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PostMapping("/read-all")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead(@AuthenticationPrincipal CustomUserDetails principal) {
        notificationService.markAllAsRead(currentEmployeeId(principal));
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    private Long currentEmployeeId(CustomUserDetails principal) {
        return employeeService.findByUserId(principal.getId()).id();
    }
}
