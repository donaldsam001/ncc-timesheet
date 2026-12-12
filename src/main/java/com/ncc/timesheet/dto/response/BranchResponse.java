package com.ncc.timesheet.dto.response;

import com.ncc.timesheet.entity.enums.CommonStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BranchResponse {
    Long id;
    String code;
    String name;
    String displayName;
    LocalTime morningStart;
    LocalTime morningEnd;
    LocalTime afternoonStart;
    LocalTime afternoonEnd;
    CommonStatus status;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
