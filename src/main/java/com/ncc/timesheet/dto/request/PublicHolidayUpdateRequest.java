package com.ncc.timesheet.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PublicHolidayUpdateRequest {
    @NotBlank
    LocalDate holidayDate;

    LocalDate endDate;

    @NotBlank
    String note;
}
