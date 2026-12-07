package com.ncc.timesheet.dto.response;

import com.ncc.timesheet.entity.enums.CommonStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TaskResponse {
    Long id;
    String name;
    String description;
    CommonStatus status;
}
