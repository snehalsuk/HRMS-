package com.hrms.repository;

import com.hrms.entity.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LeaveTypeRepository extends JpaRepository<LeaveType, Long> {

    List<LeaveType> findByActiveTrue();

    Optional<LeaveType> findByCode(String code);

    boolean existsByName(String name);

    boolean existsByCode(String code);
}
