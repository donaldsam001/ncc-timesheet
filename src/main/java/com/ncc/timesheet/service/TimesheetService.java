package com.ncc.timesheet.service;


import com.ncc.timesheet.dto.request.TimesheetEntryCreationRequest;
import com.ncc.timesheet.dto.request.TimesheetEntryUpdateRequest;
import com.ncc.timesheet.dto.response.TimesheetEntryResponse;
import com.ncc.timesheet.entity.Project;
import com.ncc.timesheet.entity.Task;
import com.ncc.timesheet.entity.TimesheetEntry;
import com.ncc.timesheet.entity.User;
import com.ncc.timesheet.entity.enums.ErrorCode;
import com.ncc.timesheet.entity.enums.TimesheetStatus;
import com.ncc.timesheet.exception.ApplicationException;
import com.ncc.timesheet.mapper.TimesheetEntryMapper;
import com.ncc.timesheet.repository.ProjectRepository;
import com.ncc.timesheet.repository.TaskRepository;
import com.ncc.timesheet.repository.TimesheetEntryRepository;
import com.ncc.timesheet.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TimesheetService {
    TimesheetEntryRepository timesheetEntryRepository;
    TimesheetEntryMapper timesheetEntryMapper;
    UserRepository userRepository;
    ProjectRepository projectRepository;
    TaskRepository taskRepository;

    @Transactional(readOnly = true)
    public List<TimesheetEntryResponse> getTimesheets(){
        User user = verifyUser();
        return timesheetEntryRepository.findAllByUser_Id(user.getId()).stream()
                .map(timesheetEntry -> timesheetEntryMapper.toResponse(timesheetEntry))
                .toList();
    }

    @Transactional(readOnly = true)
    public TimesheetEntryResponse getTimesheet(Long id){
        return timesheetEntryMapper.toResponse(findOwnedTimesheet(id));
    }


    public TimesheetEntryResponse createTimesheetEntry(TimesheetEntryCreationRequest request){
        User user = verifyUser();
        TimesheetEntry timesheetEntry = timesheetEntryMapper.toEntity(request);
        timesheetEntry.setStatus(TimesheetStatus.DRAFT);
        timesheetEntry.setUser(user);
        timesheetEntry.setProject(findProject(request.getProjectId()));
        timesheetEntry.setTask(findTask(request.getTaskId()));

        return timesheetEntryMapper.toResponse(timesheetEntryRepository.save(timesheetEntry));
    }

    public TimesheetEntryResponse updateTimesheetEntry(Long id, TimesheetEntryUpdateRequest request){
        TimesheetEntry timesheetEntry = findOwnedTimesheet(id);
        if (timesheetEntry.getStatus() != TimesheetStatus.DRAFT) {
            throw new ApplicationException(ErrorCode.TIMESHEET_ENTRY_NOT_EDITABLE);
        }
        timesheetEntryMapper.updateEntity(request, timesheetEntry);
        if (request.getProjectId() != null) {
            timesheetEntry.setProject(findProject(request.getProjectId()));
        }
        if (request.getTaskId() != null) {
            timesheetEntry.setTask(findTask(request.getTaskId()));
        }
        return timesheetEntryMapper.toResponse(timesheetEntryRepository.save(timesheetEntry));
    }

    public void deleteTimesheetEntry(Long id) {
        TimesheetEntry timesheetEntry = findOwnedTimesheet(id);
        if (timesheetEntry.getStatus() != TimesheetStatus.DRAFT) {
            throw new ApplicationException(ErrorCode.TIMESHEET_ENTRY_NOT_EDITABLE);
        }
        timesheetEntryRepository.delete(timesheetEntry);
    }

    private TimesheetEntry findOwnedTimesheet(Long id) {
        TimesheetEntry timesheetEntry = findTimesheet(id);
        if (!timesheetEntry.getUser().getId().equals(verifyUser().getId())) {
            throw new ApplicationException(ErrorCode.TIMESHEET_ENTRY_NOT_FOUND);
        }
        return timesheetEntry;
    }

    private TimesheetEntry findTimesheet(Long id){
        return timesheetEntryRepository.findById(id)
                .orElseThrow(()-> new ApplicationException(ErrorCode.TIMESHEET_ENTRY_NOT_FOUND));
    }

    private User verifyUser(){
        var authentication = SecurityContextHolder.getContext();
        String email = authentication.getAuthentication().getName();

        return userRepository.findByEmail(email).orElseThrow(
                ()-> new ApplicationException(ErrorCode.USER_NOT_EXISTED));
    }

    private Project findProject(Long id){
        return projectRepository.findById(id).orElseThrow(
                ()->new ApplicationException(ErrorCode.PROJECT_NOT_FOUND)
        );
    }

    private Task findTask(Long id){
        return taskRepository.findById(id).orElseThrow(
                ()->new ApplicationException(ErrorCode.TASK_NOT_FOUND)
        );
    }



}
