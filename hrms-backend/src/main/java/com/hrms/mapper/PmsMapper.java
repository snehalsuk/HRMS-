package com.hrms.mapper;

import com.hrms.dto.pms.AppraisalCycleResponse;
import com.hrms.dto.pms.AppraisalResponse;
import com.hrms.dto.pms.FeedbackResponse;
import com.hrms.dto.pms.GoalResponse;
import com.hrms.dto.pms.KeyResultResponse;
import com.hrms.entity.Appraisal;
import com.hrms.entity.AppraisalCycle;
import com.hrms.entity.FeedbackNote;
import com.hrms.entity.Goal;
import com.hrms.entity.KeyResult;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PmsMapper {

    @Mapping(target = "status", expression = "java(cycle.getStatus().name())")
    AppraisalCycleResponse toResponse(AppraisalCycle cycle);

    KeyResultResponse toResponse(KeyResult keyResult);

    @Mapping(target = "employeeId", source = "employee.id")
    @Mapping(target = "employeeName", expression = "java(goal.getEmployee().getFirstName() + \" \" + goal.getEmployee().getLastName())")
    @Mapping(target = "cycleId", source = "cycle.id")
    @Mapping(target = "status", expression = "java(goal.getStatus().name())")
    GoalResponse toResponse(Goal goal);

    @Mapping(target = "cycleId", source = "cycle.id")
    @Mapping(target = "cycleName", source = "cycle.name")
    @Mapping(target = "employeeId", source = "employee.id")
    @Mapping(target = "employeeName", expression = "java(appraisal.getEmployee().getFirstName() + \" \" + appraisal.getEmployee().getLastName())")
    @Mapping(target = "status", expression = "java(appraisal.getStatus().name())")
    AppraisalResponse toResponse(Appraisal appraisal);

    @Mapping(target = "fromEmployeeId", source = "fromEmployee.id")
    @Mapping(target = "fromEmployeeName", expression = "java(note.getFromEmployee().getFirstName() + \" \" + note.getFromEmployee().getLastName())")
    @Mapping(target = "toEmployeeId", source = "toEmployee.id")
    @Mapping(target = "toEmployeeName", expression = "java(note.getToEmployee().getFirstName() + \" \" + note.getToEmployee().getLastName())")
    @Mapping(target = "type", expression = "java(note.getType().name())")
    FeedbackResponse toResponse(FeedbackNote note);
}
