package com.ncc.timesheet.service;

import com.ncc.timesheet.dto.request.UpdateWorkTimeRegistrationRequest;
import com.ncc.timesheet.dto.request.WorkTimeRegistrationRequest;
import com.ncc.timesheet.dto.response.WorkTimeResponse;
import com.ncc.timesheet.entity.User;
import com.ncc.timesheet.entity.WorkingTimeRegistration;
import com.ncc.timesheet.entity.enums.ErrorCode;
import com.ncc.timesheet.entity.enums.RequestStatus;
import com.ncc.timesheet.exception.ApplicationException;
import com.ncc.timesheet.mapper.WorkTimeMapper;
import com.ncc.timesheet.repository.WorkTimeRepository;
import com.ncc.timesheet.service.util.CurrentUserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;


@Slf4j
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class WorkTimeService {
    WorkTimeRepository workTimeRepository;
    WorkTimeMapper workTimeMapper;
    CurrentUserService currentUserService;
    private static final BigDecimal REQUIRED_WORKING_HOURS = BigDecimal.valueOf(8);
    private static final BigDecimal MINUTES_PER_HOUR = BigDecimal.valueOf(60);

    public List<WorkTimeResponse> getRegistrations(){
        return workTimeRepository.findAll().stream()
                .map(register -> workTimeMapper.toResponse(register))
                .toList();
    }

    public WorkTimeResponse registerWorkingTime(WorkTimeRegistrationRequest request){
        User user = currentUserService.getCurrentuser();

        validateWorkingTime(request);

        if(calculateWorkingTime(request).compareTo(REQUIRED_WORKING_HOURS) != 0){
            throw new ApplicationException(ErrorCode.WORKING_TIME_REGISTRATION_INVALID);
        }

        WorkingTimeRegistration workingTimeRegistration = workTimeMapper.toEntity(request);
        workingTimeRegistration.setUser(user);
        workingTimeRegistration.setStatus(RequestStatus.PENDING);
        workTimeRepository.save(workingTimeRegistration);

        return workTimeMapper.toResponse(workingTimeRegistration);
    }

    public WorkTimeResponse updateWorkingTime(Long id, UpdateWorkTimeRegistrationRequest request){
        User user = currentUserService.getCurrentuser();

        WorkingTimeRegistration workingTimeRegistration = workTimeRepository.findById(id)
                .orElseThrow(()-> new ApplicationException(ErrorCode.WORKING_TIME_REGISTRATION_NOT_FOUND));

        if( !RequestStatus.PENDING.equals(workingTimeRegistration.getStatus())){
            throw new ApplicationException(ErrorCode.WORKING_TIME_REGISTRATION_NOT_FOUND);
        }

        workingTimeRegistration.setApprovedBy(user);
        workingTimeRegistration.setStatus(request.getStatus());
        workingTimeRegistration.setUpdatedAt(LocalDateTime.now());
        workTimeRepository.save(workingTimeRegistration);

        return workTimeMapper.toResponse(workingTimeRegistration);
    }

    public void cancelRegister(Long id){
        User user = currentUserService.getCurrentuser();

        WorkingTimeRegistration workingTimeRegistration = workTimeRepository.findById(id)
                .orElseThrow(()-> new ApplicationException(ErrorCode.WORKING_TIME_REGISTRATION_NOT_FOUND));

        if( !user.getId().equals(workingTimeRegistration.getUser().getId())){
            throw new ApplicationException(ErrorCode.WORKING_TIME_REGISTRATION_NOT_FOUND);
        }
        workTimeRepository.delete(workingTimeRegistration);
    }

    private BigDecimal calculateWorkingTime(WorkTimeRegistrationRequest request){
        Duration morningDuration = Duration.between(request.getMorningStart(), request.getMorningEnd());
        Duration afternoonDuration = Duration.between(request.getAfternoonStart(), request.getAfternoonEnd());

        BigDecimal morningHours = BigDecimal.valueOf(morningDuration.toMinutes())
                .divide(MINUTES_PER_HOUR, 2, RoundingMode.HALF_UP);
        BigDecimal afternoonHours = BigDecimal.valueOf(afternoonDuration.toMinutes())
                .divide(MINUTES_PER_HOUR, 2, RoundingMode.HALF_UP);

        return morningHours.add(afternoonHours);
    }

    private void validateWorkingTime(WorkTimeRegistrationRequest request){
        if( !request.getMorningEnd().isAfter(request.getMorningStart())){
            throw new ApplicationException(ErrorCode.WORKING_TIME_REGISTRATION_INVALID);
        }

        if (!request.getAfternoonEnd().isAfter(request.getAfternoonStart())){
            throw new ApplicationException(ErrorCode.WORKING_TIME_REGISTRATION_INVALID);
        }

        if(request.getAfternoonStart().isBefore(request.getMorningEnd())){
            throw new ApplicationException(ErrorCode.WORKING_TIME_REGISTRATION_INVALID);
        }
    }
}
