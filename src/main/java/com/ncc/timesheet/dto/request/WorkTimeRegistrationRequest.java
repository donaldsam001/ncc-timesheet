package com.ncc.timesheet.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.time.LocalTime;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WorkTimeRegistrationRequest {
    @NotNull
    LocalDate effectiveDate;

    @NotNull
    LocalTime morningStart;

    @NotNull
    LocalTime morningEnd;

    @NotNull
    LocalTime afternoonStart;

    @NotNull
    LocalTime afternoonEnd;
}
