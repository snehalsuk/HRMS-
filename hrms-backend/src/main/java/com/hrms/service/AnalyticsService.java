package com.hrms.service;

import com.hrms.dto.analytics.AttendanceTrendPoint;
import com.hrms.dto.analytics.HeadcountByDepartmentResponse;
import com.hrms.dto.analytics.LeaveUsagePoint;
import com.hrms.dto.analytics.PayrollCostPoint;
import com.hrms.entity.Attendance;
import com.hrms.entity.AttendanceStatus;
import com.hrms.entity.LeaveBalance;
import com.hrms.entity.Payroll;
import com.hrms.repository.AttendanceRepository;
import com.hrms.repository.EmployeeRepository;
import com.hrms.repository.LeaveBalanceRepository;
import com.hrms.repository.PayrollRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private final EmployeeRepository employeeRepository;
    private final AttendanceRepository attendanceRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final PayrollRepository payrollRepository;

    public AnalyticsService(
            EmployeeRepository employeeRepository,
            AttendanceRepository attendanceRepository,
            LeaveBalanceRepository leaveBalanceRepository,
            PayrollRepository payrollRepository
    ) {
        this.employeeRepository = employeeRepository;
        this.attendanceRepository = attendanceRepository;
        this.leaveBalanceRepository = leaveBalanceRepository;
        this.payrollRepository = payrollRepository;
    }

    @Transactional(readOnly = true)
    public List<HeadcountByDepartmentResponse> headcountByDepartment() {
        Map<String, Long> counts = employeeRepository.findAll().stream()
                .filter(e -> e.getDepartment() != null)
                .collect(Collectors.groupingBy(e -> e.getDepartment().getName(), LinkedHashMap::new, Collectors.counting()));

        return counts.entrySet().stream()
                .map(e -> new HeadcountByDepartmentResponse(e.getKey(), e.getValue()))
                .sorted(Comparator.comparingLong(HeadcountByDepartmentResponse::count).reversed())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AttendanceTrendPoint> attendanceTrend(int days) {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(days - 1L);

        List<Attendance> records = attendanceRepository.findByWorkDateBetween(start, end);
        Map<LocalDate, List<Attendance>> byDate = records.stream().collect(Collectors.groupingBy(Attendance::getWorkDate));

        List<AttendanceTrendPoint> points = new ArrayList<>();
        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            List<Attendance> dayRecords = byDate.getOrDefault(date, List.of());
            points.add(new AttendanceTrendPoint(
                    date,
                    countByStatus(dayRecords, AttendanceStatus.PRESENT),
                    countByStatus(dayRecords, AttendanceStatus.LATE),
                    countByStatus(dayRecords, AttendanceStatus.HALF_DAY),
                    countByStatus(dayRecords, AttendanceStatus.ABSENT)));
        }
        return points;
    }

    @Transactional(readOnly = true)
    public List<LeaveUsagePoint> leaveUsage(int year) {
        List<LeaveBalance> balances = leaveBalanceRepository.findByYear(year);
        Map<String, List<LeaveBalance>> byType = balances.stream()
                .collect(Collectors.groupingBy(b -> b.getLeaveType().getName(), LinkedHashMap::new, Collectors.toList()));

        return byType.entrySet().stream()
                .map(e -> new LeaveUsagePoint(
                        e.getKey(),
                        e.getValue().stream().map(LeaveBalance::getUsed).reduce(BigDecimal.ZERO, BigDecimal::add),
                        e.getValue().stream().map(LeaveBalance::getAllocated).reduce(BigDecimal.ZERO, BigDecimal::add)))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PayrollCostPoint> payrollCostTrend(int months) {
        Map<String, List<Payroll>> byPeriod = payrollRepository.findAll().stream()
                .collect(Collectors.groupingBy(Payroll::getPayPeriod));

        return byPeriod.entrySet().stream()
                .map(e -> new PayrollCostPoint(
                        e.getKey(),
                        e.getValue().stream().map(Payroll::getNetPay).reduce(BigDecimal.ZERO, BigDecimal::add),
                        e.getValue().size()))
                .sorted(Comparator.comparing(p -> YearMonth.parse(p.payPeriod())))
                .toList()
                .stream()
                .skip(Math.max(0, (long) (byPeriod.size() - months)))
                .toList();
    }

    private long countByStatus(List<Attendance> records, AttendanceStatus status) {
        return records.stream().filter(a -> a.getStatus() == status).count();
    }
}
