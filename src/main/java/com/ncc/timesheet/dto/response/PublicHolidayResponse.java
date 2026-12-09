package com.ncc.timesheet.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PublicHolidayResponse {
    Long id;
    LocalDate holidayDate;
    LocalDate endDate;
    String note;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
