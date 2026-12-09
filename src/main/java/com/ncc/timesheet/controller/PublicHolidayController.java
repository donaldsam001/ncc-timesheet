package com.ncc.timesheet.controller;

import com.ncc.timesheet.dto.request.LeaveTypeCreationRequest;
import com.ncc.timesheet.dto.request.PublicHolidayCreationRequest;
import com.ncc.timesheet.dto.response.ApiResponse;
import com.ncc.timesheet.dto.response.LeaveTypeResponse;
import com.ncc.timesheet.dto.response.PublicHolidayResponse;
import com.ncc.timesheet.entity.PublicHoliday;
import com.ncc.timesheet.service.PublicHolidayService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/public-holiday")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PublicHolidayController {
    PublicHolidayService publicHolidayService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PublicHolidayResponse> createPublicHoliday(@RequestBody @Valid PublicHolidayCreationRequest request) {
        return ApiResponse.<PublicHolidayResponse>builder()
                .result(publicHolidayService.createPublicHoliday(request))
                .build();
    }

}
