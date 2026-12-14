package com.ncc.timesheet.mapper;

import com.ncc.timesheet.dto.request.WorkTimeRegistrationRequest;
import com.ncc.timesheet.dto.response.WorkTimeResponse;
import com.ncc.timesheet.entity.WorkingTimeRegistration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface WorkTimeMapper {
    @Mapping(target = "approvedBy", ignore = true)
    WorkingTimeRegistration toEntity(WorkTimeRegistrationRequest request);

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "approvedBy.id", target = "approvedBy")
    WorkTimeResponse toResponse(WorkingTimeRegistration workingTimeRegistration);
}
