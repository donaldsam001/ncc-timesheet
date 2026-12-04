package com.ncc.timesheet.dto.request;

import com.ncc.timesheet.entity.RolePermission;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PermissionCreationRequest {
    @NotBlank(message = "Permission name is required")
    @Size(max = 150)
    String name;

    @Size(max = 200)
    String displayName;

    String parentName;

    Integer multiTenancySides;

    Boolean isConfiguration;

}
