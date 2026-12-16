package com.ncc.timesheet.controller;

import com.ncc.timesheet.dto.response.ApiResponse;
import com.ncc.timesheet.dto.response.TimesheetResponse;
import com.ncc.timesheet.service.TimesheetService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/timesheet")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TimesheetController {
    TimesheetService timesheetService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
    public ApiResponse<List<TimesheetResponse>> listTimesheets(
            @RequestParam(required = false) String projectName, @RequestParam(required = false) String userName,
            @RequestParam(required = false) LocalDate date, @RequestParam(required = false) String taskName
    ){
        return ApiResponse.<List<TimesheetResponse>>builder()
                .result(timesheetService.listTimesheetEntry(projectName, userName, date, taskName))
                .build();
    }
}
