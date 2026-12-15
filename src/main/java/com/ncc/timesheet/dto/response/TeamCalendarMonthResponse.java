package com.ncc.timesheet.dto.response;

import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeamCalendarMonthResponse {
    private Integer year;

    private Integer month;

    private List<TeamCalendarDayResponse> days;
}
