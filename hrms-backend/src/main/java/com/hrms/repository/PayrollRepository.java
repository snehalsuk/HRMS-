package com.hrms.repository;

import com.hrms.entity.Payroll;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PayrollRepository extends JpaRepository<Payroll, Long> {

    Optional<Payroll> findByEmployeeIdAndPayPeriod(Long employeeId, String payPeriod);

    Page<Payroll> findByEmployeeIdOrderByPayPeriodDesc(Long employeeId, Pageable pageable);

    List<Payroll> findByPayPeriod(String payPeriod);
}
