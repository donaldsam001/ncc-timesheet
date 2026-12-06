package com.ncc.timesheet.dto.request;

import com.ncc.timesheet.entity.RolePermission;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RoleCreationRequest {
    @NotBlank
    String name;
    String description;

    @NotEmpty(message = "At least one permission is required")
    List<@Valid PermissionCreationRequest> permissions;
}
