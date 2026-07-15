package com.hrms.repository;

import com.hrms.entity.AppraisalCycle;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppraisalCycleRepository extends JpaRepository<AppraisalCycle, Long> {

    boolean existsByName(String name);
}
