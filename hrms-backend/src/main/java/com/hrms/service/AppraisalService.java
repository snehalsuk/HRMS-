package com.hrms.service;

import com.hrms.dto.pms.AppraisalResponse;
import com.hrms.entity.Appraisal;
import com.hrms.entity.AppraisalStatus;
import com.hrms.entity.Employee;
import com.hrms.entity.NotificationType;
import com.hrms.exception.BadRequestException;
import com.hrms.exception.ResourceNotFoundException;
import com.hrms.mapper.PmsMapper;
import com.hrms.repository.AppraisalRepository;
import com.hrms.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
public class AppraisalService {

    private final AppraisalRepository appraisalRepository;
    private final EmployeeRepository employeeRepository;
    private final PmsMapper pmsMapper;
    private final NotificationService notificationService;

    public AppraisalService(
            AppraisalRepository appraisalRepository,
            EmployeeRepository employeeRepository,
            PmsMapper pmsMapper,
            NotificationService notificationService
    ) {
        this.appraisalRepository = appraisalRepository;
        this.employeeRepository = employeeRepository;
        this.pmsMapper = pmsMapper;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<AppraisalResponse> getMine(Long employeeId) {
        return appraisalRepository.findByEmployeeIdOrderByCreatedAtDesc(employeeId).stream().map(pmsMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<AppraisalResponse> getForTeam(Long managerId) {
        List<Long> teamIds = employeeRepository.findByManagerId(managerId).stream().map(Employee::getId).toList();
        if (teamIds.isEmpty()) {
            return List.of();
        }
        return teamIds.stream()
                .flatMap(id -> appraisalRepository.findByEmployeeIdOrderByCreatedAtDesc(id).stream())
                .map(pmsMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AppraisalResponse> getForCycle(Long cycleId) {
        return appraisalRepository.findByCycleId(cycleId).stream().map(pmsMapper::toResponse).toList();
    }

    @Transactional
    public AppraisalResponse submitSelfAssessment(Long appraisalId, Long employeeId, String selfAssessment) {
        Appraisal appraisal = getOrThrow(appraisalId);
        if (!appraisal.getEmployee().getId().equals(employeeId)) {
            throw new BadRequestException("You can only submit your own self-assessment");
        }
        if (appraisal.getStatus() != AppraisalStatus.SELF_ASSESSMENT) {
            throw new BadRequestException("This appraisal is not awaiting self-assessment");
        }
        appraisal.setSelfAssessment(selfAssessment);
        appraisal.setSelfAssessmentSubmittedAt(Instant.now());
        appraisal.setStatus(AppraisalStatus.MANAGER_REVIEW);
        Appraisal saved = appraisalRepository.save(appraisal);

        Employee manager = appraisal.getEmployee().getManager();
        if (manager != null) {
            notificationService.notify(
                    manager.getId(),
                    NotificationType.APPRAISAL_ACTION_NEEDED,
                    "Review needed",
                    appraisal.getEmployee().getFirstName() + " " + appraisal.getEmployee().getLastName()
                            + " submitted their self-assessment for " + appraisal.getCycle().getName(),
                    "/performance");
        }

        return pmsMapper.toResponse(saved);
    }

    @Transactional
    public AppraisalResponse submitManagerReview(Long appraisalId, Long managerEmployeeId, String review, BigDecimal score) {
        Appraisal appraisal = getOrThrow(appraisalId);
        Employee manager = appraisal.getEmployee().getManager();
        if (manager == null || !manager.getId().equals(managerEmployeeId)) {
            throw new BadRequestException("You are not the manager for this employee");
        }
        if (appraisal.getStatus() != AppraisalStatus.MANAGER_REVIEW) {
            throw new BadRequestException("This appraisal is not awaiting manager review");
        }
        appraisal.setManagerReview(review);
        appraisal.setManagerScore(score);
        appraisal.setManagerReviewedAt(Instant.now());
        appraisal.setStatus(AppraisalStatus.HR_CALIBRATION);
        Appraisal saved = appraisalRepository.save(appraisal);

        notificationService.notify(
                appraisal.getEmployee().getId(),
                NotificationType.GENERAL,
                "Manager review submitted",
                "Your manager reviewed your appraisal for " + appraisal.getCycle().getName() + " — awaiting HR calibration",
                "/performance");

        return pmsMapper.toResponse(saved);
    }

    @Transactional
    public AppraisalResponse submitHrCalibration(Long appraisalId, String comments, BigDecimal score) {
        Appraisal appraisal = getOrThrow(appraisalId);
        if (appraisal.getStatus() != AppraisalStatus.HR_CALIBRATION) {
            throw new BadRequestException("This appraisal is not awaiting HR calibration");
        }
        appraisal.setHrCalibrationComments(comments);
        appraisal.setHrScore(score);
        appraisal.setHrCalibratedAt(Instant.now());
        appraisal.setStatus(AppraisalStatus.COMPLETED);
        Appraisal saved = appraisalRepository.save(appraisal);

        notificationService.notify(
                appraisal.getEmployee().getId(),
                NotificationType.GENERAL,
                "Appraisal completed",
                "Your appraisal for " + appraisal.getCycle().getName() + " is complete — final score: " + score,
                "/performance");

        return pmsMapper.toResponse(saved);
    }

    private Appraisal getOrThrow(Long id) {
        return appraisalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appraisal not found with id: " + id));
    }
}
