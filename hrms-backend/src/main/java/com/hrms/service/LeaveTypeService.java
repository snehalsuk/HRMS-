package com.hrms.service;

import com.hrms.dto.leave.LeaveTypeRequest;
import com.hrms.dto.leave.LeaveTypeResponse;
import com.hrms.entity.AccrualType;
import com.hrms.entity.LeaveType;
import com.hrms.exception.BadRequestException;
import com.hrms.exception.DuplicateResourceException;
import com.hrms.exception.ResourceNotFoundException;
import com.hrms.mapper.LeaveMapper;
import com.hrms.repository.LeaveTypeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class LeaveTypeService {

    private final LeaveTypeRepository leaveTypeRepository;
    private final LeaveMapper leaveMapper;

    public LeaveTypeService(LeaveTypeRepository leaveTypeRepository, LeaveMapper leaveMapper) {
        this.leaveTypeRepository = leaveTypeRepository;
        this.leaveMapper = leaveMapper;
    }

    @Transactional(readOnly = true)
    public List<LeaveTypeResponse> findAllActive() {
        return leaveTypeRepository.findByActiveTrue().stream().map(leaveMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<LeaveTypeResponse> findAll() {
        return leaveTypeRepository.findAll().stream().map(leaveMapper::toResponse).toList();
    }

    @Transactional
    public LeaveTypeResponse create(LeaveTypeRequest request) {
        if (leaveTypeRepository.existsByName(request.name())) {
            throw new DuplicateResourceException("A leave type named '" + request.name() + "' already exists");
        }
        if (leaveTypeRepository.existsByCode(request.code())) {
            throw new DuplicateResourceException("A leave type with code '" + request.code() + "' already exists");
        }

        LeaveType leaveType = new LeaveType();
        applyFields(leaveType, request);

        return leaveMapper.toResponse(leaveTypeRepository.save(leaveType));
    }

    @Transactional
    public LeaveTypeResponse update(Long id, LeaveTypeRequest request) {
        LeaveType leaveType = leaveTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave type not found with id: " + id));

        leaveTypeRepository.findByCode(request.code()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new DuplicateResourceException("A leave type with code '" + request.code() + "' already exists");
            }
        });

        applyFields(leaveType, request);

        return leaveMapper.toResponse(leaveTypeRepository.save(leaveType));
    }

    private void applyFields(LeaveType leaveType, LeaveTypeRequest request) {
        leaveType.setName(request.name());
        leaveType.setCode(request.code().toUpperCase());
        leaveType.setAccrualType(parseAccrualType(request.accrualType()));
        leaveType.setAccrualRate(request.accrualRate());
        leaveType.setAnnualCap(request.annualCap());
        leaveType.setCarryForwardCap(request.carryForwardCap() != null ? request.carryForwardCap() : BigDecimal.ZERO);
        leaveType.setEncashmentAllowed(request.encashmentAllowed());
        leaveType.setRequiresDocument(request.requiresDocument());
        leaveType.setActive(request.active());
    }

    private AccrualType parseAccrualType(String value) {
        try {
            return AccrualType.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid accrual type: " + value);
        }
    }
}
