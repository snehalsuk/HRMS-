package com.hrms.mapper;

import com.hrms.dto.employee.EmployeeResponse;
import com.hrms.dto.employee.EmployeeSummaryResponse;
import com.hrms.entity.Employee;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EmployeeMapper {

    @Mapping(target = "fullName", expression = "java(employee.getFirstName() + \" \" + employee.getLastName())")
    @Mapping(target = "departmentId", source = "department.id")
    @Mapping(target = "departmentName", source = "department.name")
    @Mapping(target = "managerId", source = "manager.id")
    @Mapping(target = "managerName", expression = "java(employee.getManager() != null ? employee.getManager().getFirstName() + \" \" + employee.getManager().getLastName() : null)")
    @Mapping(target = "employmentStatus", expression = "java(employee.getEmploymentStatus().name())")
    @Mapping(target = "username", source = "user.username")
    @Mapping(target = "email", source = "user.email")
    @Mapping(target = "role", expression = "java(employee.getUser().getRole().name())")
    EmployeeResponse toResponse(Employee employee);

    @Mapping(target = "fullName", expression = "java(employee.getFirstName() + \" \" + employee.getLastName())")
    @Mapping(target = "departmentName", source = "department.name")
    @Mapping(target = "managerId", source = "manager.id")
    EmployeeSummaryResponse toSummary(Employee employee);
}
