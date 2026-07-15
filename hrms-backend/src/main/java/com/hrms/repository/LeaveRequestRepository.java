package com.hrms.repository;

import com.hrms.entity.LeaveRequest;
import com.hrms.entity.LeaveRequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    Page<LeaveRequest> findByEmployeeIdOrderByCreatedAtDesc(Long employeeId, Pageable pageable);

    List<LeaveRequest> findByEmployeeIdAndStatus(Long employeeId, LeaveRequestStatus status);

    Page<LeaveRequest> findByStatusOrderByCreatedAtAsc(LeaveRequestStatus status, Pageable pageable);

    List<LeaveRequest> findByEmployeeIdInAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            List<Long> employeeIds, LeaveRequestStatus status, LocalDate rangeEnd, LocalDate rangeStart);

    @Query("select lr from LeaveRequest lr where lr.employee.id = :employeeId and lr.status in ('PENDING','APPROVED') "
            + "and lr.startDate <= :endDate and lr.endDate >= :startDate")
    List<LeaveRequest> findOverlapping(
            @Param("employeeId") Long employeeId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
