package com.ncc.timesheet.dto.response;

import com.ncc.timesheet.entity.enums.TimesheetStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TimesheetResponse {
    Long id;
    String projectName;
    String taskName;
    String userName;
    LocalDate workDate;
    BigDecimal hours;
    TimesheetStatus status;
    String description;
    LocalDateTime submittedAt;
    LocalDateTime createdAt;

}
