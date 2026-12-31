package com.ncc.timesheet.controller;

import com.ncc.timesheet.dto.request.TimesheetFilterRequest;
import com.ncc.timesheet.dto.response.TimesheetResponse;
import com.ncc.timesheet.service.TimesheetService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/timesheet-monitoring")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TimesheetMonitoringController {
    TimesheetService service;

    @GetMapping
    public ResponseEntity<List<TimesheetResponse>> getList(
            @ModelAttribute("filter") TimesheetFilterRequest request) {
        return ResponseEntity.ok(service.listTimesheetEntry(request));
    }
}
