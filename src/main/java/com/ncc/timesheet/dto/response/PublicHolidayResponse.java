package com.ncc.timesheet.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class PublicHolidayResponse {
    Long id;
    LocalDate holidayDate;
    LocalDate endDate;
    String note;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
