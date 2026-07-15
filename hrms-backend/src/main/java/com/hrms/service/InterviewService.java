package com.hrms.service;

import com.hrms.dto.ats.InterviewRequest;
import com.hrms.dto.ats.InterviewResponse;
import com.hrms.entity.Candidate;
import com.hrms.entity.Employee;
import com.hrms.entity.Interview;
import com.hrms.entity.InterviewMode;
import com.hrms.entity.InterviewStatus;
import com.hrms.entity.NotificationType;
import com.hrms.exception.BadRequestException;
import com.hrms.exception.ResourceNotFoundException;
import com.hrms.mapper.AtsMapper;
import com.hrms.repository.CandidateRepository;
import com.hrms.repository.EmployeeRepository;
import com.hrms.repository.InterviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class InterviewService {

    private static final Duration SLOT_DURATION = Duration.ofMinutes(60);
    private static final DateTimeFormatter NOTIFICATION_TIME_FORMAT =
            DateTimeFormatter.ofPattern("EEE, MMM d 'at' h:mm a").withZone(ZoneId.systemDefault());

    private final InterviewRepository interviewRepository;
    private final CandidateRepository candidateRepository;
    private final EmployeeRepository employeeRepository;
    private final AtsMapper atsMapper;
    private final NotificationService notificationService;

    public InterviewService(
            InterviewRepository interviewRepository,
            CandidateRepository candidateRepository,
            EmployeeRepository employeeRepository,
            AtsMapper atsMapper,
            NotificationService notificationService
    ) {
        this.interviewRepository = interviewRepository;
        this.candidateRepository = candidateRepository;
        this.employeeRepository = employeeRepository;
        this.atsMapper = atsMapper;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<InterviewResponse> findByCandidate(Long candidateId) {
        return interviewRepository.findByCandidateIdOrderByScheduledAtAsc(candidateId).stream()
                .map(atsMapper::toResponse)
                .toList();
    }

    @Transactional
    public InterviewResponse schedule(InterviewRequest request) {
        Candidate candidate = candidateRepository.findById(request.candidateId())
                .orElseThrow(() -> new ResourceNotFoundException("Candidate not found with id: " + request.candidateId()));
        Employee interviewer = employeeRepository.findById(request.interviewerId())
                .orElseThrow(() -> new ResourceNotFoundException("Interviewer not found with id: " + request.interviewerId()));

        Instant windowStart = request.scheduledAt().minus(SLOT_DURATION);
        Instant windowEnd = request.scheduledAt().plus(SLOT_DURATION);
        boolean conflict = interviewRepository
                .findByInterviewerIdAndScheduledAtBetween(interviewer.getId(), windowStart, windowEnd)
                .stream()
                .anyMatch(existing -> existing.getStatus() != InterviewStatus.CANCELLED);
        if (conflict) {
            throw new BadRequestException("This interviewer already has an interview scheduled within an hour of that time");
        }

        Interview interview = new Interview();
        interview.setCandidate(candidate);
        interview.setInterviewer(interviewer);
        interview.setScheduledAt(request.scheduledAt());
        interview.setMode(parseMode(request.mode()));
        interview.setNotes(request.notes());
        interview.setStatus(InterviewStatus.SCHEDULED);

        Interview saved = interviewRepository.save(interview);

        notificationService.notify(
                interviewer.getId(),
                NotificationType.INTERVIEW_SCHEDULED,
                "Interview scheduled",
                "You're interviewing " + candidate.getFullName() + " on " + NOTIFICATION_TIME_FORMAT.format(request.scheduledAt()),
                "/recruitment");

        return atsMapper.toResponse(saved);
    }

    @Transactional
    public InterviewResponse updateStatus(Long interviewId, String status) {
        Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found with id: " + interviewId));
        interview.setStatus(parseStatus(status));
        return atsMapper.toResponse(interviewRepository.save(interview));
    }

    private InterviewMode parseMode(String mode) {
        try {
            return InterviewMode.valueOf(mode.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid interview mode: " + mode);
        }
    }

    private InterviewStatus parseStatus(String status) {
        try {
            return InterviewStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid interview status: " + status);
        }
    }
}
