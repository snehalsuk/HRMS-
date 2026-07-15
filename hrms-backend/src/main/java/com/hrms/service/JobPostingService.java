package com.hrms.service;

import com.hrms.dto.ats.JobPostingRequest;
import com.hrms.dto.ats.JobPostingResponse;
import com.hrms.entity.Department;
import com.hrms.entity.JobPosting;
import com.hrms.entity.JobPostingStatus;
import com.hrms.exception.BadRequestException;
import com.hrms.exception.ResourceNotFoundException;
import com.hrms.mapper.AtsMapper;
import com.hrms.repository.DepartmentRepository;
import com.hrms.repository.JobPostingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class JobPostingService {

    private final JobPostingRepository jobPostingRepository;
    private final DepartmentRepository departmentRepository;
    private final AtsMapper atsMapper;

    public JobPostingService(JobPostingRepository jobPostingRepository, DepartmentRepository departmentRepository, AtsMapper atsMapper) {
        this.jobPostingRepository = jobPostingRepository;
        this.departmentRepository = departmentRepository;
        this.atsMapper = atsMapper;
    }

    @Transactional(readOnly = true)
    public List<JobPostingResponse> findAll() {
        return jobPostingRepository.findAll().stream().map(atsMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<JobPostingResponse> findOpen() {
        return jobPostingRepository.findByStatus(JobPostingStatus.OPEN).stream().map(atsMapper::toResponse).toList();
    }

    @Transactional
    public JobPostingResponse create(JobPostingRequest request) {
        JobPosting posting = new JobPosting();
        applyFields(posting, request);
        return atsMapper.toResponse(jobPostingRepository.save(posting));
    }

    @Transactional
    public JobPostingResponse update(Long id, JobPostingRequest request) {
        JobPosting posting = getOrThrow(id);
        applyFields(posting, request);
        return atsMapper.toResponse(jobPostingRepository.save(posting));
    }

    private void applyFields(JobPosting posting, JobPostingRequest request) {
        posting.setTitle(request.title());
        posting.setDescription(request.description());
        posting.setRequirements(request.requirements());
        posting.setScreeningQuestions(request.screeningQuestions());

        if (request.departmentId() != null) {
            Department department = departmentRepository.findById(request.departmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + request.departmentId()));
            posting.setDepartment(department);
        } else {
            posting.setDepartment(null);
        }

        if (request.status() != null) {
            posting.setStatus(parseStatus(request.status()));
        } else if (posting.getStatus() == null) {
            posting.setStatus(JobPostingStatus.DRAFT);
        }
    }

    private JobPostingStatus parseStatus(String status) {
        try {
            return JobPostingStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid job posting status: " + status);
        }
    }

    private JobPosting getOrThrow(Long id) {
        return jobPostingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job posting not found with id: " + id));
    }
}
