package com.ncc.timesheet.controller;

import com.ncc.timesheet.dto.response.ApiResponse;
import com.ncc.timesheet.dto.response.TeamCalendarMonthResponse;
import com.ncc.timesheet.entity.enums.RequestStatus;
import com.ncc.timesheet.entity.enums.RequestType;
import com.ncc.timesheet.service.TeamCalendarService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/team-calendar")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TeamCalendarController {
    TeamCalendarService teamCalendarService;

    @GetMapping
    public ApiResponse<TeamCalendarMonthResponse> getTeamCalendar(
            @RequestParam Integer year, @RequestParam Integer month,
            @RequestParam(required = false) String email, @RequestParam(required = false) RequestStatus status,
            @RequestParam(required = false) Long projectId, @RequestParam(required = false) RequestType type) {
        return ApiResponse.<TeamCalendarMonthResponse>builder()
                .result(teamCalendarService.getTeamCalendar(year, month, email, status, projectId, type))
                .build();
    }
}
