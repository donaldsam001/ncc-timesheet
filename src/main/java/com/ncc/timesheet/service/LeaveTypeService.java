package com.ncc.timesheet.service;

import com.ncc.timesheet.dto.request.LeaveTypeCreationRequest;
import com.ncc.timesheet.dto.request.LeaveTypeUpdateRequest;
import com.ncc.timesheet.dto.response.LeaveTypeResponse;
import com.ncc.timesheet.entity.LeaveType;
import com.ncc.timesheet.entity.enums.CommonStatus;
import com.ncc.timesheet.entity.enums.ErrorCode;
import com.ncc.timesheet.exception.ApplicationException;
import com.ncc.timesheet.mapper.LeaveTypeMapper;
import com.ncc.timesheet.repository.LeaveTypeRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LeaveTypeService {
    LeaveTypeRepository leaveTypeRepository;
    LeaveTypeMapper leaveTypeMapper;


    @Transactional(readOnly = true)
    public List<LeaveTypeResponse> getLeaveTypes(){
        return leaveTypeRepository.findAll().stream()
                .map(leaveType -> leaveTypeMapper.toResponse(leaveType)).toList();
    }

    @Transactional(readOnly = true)
    public LeaveTypeResponse getLeaveType(Long id) {
        return leaveTypeMapper.toResponse(findLeaveType(id));
    }

    @Transactional
    public LeaveTypeResponse createLeaveType(LeaveTypeCreationRequest request) {
        String normalizedName = request.getName().trim();
        if (leaveTypeRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new ApplicationException(ErrorCode.LEAVE_TYPE_EXISTED);
        }

        LeaveType leaveType = leaveTypeMapper.toEntity(request);
        leaveType.setName(normalizedName);
        leaveType.setStatus(CommonStatus.ACTIVE);
        leaveType.setCreatedAt(LocalDateTime.now());
        return leaveTypeMapper.toResponse(leaveTypeRepository.save(leaveType));
    }

    @Transactional
    public LeaveTypeResponse updateLeaveType(Long id, LeaveTypeUpdateRequest request) {
        LeaveType leaveType = findLeaveType(id);
        String normalizedName = request.getName().trim();
        if (leaveTypeRepository.existsByNameIgnoreCaseAndIdNot(normalizedName, id)) {
            throw new ApplicationException(ErrorCode.LEAVE_TYPE_EXISTED);
        }

        leaveTypeMapper.updateEntity(request, leaveType);
        leaveType.setName(normalizedName);
        leaveType.setUpdatedAt(LocalDateTime.now());
        return leaveTypeMapper.toResponse(leaveTypeRepository.save(leaveType));
    }

    @Transactional
    public void deactivateLeaveType(Long id) {
        LeaveType leaveType = findLeaveType(id);
        leaveType.setStatus(CommonStatus.INACTIVE);
        leaveType.setUpdatedAt(LocalDateTime.now());

        leaveTypeRepository.save(leaveType);
    }


    private LeaveType findLeaveType(Long id) {
        return leaveTypeRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorCode.LEAVE_TYPE_NOT_FOUND));
    }
}
