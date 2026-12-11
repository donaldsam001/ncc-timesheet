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
import java.time.LocalDateTime;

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


    @Transactional
    public TimesheetEntryResponse createTimesheetEntry(TimesheetEntryCreationRequest request){
        User user = verifyUser();
        TimesheetEntry timesheetEntry = timesheetEntryMapper.toEntity(request);
        timesheetEntry.setStatus(TimesheetStatus.DRAFT);
        timesheetEntry.setUser(user);
        timesheetEntry.setProject(findProject(request.getProjectId()));
        timesheetEntry.setTask(findTask(request.getTaskId()));

        return timesheetEntryMapper.toResponse(timesheetEntryRepository.save(timesheetEntry));
    }

    @Transactional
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

    @Transactional
    public void deleteTimesheetEntry(Long id) {
        TimesheetEntry timesheetEntry = findOwnedTimesheet(id);
        if (timesheetEntry.getStatus() != TimesheetStatus.DRAFT) {
            throw new ApplicationException(ErrorCode.TIMESHEET_ENTRY_NOT_EDITABLE);
        }
        timesheetEntryRepository.delete(timesheetEntry);
    }

    @Transactional
    public List<TimesheetEntryResponse> submitTimesheets() {
        User user = verifyUser();
        List<TimesheetEntry> drafts = timesheetEntryRepository
                .findAllByUser_IdAndStatus(user.getId(), TimesheetStatus.DRAFT);

        if (drafts.isEmpty() || drafts.stream().anyMatch(draft -> hasMissingRequiredField(draft))) {
            throw new ApplicationException(ErrorCode.TIMESHEET_SUBMISSION_INVALID);
        }

        LocalDateTime submittedAt = LocalDateTime.now();
        drafts.forEach(timesheetEntry -> {
            timesheetEntry.setStatus(TimesheetStatus.SUBMITTED);
            timesheetEntry.setSubmittedAt(submittedAt);
        });

        return timesheetEntryRepository.saveAll(drafts).stream()
                .map(timesheetEntryMapper::toResponse)
                .toList();
    }

    private boolean hasMissingRequiredField(TimesheetEntry timesheetEntry) {
        return timesheetEntry.getProject() == null
                || timesheetEntry.getTask() == null
                || timesheetEntry.getWorkDate() == null
                || timesheetEntry.getHours() == null
                || timesheetEntry.getHours().signum() <= 0
                || timesheetEntry.getWorkingType() == null
                || timesheetEntry.getNote() == null
                || timesheetEntry.getNote().isBlank();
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
