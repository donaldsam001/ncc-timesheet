package com.ncc.timesheet.controller;

import com.ncc.timesheet.dto.request.PublicHolidayCreationRequest;
import com.ncc.timesheet.dto.response.ApiResponse;
import com.ncc.timesheet.dto.response.PublicHolidayResponse;
import com.ncc.timesheet.service.PublicHolidayService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/public-holidays")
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

    @GetMapping
    public ApiResponse<List<PublicHolidayResponse>> getPublicHolidays(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month
    ) {
        return ApiResponse.<List<PublicHolidayResponse>>builder()
                .result(publicHolidayService.getPublicHolidays(year, month))
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<PublicHolidayResponse> getPublicHoliday(@PathVariable Long id) {
        return ApiResponse.<PublicHolidayResponse>builder()
                .result(publicHolidayService.getPublicHoliday(id))
                .build();
    }

}
