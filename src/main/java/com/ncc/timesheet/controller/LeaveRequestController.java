package com.ncc.timesheet.controller;

import com.ncc.timesheet.dto.request.LeaveRequestCreationRequest;
import com.ncc.timesheet.dto.request.LeaveRequestUpdateRequest;
import com.ncc.timesheet.dto.response.ApiResponse;
import com.ncc.timesheet.dto.response.LeaveRequestResponse;
import com.ncc.timesheet.entity.AbsenceRequest;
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
    @GetMapping("/users/{id}")
    public ApiResponse<List<LeaveRequestResponse>> getLeaveRequests(@PathVariable Long id) {
        return ApiResponse.<List<LeaveRequestResponse>>builder()
                .result(leaveRequestService.getLeaveRequests(id)).build();
    }

    // For myself
    @GetMapping("/me")
    public ApiResponse<List<LeaveRequestResponse>> getMyLeaveRequests() {
        return ApiResponse.<List<LeaveRequestResponse>>builder()
                .result(leaveRequestService.getAllMyLeaveRequests()).build();
    }

    // a specific request for myself
    @GetMapping("/{id}")
    public ApiResponse<LeaveRequestResponse> getLeaveRequest(@PathVariable Long id) {
        return ApiResponse.<LeaveRequestResponse>builder()
                .result(leaveRequestService.getMyLeaveRequest(id)).build();
    }

    @PreAuthorize("hasAnyRole('PROJECT_MANAGER', 'ADMIN')")
    @PatchMapping("/{id}")
    public ApiResponse<LeaveRequestResponse> updateLeaveRequest(
            @PathVariable Long id,
            @RequestBody LeaveRequestUpdateRequest request) {
        return ApiResponse.<LeaveRequestResponse>builder()
                .result(leaveRequestService.updateLeaveRequest(id, request)).build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteLeaveRequest(@PathVariable Long id) {
        leaveRequestService.deleteLeaveRequest(id);
        return ApiResponse.<Void>builder().message("Remove leave request " + id).build();
    }
}
