package com.ncc.timesheet.dto.response;

import com.ncc.timesheet.entity.Role;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProjectMemberResponse {
    Long id;
    Long projectId;
    Long employeeId;
    String email;
    String positionName;
}
