package com.ncc.timesheet.dto.response;

import com.ncc.timesheet.entity.enums.CommonStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LeaveTypeResponse {
    Long id;
    String name;
    Integer daysAllowed;
    String description;
    CommonStatus status;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
