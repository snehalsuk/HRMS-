package com.hrms.repository;

import com.hrms.entity.Attendance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    Optional<Attendance> findByEmployeeIdAndWorkDate(Long employeeId, LocalDate workDate);

    Page<Attendance> findByEmployeeIdOrderByWorkDateDesc(Long employeeId, Pageable pageable);

    List<Attendance> findByEmployeeIdAndWorkDateBetweenOrderByWorkDateDesc(
            Long employeeId, LocalDate start, LocalDate end);

    List<Attendance> findByEmployeeIdInAndWorkDateBetween(
            List<Long> employeeIds, LocalDate start, LocalDate end);

    List<Attendance> findByWorkDateBetween(LocalDate start, LocalDate end);
}
