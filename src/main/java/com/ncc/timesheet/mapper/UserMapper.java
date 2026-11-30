package com.ncc.timesheet.mapper;

import com.ncc.timesheet.dto.request.UserCreationRequest;
import com.ncc.timesheet.dto.response.UserResponse;
import com.ncc.timesheet.entity.User;
import org.mapstruct.Mapper;

@Mapper( componentModel = "spring")
public interface UserMapper {
    User toUser(UserCreationRequest request);

    UserResponse toUserResponse(User user);
}
