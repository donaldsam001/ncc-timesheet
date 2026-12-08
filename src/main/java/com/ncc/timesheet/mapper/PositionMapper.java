package com.ncc.timesheet.mapper;

import com.ncc.timesheet.dto.request.LeaveTypeUpdateRequest;
import com.ncc.timesheet.dto.request.PositionCreationRequest;
import com.ncc.timesheet.dto.request.PositionUpdateRequest;
import com.ncc.timesheet.dto.response.PositionResponse;
import com.ncc.timesheet.entity.LeaveType;
import com.ncc.timesheet.entity.Position;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "Spring")
public interface PositionMapper {
    Position toPosition(PositionCreationRequest request);
    PositionResponse toPositionResponse(Position position);
    void updateEntity(PositionUpdateRequest request, @MappingTarget Position position);
}
