package com.ncc.timesheet.service;

import com.ncc.timesheet.dto.request.LeaveRequestCreationRequest;
import com.ncc.timesheet.dto.request.LeaveRequestUpdateRequest;
import com.ncc.timesheet.dto.response.LeaveRequestResponse;
import com.ncc.timesheet.entity.AbsenceRequest;
import com.ncc.timesheet.entity.LeaveType;
import com.ncc.timesheet.entity.User;
import com.ncc.timesheet.entity.enums.CommonStatus;
import com.ncc.timesheet.entity.enums.ErrorCode;
import com.ncc.timesheet.entity.enums.RequestStatus;
import com.ncc.timesheet.exception.ApplicationException;
import com.ncc.timesheet.mapper.LeaveRequestMapper;
import com.ncc.timesheet.repository.AbsenceRequestRepository;
import com.ncc.timesheet.repository.LeaveTypeRepository;
import com.ncc.timesheet.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LeaveRequestService {
    AbsenceRequestRepository absenceRequestRepository;
    LeaveRequestMapper leaveRequestMapper;
    LeaveTypeRepository leaveTypeRepository;
    UserRepository userRepository;

    // For ADMIN role
    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getAllLeaveRequests() {
        return absenceRequestRepository.findAll().stream()
                .map(leaveRequestMapper::toResponse)
                .toList();
    }

    // For PM role
    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getLeaveRequests(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(
                ()-> new ApplicationException(ErrorCode.USER_NOT_EXISTED)
        );

        return absenceRequestRepository.findAllByUser_IdOrderByAbsenceDateDesc(user.getId()).stream()
                .map(leaveRequestMapper::toResponse)
                .toList();
    }

    // For myself
    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getAllMyLeaveRequests() {
        User user = verifyUser();
        return absenceRequestRepository.findAllByUser_IdOrderByAbsenceDateDesc(user.getId()).stream()
                .map(leaveRequestMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LeaveRequestResponse getMyLeaveRequest(Long id) {
        return leaveRequestMapper.toResponse(findOwnedRequest(id));
    }

    @Transactional
    public LeaveRequestResponse createLeaveRequest(LeaveRequestCreationRequest request) {
        User user = verifyUser();
        validateDates(request.getAbsenceDate());

        AbsenceRequest entity = leaveRequestMapper.toEntity(request);
        entity.setUser(user);
        entity.setLeaveType(findActiveLeaveType(request.getLeaveTypeId()));
        entity.setStatus(RequestStatus.PENDING);
        return leaveRequestMapper.toResponse(absenceRequestRepository.save(entity));
    }

    @Transactional
    public LeaveRequestResponse updateLeaveRequest(Long id, LeaveRequestUpdateRequest request) {
        User user = verifyUser();
        AbsenceRequest entity = absenceRequestRepository.findById(id).orElseThrow(
                ()-> new ApplicationException(ErrorCode.ABSENCE_REQUEST_NOT_FOUND)
        );
        ensurePending(entity);
        validateDates(entity.getAbsenceDate());

        entity.setStatus(request.getStatus());
        entity.setApprovedBy(user);
        entity.setApprovedAt(LocalDateTime.now());
        absenceRequestRepository.save(entity);

        return leaveRequestMapper.toResponse(entity);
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
        if (!request.getUser().getId().equals(verifyUser().getId())) {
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

    private User verifyUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ApplicationException(ErrorCode.USER_NOT_EXISTED));
    }
}
