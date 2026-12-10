package com.ncc.timesheet.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProjectTaskResponse {
    Long id;
    Long projectId;
    Long taskId;
    String taskName;
    String taskDescription;
    Boolean isDefault;
}
