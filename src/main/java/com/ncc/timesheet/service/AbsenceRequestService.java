package com.ncc.timesheet.service;

import com.ncc.timesheet.dto.request.AbsenceRequestCreationRequest;
import com.ncc.timesheet.dto.request.AbsenceRequestUpdateRequest;
import com.ncc.timesheet.dto.response.LeaveRequestResponse;
import com.ncc.timesheet.entity.AbsenceRequest;
import com.ncc.timesheet.entity.LeaveType;
import com.ncc.timesheet.entity.User;
import com.ncc.timesheet.entity.enums.CommonStatus;
import com.ncc.timesheet.entity.enums.ErrorCode;
import com.ncc.timesheet.entity.enums.RequestStatus;
import com.ncc.timesheet.event.TemplateEmailRequestedEvent;
import com.ncc.timesheet.exception.ApplicationException;
import com.ncc.timesheet.mapper.AbsenceRequestMapper;

import com.ncc.timesheet.repository.AbsenceRequestRepository;
import com.ncc.timesheet.repository.LeaveTypeRepository;
import com.ncc.timesheet.repository.UserRepository;
import com.ncc.timesheet.service.util.CurrentUserService;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

@Service
//@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AbsenceRequestService {
    final AbsenceRequestRepository absenceRequestRepository;
    final AbsenceRequestMapper absenceRequestMapper;
    final LeaveTypeRepository leaveTypeRepository;
    final UserRepository userRepository;
    final CurrentUserService currentUserService;

    final ApplicationEventPublisher eventPublisher;

    public AbsenceRequestService(AbsenceRequestRepository repo, AbsenceRequestMapper mapper,
                                 LeaveTypeRepository leaveTypeRepository, CurrentUserService service,
                                 ApplicationEventPublisher eventPublisher,
                                 UserRepository userRepository){
        this.absenceRequestRepository= repo;
        this.absenceRequestMapper=mapper;
        this.leaveTypeRepository=leaveTypeRepository;
        this.eventPublisher=eventPublisher;
        this.currentUserService=service;
        this.userRepository=userRepository;
    }

    // For ADMIN role
    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getAllLeaveRequests() {
        return absenceRequestRepository.findAll().stream()
                .map(absenceRequestMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> viewByMonth(Integer year, Integer month) {
        List<AbsenceRequest> absenceRequests;

        if(year == null){
            throw new IllegalArgumentException("Year is required when filtering by month");
        }

        if(month != null && (month < 1 || month > 12)){
            throw new IllegalArgumentException("Invalid month");
        }

        LocalDate periodStart;
        LocalDate periodEnd;

        if(month != null){
            YearMonth yearMonth = YearMonth.of(year, month);
            periodStart = yearMonth.atDay(1);
            periodEnd = yearMonth.atEndOfMonth();
        } else {
            periodStart = LocalDate.of(year, LocalDate.now().getMonth(), 1);
            periodEnd = LocalDate.of(year, LocalDate.now().getMonth(), 31);
        }

        absenceRequests = absenceRequestRepository.findByPeriod(periodStart, periodEnd);
        return absenceRequests.stream()
                .map(absenceRequest -> absenceRequestMapper.toResponse(absenceRequest))
                .toList();
    }

    // For PM role
    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getLeaveRequests(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(
                ()-> new ApplicationException(ErrorCode.USER_NOT_EXISTED)
        );

        return absenceRequestRepository.findAllByUser_IdOrderByAbsenceDateDesc(user.getId()).stream()
                .map(absenceRequestMapper::toResponse)
                .toList();
    }

    // For myself
    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getAllMyLeaveRequests() {
        User user = currentUserService.getCurrentUser();
        return absenceRequestRepository.findAllByUser_IdOrderByAbsenceDateDesc(user.getId()).stream()
                .map(absenceRequestMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LeaveRequestResponse getMyLeaveRequest(Long id) {
        return absenceRequestMapper.toResponse(findOwnedRequest(id));
    }

    @Transactional
    public LeaveRequestResponse createLeaveRequest(AbsenceRequestCreationRequest request) {
        User user = currentUserService.getCurrentUser();
        validateDates(request.getAbsenceDate());

        if(absenceRequestRepository.existsByAbsenceDateAndAbsenceType(request.getAbsenceDate(), request.getAbsenceType())){
            throw new IllegalArgumentException("Invalid absence date");
        }

        AbsenceRequest entity = absenceRequestMapper.toEntity(request);
        entity.setUser(user);
        entity.setLeaveType(findActiveLeaveType(request.getLeaveTypeId()));
        entity.setStatus(RequestStatus.PENDING);
        absenceRequestRepository.save(entity);

        User projectManager = user.getTrainer();
        eventPublisher.publishEvent(new TemplateEmailRequestedEvent(
                projectManager.getEmail(),
                "email/absence-request",
                "email.absence.subject",
                Map.of("employeeName", user.getFullName(),
                        "absenceDate", request.getAbsenceDate(),
                        "absenceType", request.getAbsenceType()),
                LocaleContextHolder.getLocale()));

        return absenceRequestMapper.toResponse(entity);
    }

    // ADMIN: APPROVE/ REJECT
    @Transactional
    public LeaveRequestResponse updateLeaveRequest(Long id, AbsenceRequestUpdateRequest request) {
        User user = currentUserService.getCurrentUser();
        AbsenceRequest entity = absenceRequestRepository.findById(id).orElseThrow(
                ()-> new ApplicationException(ErrorCode.ABSENCE_REQUEST_NOT_FOUND)
        );
        ensurePending(entity);
        validateDates(entity.getAbsenceDate());

        entity.setStatus(request.getStatus());
        entity.setApprovedBy(user);
        entity.setApprovedAt(LocalDateTime.now());
        absenceRequestRepository.save(entity);

        eventPublisher.publishEvent(new TemplateEmailRequestedEvent(
                entity.getUser().getEmail(),
                "email/absence-response",
                "email.absence.response.subject",
                Map.of("projectManager", user.getFullName(),
                        "requestStatus", entity.getStatus(),
                        "absenceDate", entity.getAbsenceDate(),
                        "absenceType", entity.getAbsenceType()),
                LocaleContextHolder.getLocale()));

        return absenceRequestMapper.toResponse(entity);
    }

    @Transactional
    public void deleteLeaveRequest(Long id) {
        AbsenceRequest entity = findOwnedRequest(id);
        ensurePending(entity);
        absenceRequestRepository.delete(entity);
    }

    private AbsenceRequest findOwnedRequest(Long id) {
        AbsenceRequest request = absenceRequestRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorCode.ABSENCE_REQUEST_NOT_FOUND));
        User user = currentUserService.getCurrentUser();

        if (!request.getUser().getId().equals(user.getId())) {
            throw new ApplicationException(ErrorCode.ABSENCE_REQUEST_NOT_FOUND);
        }
        return request;
    }

    private LeaveType findActiveLeaveType(Long id) {
        if (id == null) {
            return null;
        }
        return leaveTypeRepository.findByIdAndStatus(id, CommonStatus.ACTIVE)
                .orElseThrow(() -> new ApplicationException(ErrorCode.LEAVE_TYPE_NOT_FOUND));
    }

    private void ensurePending(AbsenceRequest request) {
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new ApplicationException(ErrorCode.ABSENCE_REQUEST_NOT_EDITABLE);
        }
    }

    private void validateDates(LocalDate absenceDate) {
        if (LocalDate.now().isAfter(absenceDate)) {
            throw new ApplicationException(ErrorCode.ABSENCE_REQUEST_INVALID_DATES);
        }
    }
}
