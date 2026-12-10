package com.ncc.timesheet.mapper;

import com.ncc.timesheet.dto.response.ProjectMemberResponse;
import com.ncc.timesheet.entity.ProjectMember;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProjectMemberMapper {
    @Mapping(source = "project.id", target = "projectId")
    @Mapping(source = "user.id", target = "employeeId")
    @Mapping(source = "user.email", target = "email")
    @Mapping(source = "position.name", target = "positionName")
    ProjectMemberResponse toProjectMemberResponse(ProjectMember projectMember);
}
