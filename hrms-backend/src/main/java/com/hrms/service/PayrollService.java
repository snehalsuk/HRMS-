package com.hrms.service;

import com.hrms.dto.common.PageResponse;
import com.hrms.dto.payroll.PayrollResponse;
import com.hrms.entity.Attendance;
import com.hrms.entity.AttendanceStatus;
import com.hrms.entity.Employee;
import com.hrms.entity.NotificationType;
import com.hrms.entity.Payroll;
import com.hrms.entity.PayrollStatus;
import com.hrms.entity.SalaryStructure;
import com.hrms.exception.BadRequestException;
import com.hrms.exception.ResourceNotFoundException;
import com.hrms.mapper.PayrollMapper;
import com.hrms.repository.AttendanceRepository;
import com.hrms.repository.EmployeeRepository;
import com.hrms.repository.PayrollRepository;
import com.hrms.repository.SalaryStructureRepository;
import com.hrms.storage.FileStorageService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
public class PayrollService {

    private final PayrollRepository payrollRepository;
    private final SalaryStructureRepository salaryStructureRepository;
    private final EmployeeRepository employeeRepository;
    private final AttendanceRepository attendanceRepository;
    private final PayrollMapper payrollMapper;
    private final TdsCalculator tdsCalculator;
    private final PayslipPdfService payslipPdfService;
    private final FileStorageService fileStorageService;
    private final EmailService emailService;
    private final NotificationService notificationService;

    public PayrollService(
            PayrollRepository payrollRepository,
            SalaryStructureRepository salaryStructureRepository,
            EmployeeRepository employeeRepository,
            AttendanceRepository attendanceRepository,
            PayrollMapper payrollMapper,
            TdsCalculator tdsCalculator,
            PayslipPdfService payslipPdfService,
            FileStorageService fileStorageService,
            EmailService emailService,
            NotificationService notificationService
    ) {
        this.payrollRepository = payrollRepository;
        this.salaryStructureRepository = salaryStructureRepository;
        this.employeeRepository = employeeRepository;
        this.attendanceRepository = attendanceRepository;
        this.payrollMapper = payrollMapper;
        this.tdsCalculator = tdsCalculator;
        this.payslipPdfService = payslipPdfService;
        this.fileStorageService = fileStorageService;
        this.emailService = emailService;
        this.notificationService = notificationService;
    }

    @Transactional
    public List<PayrollResponse> runForPeriod(String payPeriod) {
        YearMonth yearMonth = parsePeriod(payPeriod);
        LocalDate start = yearMonth.atDay(1);
        LocalDate end = yearMonth.atEndOfMonth();

        List<Employee> employees = employeeRepository.findAll();

        return employees.stream()
                .map(employee -> salaryStructureRepository.findByEmployeeId(employee.getId())
                        .map(structure -> computeAndSave(employee, structure, payPeriod, start, end))
                        .orElse(null))
                .filter(java.util.Objects::nonNull)
                .map(payrollMapper::toResponse)
                .toList();
    }

    private Payroll computeAndSave(Employee employee, SalaryStructure structure, String payPeriod, LocalDate start, LocalDate end) {
        Payroll payroll = payrollRepository.findByEmployeeIdAndPayPeriod(employee.getId(), payPeriod).orElseGet(Payroll::new);

        if (payroll.getId() != null && payroll.getStatus() == PayrollStatus.PAID) {
            return payroll; // already finalized; do not recompute
        }

        List<Attendance> attendanceRecords = attendanceRepository
                .findByEmployeeIdAndWorkDateBetweenOrderByWorkDateDesc(employee.getId(), start, end);
        long unpaidLeaveDays = attendanceRecords.stream().filter(a -> a.getStatus() == AttendanceStatus.ABSENT).count();

        BigDecimal perDayRate = structure.getBasicSalary().divide(BigDecimal.valueOf(30), 4, RoundingMode.HALF_UP);
        BigDecimal unpaidDeduction = perDayRate.multiply(BigDecimal.valueOf(unpaidLeaveDays)).setScale(2, RoundingMode.HALF_UP);

        BigDecimal grossMonthly = structure.getBasicSalary().add(structure.getTotalAllowances());
        BigDecimal tds = tdsCalculator.estimateMonthlyTds(grossMonthly);
        BigDecimal netPay = grossMonthly.subtract(unpaidDeduction).subtract(structure.getTotalDeductions()).subtract(tds);

        payroll.setEmployee(employee);
        payroll.setPayPeriod(payPeriod);
        payroll.setBasicSalary(structure.getBasicSalary());
        payroll.setAllowances(structure.getTotalAllowances());
        payroll.setDeductions(structure.getTotalDeductions());
        payroll.setTdsAmount(tds);
        payroll.setUnpaidLeaveDays(BigDecimal.valueOf(unpaidLeaveDays));
        payroll.setUnpaidLeaveDeduction(unpaidDeduction);
        payroll.setNetPay(netPay);
        if (payroll.getStatus() == null) {
            payroll.setStatus(PayrollStatus.DRAFT);
        }

        return payrollRepository.save(payroll);
    }

    @Transactional
    public PayrollResponse markPaid(Long payrollId) {
        Payroll payroll = payrollRepository.findById(payrollId)
                .orElseThrow(() -> new ResourceNotFoundException("Payroll record not found with id: " + payrollId));

        if (payroll.getStatus() == PayrollStatus.PAID) {
            throw new BadRequestException("This payroll record has already been marked as paid");
        }

        byte[] pdf = payslipPdfService.generate(payroll);
        String relativePath = fileStorageService.storeBytes("payslips", "payslip_" + payroll.getEmployee().getEmployeeCode() + "_" + payroll.getPayPeriod() + ".pdf", pdf);

        payroll.setPayslipPath(relativePath);
        payroll.setStatus(PayrollStatus.PAID);
        payroll.setProcessedDate(LocalDate.now());
        Payroll saved = payrollRepository.save(payroll);

        emailService.send(
                payroll.getEmployee().getUser().getEmail(),
                "Your payslip for " + payroll.getPayPeriod() + " is ready",
                "Hi " + payroll.getEmployee().getFirstName() + ", your payslip for " + payroll.getPayPeriod()
                        + " has been generated. Net pay: " + payroll.getNetPay() + ". Log in to HRMS to download it.");

        notificationService.notify(
                payroll.getEmployee().getId(),
                NotificationType.PAYSLIP_READY,
                "Payslip ready",
                "Your payslip for " + payroll.getPayPeriod() + " is ready — net pay: " + payroll.getNetPay(),
                "/payroll");

        return payrollMapper.toResponse(saved);
    }

    @Transactional
    public PayrollResponse reject(Long payrollId) {
        Payroll payroll = payrollRepository.findById(payrollId)
                .orElseThrow(() -> new ResourceNotFoundException("Payroll record not found with id: " + payrollId));
        if (payroll.getStatus() == PayrollStatus.PAID) {
            throw new BadRequestException("A paid payroll record cannot be rejected");
        }
        payroll.setStatus(PayrollStatus.REJECTED);
        return payrollMapper.toResponse(payrollRepository.save(payroll));
    }

    @Transactional(readOnly = true)
    public PageResponse<PayrollResponse> getMine(Long employeeId, Pageable pageable) {
        Page<Payroll> page = payrollRepository.findByEmployeeIdOrderByPayPeriodDesc(employeeId, pageable);
        return PageResponse.from(page.map(payrollMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public PageResponse<PayrollResponse> getForEmployee(Long employeeId, Pageable pageable) {
        return getMine(employeeId, pageable);
    }

    @Transactional(readOnly = true)
    public List<PayrollResponse> getByPeriod(String payPeriod) {
        return payrollRepository.findByPayPeriod(payPeriod).stream().map(payrollMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public Payroll getPayslipRecord(Long payrollId) {
        Payroll payroll = payrollRepository.findById(payrollId)
                .orElseThrow(() -> new ResourceNotFoundException("Payroll record not found with id: " + payrollId));
        if (payroll.getPayslipPath() == null) {
            throw new ResourceNotFoundException("Payslip PDF has not been generated yet for this record");
        }
        return payroll;
    }

    public java.nio.file.Path resolvePayslipPath(String relativePath) {
        return fileStorageService.resolve(relativePath);
    }

    private YearMonth parsePeriod(String payPeriod) {
        try {
            return YearMonth.parse(payPeriod);
        } catch (DateTimeParseException e) {
            throw new BadRequestException("Pay period must be in YYYY-MM format");
        }
    }
}
