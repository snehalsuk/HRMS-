package com.hrms.repository;

import com.hrms.entity.Appraisal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppraisalRepository extends JpaRepository<Appraisal, Long> {

    List<Appraisal> findByEmployeeIdOrderByCreatedAtDesc(Long employeeId);

    List<Appraisal> findByCycleId(Long cycleId);

    boolean existsByCycleIdAndEmployeeId(Long cycleId, Long employeeId);
}
