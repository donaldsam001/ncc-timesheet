package com.ncc.timesheet.dto.response;

import com.ncc.timesheet.entity.enums.TimesheetStatus;
import com.ncc.timesheet.entity.enums.WorkingType;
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
public class TimesheetEntryResponse {
    Long id;

    Long projectId;
    String projectName;

    Long taskId;
    String taskName;

    LocalDate workDate;
    BigDecimal hours;
    WorkingType workingType;

    String note;

    TimesheetStatus status;

    LocalDateTime submittedAt;

    LocalDateTime approvedAt;

    String rejectReason;
}
