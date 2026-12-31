package com.ncc.timesheet.service;


import com.ncc.timesheet.dto.request.TimesheetEntryCreationRequest;
import com.ncc.timesheet.dto.request.TimesheetEntryUpdateRequest;
import com.ncc.timesheet.dto.request.TimesheetFilterRequest;
import com.ncc.timesheet.dto.request.TimesheetRejectRequest;
import com.ncc.timesheet.dto.response.TimesheetEntryResponse;
import com.ncc.timesheet.dto.response.TimesheetResponse;
import com.ncc.timesheet.entity.Project;
import com.ncc.timesheet.entity.Task;
import com.ncc.timesheet.entity.TimesheetEntry;
import com.ncc.timesheet.entity.User;
import com.ncc.timesheet.entity.enums.ErrorCode;
import com.ncc.timesheet.entity.enums.TimesheetPeriod;
import com.ncc.timesheet.entity.enums.TimesheetStatus;
import com.ncc.timesheet.exception.ApplicationException;
import com.ncc.timesheet.mapper.TimesheetEntryMapper;
import com.ncc.timesheet.repository.*;
import com.ncc.timesheet.service.util.CurrentUserService;
import com.ncc.timesheet.service.util.TimesheetExcelExporter;
import com.ncc.timesheet.service.util.ValidateInputService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TimesheetService {
    TimesheetEntryRepository timesheetEntryRepository;
    TimesheetEntryMapper timesheetEntryMapper;
    UserRepository userRepository;
    ProjectRepository projectRepository;
    TaskRepository taskRepository;
    CurrentUserService currentUserService;
    ValidateInputService validateInputService;
    TimesheetExcelExporter timesheetExcelExporter;
    ProjectMemberRepository projectMemberRepository;

    @Transactional
    public List<TimesheetResponse> listTimesheetEntry(TimesheetFilterRequest request){
        String projectNameFilter = validateInputService.validateStringInput(request.getProjectName());
        String userNameFilter = validateInputService.validateStringInput(request.getUserName());
        String taskNameFilter = validateInputService.validateStringInput(request.getTaskName());
        LocalDate referenceDate = LocalDate.now();
        TimesheetPeriod period = Objects.requireNonNullElse(
                request.getPeriod(), TimesheetPeriod.WEEK);
        LocalDate[] dates = calculateDateRange(period, referenceDate);

        List<TimesheetEntry> timesheetEntries = timesheetEntryRepository.findForReview(
                request.getBranchId(),
                projectNameFilter,
                userNameFilter,
                request.getDate(),
                taskNameFilter,
                dates[0],
                dates[1],
                request.getStatus()
        );

        return timesheetEntries.stream()
                .map(entry-> timesheetEntryMapper.toTimesheetResponse(entry))
                .toList();
    }

    @Transactional
    public List<TimesheetResponse> listTimesheetEntry(
            Long branchId, String projectName, String userName, LocalDate date, TimesheetStatus status,
            String taskName, TimesheetPeriod period){
        String projectNameFilter = validateInputService.validateStringInput(projectName);
        String userNameFilter = validateInputService.validateStringInput(userName);
        String taskNameFilter = validateInputService.validateStringInput(taskName);
        LocalDate referenceDate = LocalDate.now();
        LocalDate[] dates = calculateDateRange(period, referenceDate);

        List<TimesheetEntry> timesheetEntries = timesheetEntryRepository.findForReview(
                branchId,
                projectNameFilter,
                userNameFilter,
                date,
                taskNameFilter,
                dates[0],
                dates[1],
                status
        );

        return timesheetEntries.stream()
                .map(entry-> timesheetEntryMapper.toTimesheetResponse(entry))
                .toList();
    }

//    @Transactional(readOnly = true)
//    public List<TimesheetResponse> listTimesheetEntry(
//            String projectName, String userName, LocalDate date, String taskName){
//        String projectNameFilter = validateInputService.validateStringInput(projectName);
//        String userNameFilter = validateInputService.validateStringInput(userName);
//        String taskNameFilter = validateInputService.validateStringInput(taskName);
//        List<TimesheetEntry> timesheetEntries = timesheetEntryRepository.findAllTimesheet(
//                projectNameFilter,
//                userNameFilter,
//                date,
//                taskNameFilter
//        );
//
//        return timesheetEntries.stream()
//                .map(entry-> timesheetEntryMapper.toTimesheetResponse(entry))
//                .toList();
//    }

    @Transactional
    public List<TimesheetEntryResponse> getTimesheets(){
        User user = currentUserService.getCurrentUser();
        return timesheetEntryRepository.findAllByUser_Id(user.getId()).stream()
                .map(timesheetEntry -> timesheetEntryMapper.toResponse(timesheetEntry))
                .toList();
    }

    @Transactional
    public TimesheetEntryResponse getTimesheet(Long id){
        return timesheetEntryMapper.toResponse(findOwnedTimesheet(id));
    }

    @Transactional
    public TimesheetEntryResponse approveTimesheet(Long id){
        TimesheetEntry entry = findTimesheet(id);
        validateBeforeApproval(entry);

        User reviewer = currentUserService.getCurrentUser();

//        if (!projectMemberRepository.existsByProjectIdAndUserId(entry.getProject().getId(), reviewer.getId())){
//            throw new ApplicationException(ErrorCode.INVALID_PROJECT);
//        }

        entry.setStatus(TimesheetStatus.APPROVED);
        entry.setApprovedAt(LocalDateTime.now());
        entry.setApprovedBy(reviewer);
        timesheetEntryRepository.save(entry);

        return timesheetEntryMapper.toResponse(entry);
    }

    @Transactional
    public TimesheetEntryResponse rejectTimesheet(Long id, TimesheetRejectRequest request){
        TimesheetEntry entry = findTimesheet(id);

        if (! TimesheetStatus.SUBMITTED.equals(entry.getStatus())){
            throw new ApplicationException(ErrorCode.INVALID_STATUS);
        }

        entry.setStatus(TimesheetStatus.REJECTED);
        entry.setRejectReason(request.getReason());
//        entry.setApprovedBy(user);
        timesheetEntryRepository.save(entry);

        return timesheetEntryMapper.toResponse(entry);
    }

    @Transactional
    public TimesheetEntryResponse createTimesheetEntry(TimesheetEntryCreationRequest request){
        User user = currentUserService.getCurrentUser();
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

    @Transactional(propagation = Propagation.REQUIRED)
    public List<TimesheetEntryResponse> submitTimesheets() {
        User user = currentUserService.getCurrentUser();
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

    @Transactional(readOnly = true)
    public void exportToExcel(HttpServletResponse response) throws IOException {
        List<TimesheetEntry> entries = timesheetEntryRepository.findAll();

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        DateFormat format = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
        String currentDateTime = format.format(new Date());
        response.setHeader("Content-Disposition", "attachment; filename=timesheet_" + currentDateTime + ".xlsx");
        LocalDate now = LocalDate.now();

        Integer month = now.getMonthValue();
        Integer year = now.getYear();
        timesheetExcelExporter.export(response, entries, month, year);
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
        User user = currentUserService.getCurrentUser();

        if (!timesheetEntry.getUser().getId().equals(user.getId())) {
            throw new ApplicationException(ErrorCode.TIMESHEET_ENTRY_NOT_FOUND);
        }
        return timesheetEntry;
    }

    private TimesheetEntry findTimesheet(Long id){
        return timesheetEntryRepository.findById(id)
                .orElseThrow(()-> new ApplicationException(ErrorCode.TIMESHEET_ENTRY_NOT_FOUND));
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

    private LocalDate[] calculateDateRange(TimesheetPeriod period, LocalDate referenceDate){
        LocalDate startDate;
        LocalDate endDate;

        switch (period) {
            case WEEK -> {
                startDate = referenceDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                endDate = startDate.plusDays(6);
            }

            case MONTH -> {
                startDate = referenceDate.withDayOfMonth(1);
                endDate = referenceDate.withDayOfMonth(referenceDate.lengthOfMonth());
            }

            default -> throw new IllegalArgumentException( "Invalid timesheet period");
        }

        return new LocalDate[]{startDate, endDate};
    }

    private void validateBeforeApproval(TimesheetEntry entry){
        if (! TimesheetStatus.SUBMITTED.equals(entry.getStatus())){
            throw new ApplicationException(ErrorCode.INVALID_STATUS);
        }

        if(entry.getWorkDate().isAfter(LocalDate.now())){
            throw new ApplicationException(ErrorCode.INVALID_DATE);
        }

        if(entry.getHours() == null || entry.getHours().compareTo(BigDecimal.ZERO)<= 0){
            throw new ApplicationException(ErrorCode.INVALID_WORKING_HOURS);
        }

        if(!timesheetEntryRepository.existsByUser_IdAndProject_IdAndTask_IdAndWorkDate(
                entry.getUser().getId(), entry.getProject().getId(),
                entry.getTask().getId(), entry.getWorkDate())){
            throw new IllegalArgumentException("Invalid timesheet entry");
        }


    }
}
