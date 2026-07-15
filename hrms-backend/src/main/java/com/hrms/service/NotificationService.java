package com.hrms.service;

import com.hrms.dto.common.PageResponse;
import com.hrms.dto.notification.NotificationResponse;
import com.hrms.entity.Employee;
import com.hrms.entity.Notification;
import com.hrms.entity.NotificationType;
import com.hrms.exception.ResourceNotFoundException;
import com.hrms.mapper.NotificationMapper;
import com.hrms.repository.EmployeeRepository;
import com.hrms.repository.NotificationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final EmployeeRepository employeeRepository;
    private final NotificationMapper notificationMapper;

    public NotificationService(
            NotificationRepository notificationRepository,
            EmployeeRepository employeeRepository,
            NotificationMapper notificationMapper
    ) {
        this.notificationRepository = notificationRepository;
        this.employeeRepository = employeeRepository;
        this.notificationMapper = notificationMapper;
    }

    /** Fire-and-forget notification creation used by other services; silently no-ops if the recipient doesn't exist. */
    @Transactional
    public void notify(Long recipientEmployeeId, NotificationType type, String title, String message, String link) {
        if (recipientEmployeeId == null) {
            return;
        }
        Employee recipient = employeeRepository.findById(recipientEmployeeId).orElse(null);
        if (recipient == null) {
            return;
        }

        Notification notification = new Notification();
        notification.setRecipient(recipient);
        notification.setType(type);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setLink(link);
        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> getForEmployee(Long employeeId, Pageable pageable) {
        Page<Notification> page = notificationRepository.findByRecipientIdOrderByCreatedAtDesc(employeeId, pageable);
        return PageResponse.from(page.map(notificationMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long employeeId) {
        return notificationRepository.countByRecipientIdAndReadAtIsNull(employeeId);
    }

    @Transactional
    public void markAsRead(Long notificationId, Long employeeId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + notificationId));
        if (!notification.getRecipient().getId().equals(employeeId)) {
            throw new ResourceNotFoundException("Notification not found with id: " + notificationId);
        }
        if (notification.getReadAt() == null) {
            notification.setReadAt(Instant.now());
            notificationRepository.save(notification);
        }
    }

    @Transactional
    public void markAllAsRead(Long employeeId) {
        notificationRepository.markAllAsRead(employeeId);
    }
}
