package com.ncc.timesheet.mapper;

import com.ncc.timesheet.dto.request.UserCreationRequest;
import com.ncc.timesheet.dto.response.UserResponse;
import com.ncc.timesheet.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper( componentModel = "spring")
public interface UserMapper {
    User toUser(UserCreationRequest request);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "email", source = "email")
    @Mapping(target = "fullName", source = "fullName")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "branchId", source = "branch.id")
    @Mapping(target = "positionId", source = "position.id")
    @Mapping(target = "trainerId", source = "trainer.id")
    UserResponse toUserResponse(User user);
}
