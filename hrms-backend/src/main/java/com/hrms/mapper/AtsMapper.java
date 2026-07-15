package com.hrms.mapper;

import com.hrms.dto.ats.CandidateResponse;
import com.hrms.dto.ats.InterviewResponse;
import com.hrms.dto.ats.JobPostingResponse;
import com.hrms.entity.Candidate;
import com.hrms.entity.Interview;
import com.hrms.entity.JobPosting;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AtsMapper {

    @Mapping(target = "departmentId", source = "department.id")
    @Mapping(target = "departmentName", source = "department.name")
    @Mapping(target = "status", expression = "java(posting.getStatus().name())")
    JobPostingResponse toResponse(JobPosting posting);

    @Mapping(target = "jobPostingId", source = "jobPosting.id")
    @Mapping(target = "jobPostingTitle", source = "jobPosting.title")
    @Mapping(target = "stage", expression = "java(candidate.getStage().name())")
    CandidateResponse toResponse(Candidate candidate);

    @Mapping(target = "candidateId", source = "candidate.id")
    @Mapping(target = "candidateName", source = "candidate.fullName")
    @Mapping(target = "interviewerId", source = "interviewer.id")
    @Mapping(target = "interviewerName", expression = "java(interview.getInterviewer().getFirstName() + \" \" + interview.getInterviewer().getLastName())")
    @Mapping(target = "mode", expression = "java(interview.getMode().name())")
    @Mapping(target = "status", expression = "java(interview.getStatus().name())")
    InterviewResponse toResponse(Interview interview);
}
