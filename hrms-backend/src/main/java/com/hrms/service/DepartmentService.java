package com.hrms.service;

import com.hrms.dto.department.DepartmentRequest;
import com.hrms.dto.department.DepartmentResponse;
import com.hrms.entity.Department;
import com.hrms.entity.Employee;
import com.hrms.exception.DuplicateResourceException;
import com.hrms.exception.ResourceNotFoundException;
import com.hrms.mapper.DepartmentMapper;
import com.hrms.repository.DepartmentRepository;
import com.hrms.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final DepartmentMapper departmentMapper;

    public DepartmentService(
            DepartmentRepository departmentRepository,
            EmployeeRepository employeeRepository,
            DepartmentMapper departmentMapper
    ) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
        this.departmentMapper = departmentMapper;
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> findAll() {
        return departmentRepository.findAll().stream().map(departmentMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DepartmentResponse findById(Long id) {
        return departmentMapper.toResponse(getOrThrow(id));
    }

    @Transactional
    public DepartmentResponse create(DepartmentRequest request) {
        if (departmentRepository.existsByName(request.name())) {
            throw new DuplicateResourceException("A department named '" + request.name() + "' already exists");
        }
        if (departmentRepository.existsByCode(request.code())) {
            throw new DuplicateResourceException("A department with code '" + request.code() + "' already exists");
        }

        Department department = new Department();
        department.setName(request.name());
        department.setCode(request.code());
        applyManager(department, request.managerId());

        return departmentMapper.toResponse(departmentRepository.save(department));
    }

    @Transactional
    public DepartmentResponse update(Long id, DepartmentRequest request) {
        Department department = getOrThrow(id);

        departmentRepository.findByName(request.name()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new DuplicateResourceException("A department named '" + request.name() + "' already exists");
            }
        });
        departmentRepository.findByCode(request.code()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new DuplicateResourceException("A department with code '" + request.code() + "' already exists");
            }
        });

        department.setName(request.name());
        department.setCode(request.code());
        applyManager(department, request.managerId());

        return departmentMapper.toResponse(departmentRepository.save(department));
    }

    @Transactional
    public void delete(Long id) {
        Department department = getOrThrow(id);
        departmentRepository.delete(department);
    }

    private void applyManager(Department department, Long managerId) {
        if (managerId == null) {
            department.setManager(null);
            return;
        }
        Employee manager = employeeRepository.findById(managerId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + managerId));
        department.setManager(manager);
    }

    private Department getOrThrow(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));
    }
}
