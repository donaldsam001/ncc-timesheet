package com.ncc.timesheet.controller;

import com.ncc.timesheet.dto.request.TimesheetEntryCreationRequest;
import com.ncc.timesheet.dto.request.TimesheetEntryUpdateRequest;
import com.ncc.timesheet.dto.response.ApiResponse;
import com.ncc.timesheet.dto.response.TimesheetEntryResponse;
import com.ncc.timesheet.service.TimesheetService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/mytimesheet")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MyTimesheetController {
    TimesheetService timesheetService;

    @PostMapping()
    public ApiResponse<TimesheetEntryResponse> createTimesheetEntry(@RequestBody @Valid TimesheetEntryCreationRequest request){
        return ApiResponse.<TimesheetEntryResponse>builder()
                .result(timesheetService.createTimesheetEntry(request))
                .build();
    }

    @GetMapping()
    public ApiResponse<List<TimesheetEntryResponse>> getTimesheets(){
        return ApiResponse.<List<TimesheetEntryResponse>>builder()
                .result(timesheetService.getTimesheets())
                .build();
    }

    @PostMapping("/submit")
    public ApiResponse<List<TimesheetEntryResponse>> submitTimesheets() {
        return ApiResponse.<List<TimesheetEntryResponse>>builder()
                .result(timesheetService.submitTimesheets())
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<TimesheetEntryResponse> getTimesheet(@PathVariable Long id) {
        return ApiResponse.<TimesheetEntryResponse>builder()
                .result(timesheetService.getTimesheet(id))
                .build();
    }

    @PatchMapping("/{id}")
    public ApiResponse<TimesheetEntryResponse> updateTimesheetEntry(
            @PathVariable Long id, @RequestBody @Valid TimesheetEntryUpdateRequest request) {
        return ApiResponse.<TimesheetEntryResponse>builder()
                .result(timesheetService.updateTimesheetEntry(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteTimesheetEntry(@PathVariable Long id) {
        timesheetService.deleteTimesheetEntry(id);
        return ApiResponse.<Void>builder().message("Remove timesheet entry " + id).build();
    }
}

