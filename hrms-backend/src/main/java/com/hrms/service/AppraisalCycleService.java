package com.hrms.service;

import com.hrms.dto.pms.AppraisalCycleRequest;
import com.hrms.dto.pms.AppraisalCycleResponse;
import com.hrms.entity.Appraisal;
import com.hrms.entity.AppraisalCycle;
import com.hrms.entity.AppraisalStatus;
import com.hrms.entity.CycleStatus;
import com.hrms.entity.Employee;
import com.hrms.entity.NotificationType;
import com.hrms.exception.BadRequestException;
import com.hrms.exception.DuplicateResourceException;
import com.hrms.exception.ResourceNotFoundException;
import com.hrms.mapper.PmsMapper;
import com.hrms.repository.AppraisalCycleRepository;
import com.hrms.repository.AppraisalRepository;
import com.hrms.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AppraisalCycleService {

    private final AppraisalCycleRepository cycleRepository;
    private final AppraisalRepository appraisalRepository;
    private final EmployeeRepository employeeRepository;
    private final PmsMapper pmsMapper;
    private final NotificationService notificationService;

    public AppraisalCycleService(
            AppraisalCycleRepository cycleRepository,
            AppraisalRepository appraisalRepository,
            EmployeeRepository employeeRepository,
            PmsMapper pmsMapper,
            NotificationService notificationService
    ) {
        this.cycleRepository = cycleRepository;
        this.appraisalRepository = appraisalRepository;
        this.employeeRepository = employeeRepository;
        this.pmsMapper = pmsMapper;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<AppraisalCycleResponse> findAll() {
        return cycleRepository.findAll().stream().map(pmsMapper::toResponse).toList();
    }

    @Transactional
    public AppraisalCycleResponse create(AppraisalCycleRequest request) {
        if (cycleRepository.existsByName(request.name())) {
            throw new DuplicateResourceException("A cycle named '" + request.name() + "' already exists");
        }
        if (request.endDate().isBefore(request.startDate())) {
            throw new BadRequestException("End date cannot be before start date");
        }

        AppraisalCycle cycle = new AppraisalCycle();
        cycle.setName(request.name());
        cycle.setStartDate(request.startDate());
        cycle.setEndDate(request.endDate());
        cycle.setStatus(CycleStatus.DRAFT);

        return pmsMapper.toResponse(cycleRepository.save(cycle));
    }

    /** Activating a cycle creates a SELF_ASSESSMENT appraisal record for every current employee. */
    @Transactional
    public AppraisalCycleResponse activate(Long cycleId) {
        AppraisalCycle cycle = getOrThrow(cycleId);
        if (cycle.getStatus() != CycleStatus.DRAFT) {
            throw new BadRequestException("Only draft cycles can be activated");
        }
        cycle.setStatus(CycleStatus.ACTIVE);
        cycleRepository.save(cycle);

        List<Employee> employees = employeeRepository.findAll();
        for (Employee employee : employees) {
            if (!appraisalRepository.existsByCycleIdAndEmployeeId(cycleId, employee.getId())) {
                Appraisal appraisal = new Appraisal();
                appraisal.setCycle(cycle);
                appraisal.setEmployee(employee);
                appraisal.setStatus(AppraisalStatus.SELF_ASSESSMENT);
                appraisalRepository.save(appraisal);

                notificationService.notify(
                        employee.getId(),
                        NotificationType.APPRAISAL_CYCLE_STARTED,
                        "Appraisal cycle started",
                        "The \"" + cycle.getName() + "\" appraisal cycle is open — submit your self-assessment",
                        "/performance");
            }
        }

        return pmsMapper.toResponse(cycle);
    }

    @Transactional
    public AppraisalCycleResponse close(Long cycleId) {
        AppraisalCycle cycle = getOrThrow(cycleId);
        if (cycle.getStatus() != CycleStatus.ACTIVE) {
            throw new BadRequestException("Only active cycles can be closed");
        }
        cycle.setStatus(CycleStatus.CLOSED);
        return pmsMapper.toResponse(cycleRepository.save(cycle));
    }

    private AppraisalCycle getOrThrow(Long id) {
        return cycleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appraisal cycle not found with id: " + id));
    }
}
