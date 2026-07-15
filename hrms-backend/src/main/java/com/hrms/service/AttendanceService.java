package com.hrms.service;

import com.hrms.dto.attendance.AttendanceResponse;
import com.hrms.dto.attendance.ClockInRequest;
import com.hrms.dto.attendance.ClockOutRequest;
import com.hrms.dto.common.PageResponse;
import com.hrms.entity.Attendance;
import com.hrms.entity.AttendanceStatus;
import com.hrms.entity.Employee;
import com.hrms.exception.BadRequestException;
import com.hrms.exception.ResourceNotFoundException;
import com.hrms.mapper.AttendanceMapper;
import com.hrms.repository.AttendanceRepository;
import com.hrms.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

@Service
public class AttendanceService {

    private static final LocalTime LATE_THRESHOLD = LocalTime.of(9, 15);

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;
    private final AttendanceMapper attendanceMapper;
    private final int standardWorkHours;

    public AttendanceService(
            AttendanceRepository attendanceRepository,
            EmployeeRepository employeeRepository,
            AttendanceMapper attendanceMapper,
            @Value("${app.attendance.standard-work-hours:8}") int standardWorkHours
    ) {
        this.attendanceRepository = attendanceRepository;
        this.employeeRepository = employeeRepository;
        this.attendanceMapper = attendanceMapper;
        this.standardWorkHours = standardWorkHours;
    }

    @Transactional
    public AttendanceResponse clockIn(Long employeeId, ClockInRequest request, String ipAddress) {
        Employee employee = getEmployeeOrThrow(employeeId);
        LocalDate today = LocalDate.now(ZoneId.systemDefault());

        Attendance attendance = attendanceRepository.findByEmployeeIdAndWorkDate(employeeId, today)
                .orElseGet(Attendance::new);

        if (attendance.getClockIn() != null) {
            throw new BadRequestException("You have already clocked in today");
        }

        Instant now = Instant.now();
        LocalTime clockInTime = now.atZone(ZoneId.systemDefault()).toLocalTime();

        attendance.setEmployee(employee);
        attendance.setWorkDate(today);
        attendance.setClockIn(now);
        attendance.setIpAddress(ipAddress);
        if (request != null) {
            attendance.setLatitude(request.latitude());
            attendance.setLongitude(request.longitude());
        }
        attendance.setStatus(clockInTime.isAfter(LATE_THRESHOLD) ? AttendanceStatus.LATE : AttendanceStatus.PRESENT);

        return attendanceMapper.toResponse(attendanceRepository.save(attendance));
    }

    @Transactional
    public AttendanceResponse clockOut(Long employeeId, ClockOutRequest request, String ipAddress) {
        LocalDate today = LocalDate.now(ZoneId.systemDefault());
        Attendance attendance = attendanceRepository.findByEmployeeIdAndWorkDate(employeeId, today)
                .orElseThrow(() -> new BadRequestException("You have not clocked in today"));

        if (attendance.getClockOut() != null) {
            throw new BadRequestException("You have already clocked out today");
        }

        Instant now = Instant.now();
        attendance.setClockOut(now);
        if (request != null) {
            if (request.latitude() != null) {
                attendance.setLatitude(request.latitude());
            }
            if (request.longitude() != null) {
                attendance.setLongitude(request.longitude());
            }
        }

        long netMinutes = Duration.between(attendance.getClockIn(), now).toMinutes();
        attendance.setNetMinutes((int) netMinutes);

        long standardMinutes = standardWorkHours * 60L;
        attendance.setOvertimeMinutes((int) Math.max(0, netMinutes - standardMinutes));

        if (netMinutes < standardMinutes / 2) {
            attendance.setStatus(AttendanceStatus.HALF_DAY);
        }

        if (ipAddress != null) {
            attendance.setIpAddress(ipAddress);
        }

        return attendanceMapper.toResponse(attendanceRepository.save(attendance));
    }

    @Transactional(readOnly = true)
    public AttendanceResponse getToday(Long employeeId) {
        LocalDate today = LocalDate.now(ZoneId.systemDefault());
        return attendanceRepository.findByEmployeeIdAndWorkDate(employeeId, today)
                .map(attendanceMapper::toResponse)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public PageResponse<AttendanceResponse> getHistory(Long employeeId, Pageable pageable) {
        Page<Attendance> page = attendanceRepository.findByEmployeeIdOrderByWorkDateDesc(employeeId, pageable);
        return PageResponse.from(page.map(attendanceMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> getTeamAttendance(Long managerId, LocalDate start, LocalDate end) {
        List<Long> teamEmployeeIds = employeeRepository.findByManagerId(managerId).stream()
                .map(Employee::getId)
                .toList();
        if (teamEmployeeIds.isEmpty()) {
            return List.of();
        }
        return attendanceRepository.findByEmployeeIdInAndWorkDateBetween(teamEmployeeIds, start, end).stream()
                .map(attendanceMapper::toResponse)
                .toList();
    }

    private Employee getEmployeeOrThrow(Long employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));
    }
}
