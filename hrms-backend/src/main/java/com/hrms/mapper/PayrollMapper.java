package com.hrms.mapper;

import com.hrms.dto.payroll.PayrollResponse;
import com.hrms.dto.payroll.SalaryStructureResponse;
import com.hrms.entity.Payroll;
import com.hrms.entity.SalaryStructure;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PayrollMapper {

    @Mapping(target = "employeeId", source = "employee.id")
    @Mapping(target = "employeeName", expression = "java(structure.getEmployee().getFirstName() + \" \" + structure.getEmployee().getLastName())")
    @Mapping(target = "totalAllowances", expression = "java(structure.getTotalAllowances())")
    @Mapping(target = "totalDeductions", expression = "java(structure.getTotalDeductions())")
    SalaryStructureResponse toResponse(SalaryStructure structure);

    @Mapping(target = "employeeId", source = "employee.id")
    @Mapping(target = "employeeName", expression = "java(payroll.getEmployee().getFirstName() + \" \" + payroll.getEmployee().getLastName())")
    @Mapping(target = "status", expression = "java(payroll.getStatus().name())")
    @Mapping(target = "payslipAvailable", expression = "java(payroll.getPayslipPath() != null)")
    PayrollResponse toResponse(Payroll payroll);
}
