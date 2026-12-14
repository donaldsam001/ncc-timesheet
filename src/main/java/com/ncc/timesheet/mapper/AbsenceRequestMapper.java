package com.ncc.timesheet.mapper;

import com.ncc.timesheet.dto.request.AbsenceRequestCreationRequest;
import com.ncc.timesheet.dto.response.LeaveRequestResponse;
import com.ncc.timesheet.entity.AbsenceRequest;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface AbsenceRequestMapper {
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "leaveType", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "approvedBy", ignore = true)
    @Mapping(target = "approvedAt", ignore = true)
    AbsenceRequest toEntity(AbsenceRequestCreationRequest request);

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.email", target = "userEmail")
    @Mapping(source = "leaveType.name", target = "leaveTypeName")
    @Mapping(source = "approvedBy.id", target = "approvedById")
    LeaveRequestResponse toResponse(AbsenceRequest entity);
}
