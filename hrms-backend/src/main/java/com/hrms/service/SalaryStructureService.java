package com.hrms.service;

import com.hrms.dto.payroll.SalaryStructureRequest;
import com.hrms.dto.payroll.SalaryStructureResponse;
import com.hrms.entity.Employee;
import com.hrms.entity.SalaryStructure;
import com.hrms.exception.ResourceNotFoundException;
import com.hrms.mapper.PayrollMapper;
import com.hrms.repository.EmployeeRepository;
import com.hrms.repository.SalaryStructureRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class SalaryStructureService {

    private final SalaryStructureRepository salaryStructureRepository;
    private final EmployeeRepository employeeRepository;
    private final PayrollMapper payrollMapper;

    public SalaryStructureService(
            SalaryStructureRepository salaryStructureRepository,
            EmployeeRepository employeeRepository,
            PayrollMapper payrollMapper
    ) {
        this.salaryStructureRepository = salaryStructureRepository;
        this.employeeRepository = employeeRepository;
        this.payrollMapper = payrollMapper;
    }

    @Transactional(readOnly = true)
    public SalaryStructureResponse getByEmployee(Long employeeId) {
        SalaryStructure structure = salaryStructureRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("No salary structure defined for employee id: " + employeeId));
        return payrollMapper.toResponse(structure);
    }

    @Transactional
    public SalaryStructureResponse upsert(Long employeeId, SalaryStructureRequest request) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));

        SalaryStructure structure = salaryStructureRepository.findByEmployeeId(employeeId).orElseGet(() -> {
            SalaryStructure created = new SalaryStructure();
            created.setEmployee(employee);
            return created;
        });

        structure.setBasicSalary(request.basicSalary());
        structure.setHra(orZero(request.hra()));
        structure.setSpecialAllowance(orZero(request.specialAllowance()));
        structure.setConveyance(orZero(request.conveyance()));
        structure.setProvidentFund(orZero(request.providentFund()));
        structure.setProfessionalTax(orZero(request.professionalTax()));
        structure.setHealthInsurance(orZero(request.healthInsurance()));
        structure.setEffectiveFrom(request.effectiveFrom());

        return payrollMapper.toResponse(salaryStructureRepository.save(structure));
    }

    private BigDecimal orZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
