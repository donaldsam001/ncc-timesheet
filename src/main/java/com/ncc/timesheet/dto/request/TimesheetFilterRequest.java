package com.ncc.timesheet.dto.request;

import com.ncc.timesheet.entity.enums.TimesheetPeriod;
import com.ncc.timesheet.entity.enums.TimesheetStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TimesheetFilterRequest {
    Long branchId;
    String projectName;
    String userName;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate date;
    String taskName;

    TimesheetPeriod period = TimesheetPeriod.WEEK;

    TimesheetStatus status;
}
