package com.hrms.mapper;

import com.hrms.dto.attendance.AttendanceResponse;
import com.hrms.entity.Attendance;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AttendanceMapper {

    @Mapping(target = "employeeId", source = "employee.id")
    @Mapping(target = "employeeName", expression = "java(attendance.getEmployee().getFirstName() + \" \" + attendance.getEmployee().getLastName())")
    @Mapping(target = "status", expression = "java(attendance.getStatus().name())")
    AttendanceResponse toResponse(Attendance attendance);
}
