package com.ncc.timesheet.mapper;

import com.ncc.timesheet.dto.response.ProjectTaskResponse;
import com.ncc.timesheet.entity.ProjectTask;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProjectTaskMapper {
    @Mapping(source = "project.id", target = "projectId")
    @Mapping(source = "task.id", target = "taskId")
    @Mapping(source = "task.name", target = "taskName")
    @Mapping(source = "task.description", target = "taskDescription")
    @Mapping(source = "isDefault", target = "isDefault")
    ProjectTaskResponse toProjectTaskResponse(ProjectTask projectTask);
}
