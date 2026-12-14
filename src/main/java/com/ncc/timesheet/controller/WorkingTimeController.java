package com.ncc.timesheet.controller;

import com.ncc.timesheet.dto.request.UpdateWorkTimeRegistrationRequest;
import com.ncc.timesheet.dto.request.WorkTimeRegistrationRequest;
import com.ncc.timesheet.dto.response.ApiResponse;
import com.ncc.timesheet.dto.response.WorkTimeResponse;
import com.ncc.timesheet.service.WorkTimeService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/working-time")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@RestController
public class WorkingTimeController {
    WorkTimeService workTimeService;

    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
    @GetMapping
    public ApiResponse<List<WorkTimeResponse>> getRegistrations(){
        return ApiResponse.<List<WorkTimeResponse>>builder()
                .result(workTimeService.getRegistrations())
                .build();
    }

    @PostMapping
    public ApiResponse<WorkTimeResponse> registerWorkingTime( @RequestBody WorkTimeRegistrationRequest request){
        return ApiResponse.<WorkTimeResponse>builder()
                .result(workTimeService.registerWorkingTime(request))
                .build();
    }

    @PatchMapping("/{id}")
    public ApiResponse<WorkTimeResponse> updateWorkingTime(@PathVariable Long id, @RequestBody UpdateWorkTimeRegistrationRequest request){
        return ApiResponse.<WorkTimeResponse>builder()
                .result(workTimeService.updateWorkingTime(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> cancelRequest(@PathVariable Long id){
        workTimeService.cancelRegister(id);
        return ApiResponse.<Void>builder()
                .message("Cancel request " + id)
                .build();
    }
}
