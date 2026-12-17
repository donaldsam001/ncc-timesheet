package com.ncc.timesheet.dto.response;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeamCalendarDayResponse {
    private LocalDate date;

    private List<AbsenceRequestResponse> object;
}
