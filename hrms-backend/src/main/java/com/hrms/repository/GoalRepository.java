package com.hrms.repository;

import com.hrms.entity.Goal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GoalRepository extends JpaRepository<Goal, Long> {

    List<Goal> findByEmployeeIdOrderByCreatedAtDesc(Long employeeId);

    List<Goal> findByEmployeeIdInOrderByCreatedAtDesc(List<Long> employeeIds);
}
