package com.ncc.timesheet.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PublicHolidayCreationRequest {
    @NotBlank
    LocalDate holidayDate;

    LocalDate endDate;

    @NotBlank
    String note;
}
