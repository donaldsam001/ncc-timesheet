package com.ncc.timesheet.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RoleDetailsResponse {
    Long id;
    String code;
    String description;

    List<PermissionResponse> permissions;
    List<UserResponse> users;

}
