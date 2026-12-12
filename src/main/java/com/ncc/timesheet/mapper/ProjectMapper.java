package com.ncc.timesheet.mapper;

import com.ncc.timesheet.dto.request.ProjectCreationRequest;
import com.ncc.timesheet.dto.response.ProjectResponse;
import com.ncc.timesheet.entity.Project;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProjectMapper {
    @Mapping(target = "client", ignore = true)
    @Mapping(target = "status", ignore = true)
    Project toProject(ProjectCreationRequest request);

    @Mapping(target = "clientId", source = "client.id")
    @Mapping(target = "clientCode", source = "client.code")
    @Mapping(target = "clientName", source = "client.name")
    ProjectResponse toProjectResponse(Project project);
}
