package com.hrms.service;

import com.hrms.dto.common.PageResponse;
import com.hrms.dto.employee.EmployeeCreateRequest;
import com.hrms.dto.employee.EmployeeResponse;
import com.hrms.dto.employee.EmployeeSummaryResponse;
import com.hrms.dto.employee.EmployeeUpdateRequest;
import com.hrms.entity.Department;
import com.hrms.entity.Employee;
import com.hrms.entity.EmploymentStatus;
import com.hrms.entity.Role;
import com.hrms.entity.User;
import com.hrms.entity.UserStatus;
import com.hrms.exception.BadRequestException;
import com.hrms.exception.DuplicateResourceException;
import com.hrms.exception.ResourceNotFoundException;
import com.hrms.mapper.EmployeeMapper;
import com.hrms.repository.DepartmentRepository;
import com.hrms.repository.EmployeeRepository;
import com.hrms.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeMapper employeeMapper;
    private final PasswordEncoder passwordEncoder;

    public EmployeeService(
            EmployeeRepository employeeRepository,
            UserRepository userRepository,
            DepartmentRepository departmentRepository,
            EmployeeMapper employeeMapper,
            PasswordEncoder passwordEncoder
    ) {
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.employeeMapper = employeeMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public PageResponse<EmployeeResponse> search(
            String search, Long departmentId, String status, String designation,
            LocalDate joinedAfter, LocalDate joinedBefore, Pageable pageable) {
        EmploymentStatus employmentStatus = parseStatus(status);
        Page<Employee> page = employeeRepository.findAll(
                EmployeeSpecifications.withFilters(search, departmentId, employmentStatus, designation, joinedAfter, joinedBefore),
                pageable);
        return PageResponse.from(page.map(employeeMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public EmployeeResponse findById(Long id) {
        return employeeMapper.toResponse(getOrThrow(id));
    }

    @Transactional(readOnly = true)
    public EmployeeResponse findByUserId(Long userId) {
        Employee employee = employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee profile not found for current user"));
        return employeeMapper.toResponse(employee);
    }

    /** Flat list of all employees for org-chart rendering (frontend assembles the tree via managerId). */
    @Transactional(readOnly = true)
    public List<EmployeeSummaryResponse> orgChart() {
        return employeeRepository.findAll().stream().map(employeeMapper::toSummary).toList();
    }

    @Transactional
    public EmployeeResponse create(EmployeeCreateRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new DuplicateResourceException("Username '" + request.username() + "' is already taken");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email '" + request.email() + "' is already registered");
        }

        Role role = parseRole(request.role());

        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(role);
        user.setStatus(UserStatus.ACTIVE);
        user = userRepository.save(user);

        Employee employee = new Employee();
        employee.setUser(user);
        employee.setEmployeeCode(generateEmployeeCode());
        employee.setFirstName(request.firstName());
        employee.setLastName(request.lastName());
        employee.setGender(request.gender());
        employee.setDateOfBirth(request.dateOfBirth());
        employee.setPhone(request.phone());
        employee.setJoiningDate(request.joiningDate());
        employee.setDesignation(request.designation());
        employee.setBankAccountNo(request.bankAccountNo());
        employee.setBankIfsc(request.bankIfsc());
        employee.setPanOrSsn(request.panOrSsn());
        employee.setEmploymentStatus(EmploymentStatus.ACTIVE);

        if (request.departmentId() != null) {
            employee.setDepartment(getDepartmentOrThrow(request.departmentId()));
        }
        if (request.managerId() != null) {
            employee.setManager(getOrThrow(request.managerId()));
        }

        return employeeMapper.toResponse(employeeRepository.save(employee));
    }

    @Transactional
    public EmployeeResponse update(Long id, EmployeeUpdateRequest request) {
        Employee employee = getOrThrow(id);

        employee.setFirstName(request.firstName());
        employee.setLastName(request.lastName());
        employee.setGender(request.gender());
        employee.setDateOfBirth(request.dateOfBirth());
        employee.setPhone(request.phone());
        employee.setDesignation(request.designation());
        employee.setBankAccountNo(request.bankAccountNo());
        employee.setBankIfsc(request.bankIfsc());
        employee.setPanOrSsn(request.panOrSsn());

        if (request.departmentId() != null) {
            employee.setDepartment(getDepartmentOrThrow(request.departmentId()));
        } else {
            employee.setDepartment(null);
        }

        if (request.managerId() != null) {
            if (request.managerId().equals(id)) {
                throw new BadRequestException("An employee cannot be their own manager");
            }
            employee.setManager(getOrThrow(request.managerId()));
        } else {
            employee.setManager(null);
        }

        if (request.employmentStatus() != null) {
            employee.setEmploymentStatus(parseEmploymentStatus(request.employmentStatus()));
        }

        return employeeMapper.toResponse(employeeRepository.save(employee));
    }

    @Transactional
    public void delete(Long id) {
        Employee employee = getOrThrow(id);
        Long userId = employee.getUser().getId();
        employeeRepository.delete(employee);
        userRepository.deleteById(userId);
    }

    private String generateEmployeeCode() {
        long seq = employeeRepository.count() + 1;
        String candidate;
        do {
            candidate = String.format("EMP-%04d", seq++);
        } while (employeeRepository.existsByEmployeeCode(candidate));
        return candidate;
    }

    private Department getDepartmentOrThrow(Long departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + departmentId));
    }

    private Employee getOrThrow(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }

    private Role parseRole(String role) {
        try {
            return Role.valueOf(role.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid role: " + role);
        }
    }

    private EmploymentStatus parseEmploymentStatus(String status) {
        try {
            return EmploymentStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid employment status: " + status);
        }
    }

    private EmploymentStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        return parseEmploymentStatus(status);
    }
}
