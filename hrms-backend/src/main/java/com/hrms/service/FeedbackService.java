package com.hrms.service;

import com.hrms.dto.pms.FeedbackRequest;
import com.hrms.dto.pms.FeedbackResponse;
import com.hrms.entity.Employee;
import com.hrms.entity.FeedbackNote;
import com.hrms.entity.FeedbackType;
import com.hrms.entity.NotificationType;
import com.hrms.exception.BadRequestException;
import com.hrms.exception.ResourceNotFoundException;
import com.hrms.mapper.PmsMapper;
import com.hrms.repository.EmployeeRepository;
import com.hrms.repository.FeedbackNoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FeedbackService {

    private final FeedbackNoteRepository feedbackNoteRepository;
    private final EmployeeRepository employeeRepository;
    private final PmsMapper pmsMapper;
    private final NotificationService notificationService;

    public FeedbackService(
            FeedbackNoteRepository feedbackNoteRepository,
            EmployeeRepository employeeRepository,
            PmsMapper pmsMapper,
            NotificationService notificationService
    ) {
        this.feedbackNoteRepository = feedbackNoteRepository;
        this.employeeRepository = employeeRepository;
        this.pmsMapper = pmsMapper;
        this.notificationService = notificationService;
    }

    @Transactional
    public FeedbackResponse give(Long fromEmployeeId, FeedbackRequest request) {
        if (request.toEmployeeId().equals(fromEmployeeId)) {
            throw new BadRequestException("You cannot give feedback to yourself");
        }

        Employee from = employeeRepository.findById(fromEmployeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + fromEmployeeId));
        Employee to = employeeRepository.findById(request.toEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + request.toEmployeeId()));

        FeedbackNote note = new FeedbackNote();
        note.setFromEmployee(from);
        note.setToEmployee(to);
        note.setType(parseType(request.type()));
        note.setMessage(request.message());

        FeedbackNote saved = feedbackNoteRepository.save(note);

        notificationService.notify(
                to.getId(),
                NotificationType.FEEDBACK_RECEIVED,
                "New feedback",
                from.getFirstName() + " " + from.getLastName() + " shared feedback with you",
                "/performance");

        return pmsMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FeedbackResponse> getReceived(Long employeeId) {
        return feedbackNoteRepository.findByToEmployeeIdOrderByCreatedAtDesc(employeeId).stream().map(pmsMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<FeedbackResponse> getGiven(Long employeeId) {
        return feedbackNoteRepository.findByFromEmployeeIdOrderByCreatedAtDesc(employeeId).stream().map(pmsMapper::toResponse).toList();
    }

    private FeedbackType parseType(String type) {
        try {
            return FeedbackType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid feedback type: " + type);
        }
    }
}
