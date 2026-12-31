package com.ncc.timesheet.controller;

import com.ncc.timesheet.dto.request.TimesheetFilterRequest;
import com.ncc.timesheet.dto.request.TimesheetRejectRequest;
import com.ncc.timesheet.dto.response.ApiResponse;
import com.ncc.timesheet.dto.response.TimesheetEntryResponse;
import com.ncc.timesheet.dto.response.TimesheetResponse;
import com.ncc.timesheet.entity.enums.TimesheetPeriod;
import com.ncc.timesheet.entity.enums.TimesheetStatus;
import com.ncc.timesheet.service.TimesheetService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/review-timesheet")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TimesheetController {
    TimesheetService timesheetService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
    public ApiResponse<List<TimesheetResponse>> listTimesheets(
            @ModelAttribute TimesheetFilterRequest request
            ){
        return ApiResponse.<List<TimesheetResponse>>builder()
                .result(timesheetService.listTimesheetEntry(request))
                .build();
    }

    @RequestMapping(value = "/export", method = {RequestMethod.GET, RequestMethod.POST})
    @PreAuthorize("hasRole('ADMIN')")
    public void exportTimesheet(HttpServletResponse response) throws IOException {
        timesheetService.exportToExcel(response);
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
    public ApiResponse<TimesheetEntryResponse> approveTimesheet(@PathVariable Long id){
        return ApiResponse.<TimesheetEntryResponse>builder()
                .result(timesheetService.approveTimesheet(id))
                .build();
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
    public ApiResponse<TimesheetEntryResponse> rejectTimesheet(
            @PathVariable Long id, @RequestBody @Valid TimesheetRejectRequest request){
        return ApiResponse.<TimesheetEntryResponse>builder()
                .result(timesheetService.rejectTimesheet(id, request))
                .build();
    }

//    @GetMapping
//    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
//    public ApiResponse<List<TimesheetResponse>> listTimesheets( @RequestParam(required = false) Long branchId,
//            @RequestParam(required = false) String projectName, @RequestParam(required = false) String userName,
//            @RequestParam(required = false) LocalDate date, @RequestParam(required = false) String taskName,
//            @RequestParam(defaultValue = "WEEK") TimesheetPeriod period, @RequestParam(required = false) TimesheetStatus status
//            ){
//        return ApiResponse.<List<TimesheetResponse>>builder()
//                .result(timesheetService.listTimesheetEntry(branchId, projectName, userName, date, status, taskName, period))
//                .build();
//    }

//    @GetMapping
//    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
//    public ApiResponse<List<TimesheetResponse>> listTimesheets(
//            @RequestParam(required = false) String projectName, @RequestParam(required = false) String userName,
//            @RequestParam(required = false) LocalDate date, @RequestParam(required = false) String taskName
//    ){
//        return ApiResponse.<List<TimesheetResponse>>builder()
//                .result(timesheetService.listTimesheetEntry(projectName, userName, date, taskName))
//                .build();
//    }
}
