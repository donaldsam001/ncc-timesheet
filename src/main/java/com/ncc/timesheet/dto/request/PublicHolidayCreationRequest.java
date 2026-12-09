package com.ncc.timesheet.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PublicHolidayCreationRequest {
    @NotNull
    LocalDate holidayDate;

    LocalDate endDate;

    @NotBlank(message = "INVALID_KEY")
    @Size(max = 255, message = "INVALID_KEY")
    String note;
}
