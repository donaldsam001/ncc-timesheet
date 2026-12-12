package com.ncc.timesheet.controller;

import com.ncc.timesheet.dto.request.LeaveRequestCreationRequest;
import com.ncc.timesheet.dto.response.ApiResponse;
import com.ncc.timesheet.dto.response.LeaveRequestResponse;
import com.ncc.timesheet.entity.enums.RequestStatus;
import com.ncc.timesheet.service.LeaveRequestService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/absence-day")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LeaveRequestController {
    LeaveRequestService leaveRequestService;

    @PostMapping
    public ApiResponse<LeaveRequestResponse> createLeaveRequest(
            @RequestBody @Valid LeaveRequestCreationRequest request) {
        return ApiResponse.<LeaveRequestResponse>builder()
                .result(leaveRequestService.createLeaveRequest(request)).build();
    }

    // For ADMIN role
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ApiResponse<List<LeaveRequestResponse>> getAllLeaveRequests() {
        return ApiResponse.<List<LeaveRequestResponse>>builder()
                .result(leaveRequestService.getAllLeaveRequests()).build();
    }

    // For PM role
    @PreAuthorize("hasAnyRole('PROJECT_MANAGER', 'ADMIN')")
    @GetMapping("/{id}")
    public ApiResponse<List<LeaveRequestResponse>> getLeaveRequests(@PathVariable Long id) {
        return ApiResponse.<List<LeaveRequestResponse>>builder()
                .result(leaveRequestService.getLeaveRequests(id)).build();
    }

    // For myself
    @GetMapping
    public ApiResponse<List<LeaveRequestResponse>> getMyLeaveRequests() {
        return ApiResponse.<List<LeaveRequestResponse>>builder()
                .result(leaveRequestService.getAllMyLeaveRequests()).build();
    }

    @GetMapping("/{id}")
    public ApiResponse<LeaveRequestResponse> getLeaveRequest(@PathVariable Long id) {
        return ApiResponse.<LeaveRequestResponse>builder()
                .result(leaveRequestService.getMyLeaveRequest(id)).build();
    }

    @PreAuthorize("hasAnyRole('PROJECT_MANAGER', 'ADMIN')")
    @PostMapping("/{id}")
    public ApiResponse<LeaveRequestResponse> updateLeaveRequest(
            @PathVariable Long id,
            @RequestBody RequestStatus status) {
        return ApiResponse.<LeaveRequestResponse>builder()
                .result(leaveRequestService.updateLeaveRequest(id, status)).build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteLeaveRequest(@PathVariable Long id) {
        leaveRequestService.deleteLeaveRequest(id);
        return ApiResponse.<Void>builder().message("Remove leave request " + id).build();
    }
}
