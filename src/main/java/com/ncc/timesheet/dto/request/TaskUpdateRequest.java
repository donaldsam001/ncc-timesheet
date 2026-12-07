package com.ncc.timesheet.dto.request;

import com.ncc.timesheet.entity.enums.CommonStatus;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TaskUpdateRequest {
    @Size(max = 120)
    String name;

    @Size(max = 255)
    String description;

    CommonStatus status;
}
