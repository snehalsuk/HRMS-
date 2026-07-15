package com.hrms.service;

import com.hrms.dto.pms.GoalRequest;
import com.hrms.dto.pms.GoalResponse;
import com.hrms.entity.AppraisalCycle;
import com.hrms.entity.Employee;
import com.hrms.entity.Goal;
import com.hrms.entity.GoalStatus;
import com.hrms.entity.KeyResult;
import com.hrms.exception.BadRequestException;
import com.hrms.exception.ResourceNotFoundException;
import com.hrms.mapper.PmsMapper;
import com.hrms.repository.AppraisalCycleRepository;
import com.hrms.repository.EmployeeRepository;
import com.hrms.repository.GoalRepository;
import com.hrms.repository.KeyResultRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class GoalService {

    private final GoalRepository goalRepository;
    private final KeyResultRepository keyResultRepository;
    private final EmployeeRepository employeeRepository;
    private final AppraisalCycleRepository cycleRepository;
    private final PmsMapper pmsMapper;

    public GoalService(
            GoalRepository goalRepository,
            KeyResultRepository keyResultRepository,
            EmployeeRepository employeeRepository,
            AppraisalCycleRepository cycleRepository,
            PmsMapper pmsMapper
    ) {
        this.goalRepository = goalRepository;
        this.keyResultRepository = keyResultRepository;
        this.employeeRepository = employeeRepository;
        this.cycleRepository = cycleRepository;
        this.pmsMapper = pmsMapper;
    }

    @Transactional(readOnly = true)
    public List<GoalResponse> getForEmployee(Long employeeId) {
        return goalRepository.findByEmployeeIdOrderByCreatedAtDesc(employeeId).stream().map(pmsMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<GoalResponse> getForTeam(Long managerId) {
        List<Long> teamIds = employeeRepository.findByManagerId(managerId).stream().map(Employee::getId).toList();
        if (teamIds.isEmpty()) {
            return List.of();
        }
        return goalRepository.findByEmployeeIdInOrderByCreatedAtDesc(teamIds).stream().map(pmsMapper::toResponse).toList();
    }

    @Transactional
    public GoalResponse create(Long employeeId, GoalRequest request) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));

        Goal goal = new Goal();
        goal.setEmployee(employee);
        goal.setTitle(request.title());
        goal.setDescription(request.description());
        goal.setWeightage(request.weightage() != null ? request.weightage() : BigDecimal.ZERO);
        goal.setTargetDate(request.targetDate());
        goal.setStatus(GoalStatus.NOT_STARTED);

        if (request.cycleId() != null) {
            AppraisalCycle cycle = cycleRepository.findById(request.cycleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Appraisal cycle not found with id: " + request.cycleId()));
            goal.setCycle(cycle);
        }

        if (request.keyResults() != null) {
            request.keyResults().forEach(krRequest -> {
                KeyResult kr = new KeyResult();
                kr.setGoal(goal);
                kr.setDescription(krRequest.description());
                kr.setMetric(krRequest.metric());
                kr.setTargetValue(krRequest.targetValue());
                kr.setCurrentValue(krRequest.currentValue() != null ? krRequest.currentValue() : BigDecimal.ZERO);
                goal.getKeyResults().add(kr);
            });
        }

        return pmsMapper.toResponse(goalRepository.save(goal));
    }

    @Transactional
    public GoalResponse updateStatus(Long goalId, Long employeeId, String status) {
        Goal goal = getOwnedGoal(goalId, employeeId);
        goal.setStatus(parseStatus(status));
        return pmsMapper.toResponse(goalRepository.save(goal));
    }

    @Transactional
    public GoalResponse updateKeyResultProgress(Long goalId, Long keyResultId, Long employeeId, BigDecimal currentValue) {
        Goal goal = getOwnedGoal(goalId, employeeId);
        KeyResult keyResult = goal.getKeyResults().stream()
                .filter(kr -> kr.getId().equals(keyResultId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Key result not found with id: " + keyResultId));
        keyResult.setCurrentValue(currentValue);
        keyResultRepository.save(keyResult);
        return pmsMapper.toResponse(goal);
    }

    private Goal getOwnedGoal(Long goalId, Long employeeId) {
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new ResourceNotFoundException("Goal not found with id: " + goalId));
        if (!goal.getEmployee().getId().equals(employeeId)) {
            throw new BadRequestException("You can only update your own goals");
        }
        return goal;
    }

    private GoalStatus parseStatus(String status) {
        try {
            return GoalStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid goal status: " + status);
        }
    }
}
