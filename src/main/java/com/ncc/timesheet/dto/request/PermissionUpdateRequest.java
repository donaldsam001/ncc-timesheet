package com.ncc.timesheet.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PermissionUpdateRequest {
    @NotBlank(message = "Permission name is required")
    @Size(max = 150)
    String name;

    @Size(max = 200)
    String displayName;

    Long parentId;

    Integer multiTenancySides;

    Boolean isConfiguration;
}
