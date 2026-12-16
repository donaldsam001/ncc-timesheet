package com.ncc.timesheet.mapper;

import com.ncc.timesheet.dto.request.TimesheetEntryCreationRequest;
import com.ncc.timesheet.dto.request.TimesheetEntryUpdateRequest;
import com.ncc.timesheet.dto.response.TimesheetEntryResponse;
import com.ncc.timesheet.dto.response.TimesheetResponse;
import com.ncc.timesheet.entity.TimesheetEntry;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface TimesheetEntryMapper {

    @Mapping(source = "workingTime", target = "hours")
    TimesheetEntry toEntity(TimesheetEntryCreationRequest request);

    @Mapping(target = "project", ignore = true)
    @Mapping(target = "task", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "submittedAt", ignore = true)
    @Mapping(target = "approvedBy", ignore = true)
    @Mapping(target = "approvedAt", ignore = true)
    @Mapping(target = "rejectReason", ignore = true)
    @Mapping(source = "workingTime", target = "hours")
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(TimesheetEntryUpdateRequest request,
                      @MappingTarget TimesheetEntry timesheetEntry);

    @Mapping(source = "project.id", target = "projectId")
    @Mapping(source = "project.name", target = "projectName")
    @Mapping(source = "task.id", target = "taskId")
    @Mapping(source = "task.name", target = "taskName")
    TimesheetEntryResponse toResponse(TimesheetEntry timesheetEntry);

    @Mapping(source = "note", target = "description")
    @Mapping(source = "user.fullName", target = "userName")
    @Mapping(source = "project.name", target = "projectName")
    @Mapping(source = "task.name", target = "taskName")
    @Mapping(source = "createdAt", target = "createdAt")
    @Mapping(source = "workDate", target = "workDate")
    TimesheetResponse toTimesheetResponse(TimesheetEntry timesheetEntry);
}
