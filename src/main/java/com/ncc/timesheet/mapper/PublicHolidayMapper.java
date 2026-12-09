package com.ncc.timesheet.mapper;

import com.ncc.timesheet.dto.request.PublicHolidayCreationRequest;
import com.ncc.timesheet.dto.request.PublicHolidayUpdateRequest;
import com.ncc.timesheet.dto.response.PublicHolidayResponse;
import com.ncc.timesheet.entity.PublicHoliday;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface PublicHolidayMapper {
    PublicHoliday toEntity(PublicHolidayCreationRequest request);

    PublicHolidayResponse toResponse(PublicHoliday publicHoliday);

    void updateEntity(PublicHolidayUpdateRequest request, @MappingTarget PublicHoliday publicHoliday);
}
