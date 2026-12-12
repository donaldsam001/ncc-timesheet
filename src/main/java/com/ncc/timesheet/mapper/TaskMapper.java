package com.ncc.timesheet.mapper;

import com.ncc.timesheet.dto.request.TaskCreationRequest;
import com.ncc.timesheet.dto.response.TaskResponse;
import com.ncc.timesheet.entity.Task;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TaskMapper {
    Task toTask(TaskCreationRequest request);
    TaskResponse toTaskResponse(Task task);
}
