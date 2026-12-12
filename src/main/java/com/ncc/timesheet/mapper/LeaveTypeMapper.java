package com.ncc.timesheet.mapper;

import com.ncc.timesheet.dto.request.LeaveTypeCreationRequest;
import com.ncc.timesheet.dto.request.LeaveTypeUpdateRequest;
import com.ncc.timesheet.dto.response.LeaveTypeResponse;
import com.ncc.timesheet.entity.LeaveType;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface LeaveTypeMapper {
    LeaveType toEntity(LeaveTypeCreationRequest request);

    LeaveTypeResponse toResponse(LeaveType leaveType);

    void updateEntity(LeaveTypeUpdateRequest request, @MappingTarget LeaveType leaveType);
}
