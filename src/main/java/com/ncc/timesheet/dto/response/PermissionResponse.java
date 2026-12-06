package com.ncc.timesheet.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PermissionResponse {
    Long id;
    String name;
    String displayName;

    Long parentId;
    String parentName;

    Integer multiTenancySides;
    Boolean isConfiguration;

    List<PermissionResponse> children;
}
