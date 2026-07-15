package com.hrms.service;

import com.hrms.dto.common.PageResponse;
import com.hrms.dto.leave.LeaveBalanceResponse;
import com.hrms.dto.leave.LeaveRequestResponse;
import com.hrms.entity.AccrualType;
import com.hrms.entity.Employee;
import com.hrms.entity.LeaveBalance;
import com.hrms.entity.LeaveRequest;
import com.hrms.entity.LeaveRequestStatus;
import com.hrms.entity.LeaveType;
import com.hrms.entity.NotificationType;
import com.hrms.exception.BadRequestException;
import com.hrms.exception.ResourceNotFoundException;
import com.hrms.mapper.LeaveMapper;
import com.hrms.repository.EmployeeRepository;
import com.hrms.repository.LeaveBalanceRepository;
import com.hrms.repository.LeaveRequestRepository;
import com.hrms.repository.LeaveTypeRepository;
import com.hrms.storage.FileStorageService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class LeaveService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final LeaveTypeRepository leaveTypeRepository;
    private final EmployeeRepository employeeRepository;
    private final LeaveMapper leaveMapper;
    private final FileStorageService fileStorageService;
    private final NotificationService notificationService;

    public LeaveService(
            LeaveRequestRepository leaveRequestRepository,
            LeaveBalanceRepository leaveBalanceRepository,
            LeaveTypeRepository leaveTypeRepository,
            EmployeeRepository employeeRepository,
            LeaveMapper leaveMapper,
            FileStorageService fileStorageService,
            NotificationService notificationService
    ) {
        this.notificationService = notificationService;
        this.leaveRequestRepository = leaveRequestRepository;
        this.leaveBalanceRepository = leaveBalanceRepository;
        this.leaveTypeRepository = leaveTypeRepository;
        this.employeeRepository = employeeRepository;
        this.leaveMapper = leaveMapper;
        this.fileStorageService = fileStorageService;
    }

    @Transactional(readOnly = true)
    public List<LeaveBalanceResponse> getBalances(Long employeeId, int year) {
        return leaveBalanceRepository.findByEmployeeIdAndYear(employeeId, year).stream()
                .map(leaveMapper::toResponse)
                .toList();
    }

    @Transactional
    public LeaveRequestResponse apply(
            Long employeeId, Long leaveTypeId, LocalDate startDate, LocalDate endDate, String reason, MultipartFile document) {
        if (endDate.isBefore(startDate)) {
            throw new BadRequestException("End date cannot be before start date");
        }

        Employee employee = getEmployeeOrThrow(employeeId);
        LeaveType leaveType = leaveTypeRepository.findById(leaveTypeId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave type not found with id: " + leaveTypeId));

        if (leaveType.isRequiresDocument() && (document == null || document.isEmpty())) {
            throw new BadRequestException("This leave type requires a supporting document");
        }

        if (!leaveRequestRepository.findOverlapping(employeeId, startDate, endDate).isEmpty()) {
            throw new BadRequestException("You already have a pending or approved leave request overlapping these dates");
        }

        BigDecimal totalDays = BigDecimal.valueOf(java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1);

        LeaveBalance balance = getOrCreateBalance(employee, leaveType, startDate.getYear());
        if (balance.getAvailable().compareTo(totalDays) < 0) {
            throw new BadRequestException("Insufficient leave balance: available " + balance.getAvailable() + " day(s)");
        }

        LeaveRequest request = new LeaveRequest();
        request.setEmployee(employee);
        request.setLeaveType(leaveType);
        request.setStartDate(startDate);
        request.setEndDate(endDate);
        request.setTotalDays(totalDays);
        request.setReason(reason);
        request.setStatus(LeaveRequestStatus.PENDING);

        if (document != null && !document.isEmpty()) {
            request.setDocumentPath(fileStorageService.store("leave-documents", document));
        }

        LeaveRequest saved = leaveRequestRepository.save(request);

        if (employee.getManager() != null) {
            notificationService.notify(
                    employee.getManager().getId(),
                    NotificationType.LEAVE_SUBMITTED,
                    "New leave request",
                    employee.getFirstName() + " " + employee.getLastName() + " requested " + totalDays + " day(s) of " + leaveType.getName(),
                    "/leave");
        }

        return leaveMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<LeaveRequestResponse> getMyRequests(Long employeeId, Pageable pageable) {
        Page<LeaveRequest> page = leaveRequestRepository.findByEmployeeIdOrderByCreatedAtDesc(employeeId, pageable);
        return PageResponse.from(page.map(leaveMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public PageResponse<LeaveRequestResponse> getPending(Pageable pageable) {
        Page<LeaveRequest> page = leaveRequestRepository.findByStatusOrderByCreatedAtAsc(LeaveRequestStatus.PENDING, pageable);
        return PageResponse.from(page.map(leaveMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getPendingForManager(Long managerId) {
        return employeeRepository.findByManagerId(managerId).stream()
                .flatMap(e -> leaveRequestRepository.findByEmployeeIdAndStatus(e.getId(), LeaveRequestStatus.PENDING).stream())
                .map(leaveMapper::toResponse)
                .toList();
    }

    @Transactional
    public LeaveRequestResponse approve(Long requestId, Long approverEmployeeId, String comments) {
        LeaveRequest request = getRequestOrThrow(requestId);
        requirePending(request);

        Employee approver = getEmployeeOrThrow(approverEmployeeId);
        request.setStatus(LeaveRequestStatus.APPROVED);
        request.setApprovedBy(approver);
        request.setComments(comments);

        LeaveBalance balance = getOrCreateBalance(request.getEmployee(), request.getLeaveType(), request.getStartDate().getYear());
        balance.setUsed(balance.getUsed().add(request.getTotalDays()));
        leaveBalanceRepository.save(balance);

        LeaveRequest saved = leaveRequestRepository.save(request);
        notificationService.notify(
                request.getEmployee().getId(),
                NotificationType.LEAVE_APPROVED,
                "Leave request approved",
                "Your " + request.getLeaveType().getName() + " request has been approved",
                "/leave");

        return leaveMapper.toResponse(saved);
    }

    @Transactional
    public LeaveRequestResponse reject(Long requestId, Long approverEmployeeId, String comments) {
        LeaveRequest request = getRequestOrThrow(requestId);
        requirePending(request);

        Employee approver = getEmployeeOrThrow(approverEmployeeId);
        request.setStatus(LeaveRequestStatus.REJECTED);
        request.setApprovedBy(approver);
        request.setComments(comments);

        LeaveRequest saved = leaveRequestRepository.save(request);
        notificationService.notify(
                request.getEmployee().getId(),
                NotificationType.LEAVE_REJECTED,
                "Leave request rejected",
                "Your " + request.getLeaveType().getName() + " request was rejected" + (comments != null ? ": " + comments : ""),
                "/leave");

        return leaveMapper.toResponse(saved);
    }

    @Transactional
    public LeaveRequestResponse cancel(Long requestId, Long employeeId) {
        LeaveRequest request = getRequestOrThrow(requestId);
        if (!request.getEmployee().getId().equals(employeeId)) {
            throw new BadRequestException("You can only cancel your own leave requests");
        }
        requirePending(request);
        request.setStatus(LeaveRequestStatus.CANCELLED);
        return leaveMapper.toResponse(leaveRequestRepository.save(request));
    }

    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getTeamCalendar(Long managerId, LocalDate start, LocalDate end) {
        List<Long> teamIds = employeeRepository.findByManagerId(managerId).stream().map(Employee::getId).toList();
        if (teamIds.isEmpty()) {
            return List.of();
        }
        return leaveRequestRepository
                .findByEmployeeIdInAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        teamIds, LeaveRequestStatus.APPROVED, end, start)
                .stream()
                .map(leaveMapper::toResponse)
                .toList();
    }

    /** Monthly accrual run: credits MONTHLY-accrual leave types for every active employee. Runs 02:00 on the 1st of each month. */
    @Scheduled(cron = "0 0 2 1 * *")
    @Transactional
    public void runMonthlyAccrual() {
        runAccrual();
    }

    @Transactional
    public int runAccrual() {
        LocalDate today = LocalDate.now();
        List<LeaveType> accruingTypes = leaveTypeRepository.findByActiveTrue().stream()
                .filter(lt -> lt.getAccrualType() != AccrualType.NONE)
                .toList();
        List<Employee> employees = employeeRepository.findAll();

        int credited = 0;
        for (LeaveType leaveType : accruingTypes) {
            for (Employee employee : employees) {
                LeaveBalance balance = getOrCreateBalance(employee, leaveType, today.getYear());
                if (isAccrualDue(leaveType, balance, today)) {
                    BigDecimal newAllocated = balance.getAllocated().add(leaveType.getAccrualRate());
                    if (newAllocated.compareTo(leaveType.getAnnualCap()) > 0) {
                        newAllocated = leaveType.getAnnualCap();
                    }
                    balance.setAllocated(newAllocated);
                    balance.setLastAccruedAt(today);
                    leaveBalanceRepository.save(balance);
                    credited++;
                }
            }
        }
        return credited;
    }

    private boolean isAccrualDue(LeaveType leaveType, LeaveBalance balance, LocalDate today) {
        if (balance.getLastAccruedAt() == null) {
            return true;
        }
        LocalDate last = balance.getLastAccruedAt();
        return switch (leaveType.getAccrualType()) {
            case MONTHLY -> last.getYear() != today.getYear() || last.getMonthValue() != today.getMonthValue();
            case ANNUAL -> last.getYear() != today.getYear();
            case NONE -> false;
        };
    }

    private LeaveBalance getOrCreateBalance(Employee employee, LeaveType leaveType, int year) {
        return leaveBalanceRepository.findByEmployeeIdAndLeaveTypeIdAndYear(employee.getId(), leaveType.getId(), year)
                .orElseGet(() -> {
                    LeaveBalance balance = new LeaveBalance();
                    balance.setEmployee(employee);
                    balance.setLeaveType(leaveType);
                    balance.setYear(year);
                    balance.setAllocated(leaveType.getAccrualType() == AccrualType.NONE ? leaveType.getAnnualCap() : BigDecimal.ZERO);
                    return leaveBalanceRepository.save(balance);
                });
    }

    private void requirePending(LeaveRequest request) {
        if (request.getStatus() != LeaveRequestStatus.PENDING) {
            throw new BadRequestException("Only pending leave requests can be updated");
        }
    }

    private Employee getEmployeeOrThrow(Long employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));
    }

    private LeaveRequest getRequestOrThrow(Long requestId) {
        return leaveRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with id: " + requestId));
    }

    @Transactional(readOnly = true)
    public LeaveRequest getRequestForDocument(Long requestId) {
        LeaveRequest request = getRequestOrThrow(requestId);
        if (request.getDocumentPath() == null) {
            throw new ResourceNotFoundException("No document attached to this leave request");
        }
        return request;
    }

    public java.nio.file.Path resolveDocumentPath(String relativePath) {
        return fileStorageService.resolve(relativePath);
    }
}
