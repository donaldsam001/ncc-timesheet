package com.ncc.timesheet.dto.response;

import com.ncc.timesheet.entity.enums.RequestStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WorkTimeResponse {

    Long id;

    Long userId;

    LocalDate effectiveDate;

    LocalTime morningStart;

    LocalTime morningEnd;

    LocalTime afternoonStart;

    LocalTime afternoonEnd;

    RequestStatus status;

    Long approvedBy;
}
