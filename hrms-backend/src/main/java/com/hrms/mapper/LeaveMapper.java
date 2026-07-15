package com.hrms.mapper;

import com.hrms.dto.leave.LeaveBalanceResponse;
import com.hrms.dto.leave.LeaveRequestResponse;
import com.hrms.dto.leave.LeaveTypeResponse;
import com.hrms.entity.LeaveBalance;
import com.hrms.entity.LeaveRequest;
import com.hrms.entity.LeaveType;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LeaveMapper {

    @Mapping(target = "accrualType", expression = "java(leaveType.getAccrualType().name())")
    LeaveTypeResponse toResponse(LeaveType leaveType);

    @Mapping(target = "leaveTypeId", source = "leaveType.id")
    @Mapping(target = "leaveTypeName", source = "leaveType.name")
    @Mapping(target = "leaveTypeCode", source = "leaveType.code")
    @Mapping(target = "available", expression = "java(balance.getAvailable())")
    LeaveBalanceResponse toResponse(LeaveBalance balance);

    @Mapping(target = "employeeId", source = "employee.id")
    @Mapping(target = "employeeName", expression = "java(request.getEmployee().getFirstName() + \" \" + request.getEmployee().getLastName())")
    @Mapping(target = "leaveTypeId", source = "leaveType.id")
    @Mapping(target = "leaveTypeName", source = "leaveType.name")
    @Mapping(target = "status", expression = "java(request.getStatus().name())")
    @Mapping(target = "approvedById", source = "approvedBy.id")
    @Mapping(target = "approvedByName", expression = "java(request.getApprovedBy() != null ? request.getApprovedBy().getFirstName() + \" \" + request.getApprovedBy().getLastName() : null)")
    LeaveRequestResponse toResponse(LeaveRequest request);
}
