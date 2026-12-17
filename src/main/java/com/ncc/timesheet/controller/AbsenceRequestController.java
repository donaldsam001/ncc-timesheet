package com.ncc.timesheet.controller;

import com.ncc.timesheet.dto.request.AbsenceRequestCreationRequest;
import com.ncc.timesheet.dto.request.AbsenceRequestUpdateRequest;
import com.ncc.timesheet.dto.response.ApiResponse;
import com.ncc.timesheet.dto.response.LeaveRequestResponse;
import com.ncc.timesheet.service.AbsenceRequestService;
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
public class AbsenceRequestController {
    AbsenceRequestService absenceRequestService;

    @PostMapping
    public ApiResponse<LeaveRequestResponse> createLeaveRequest(
            @RequestBody @Valid AbsenceRequestCreationRequest request) {
        return ApiResponse.<LeaveRequestResponse>builder()
                .result(absenceRequestService.createLeaveRequest(request)).build();
    }

    @GetMapping
    public ApiResponse<List<LeaveRequestResponse>> viewByMonth(@RequestParam Integer year,
                                                               @RequestParam Integer month) {
        return ApiResponse.<List<LeaveRequestResponse>>builder()
                .result(absenceRequestService.viewByMonth(year, month)).build();
    }

    // For ADMIN role
//    @PreAuthorize("hasRole('ADMIN')")
//    @GetMapping
//    public ApiResponse<List<LeaveRequestResponse>> getAllLeaveRequests() {
//        return ApiResponse.<List<LeaveRequestResponse>>builder()
//                .result(absenceRequestService.getAllLeaveRequests()).build();
//    }

    // For PM role
    @PreAuthorize("hasAnyRole('PROJECT_MANAGER', 'ADMIN')")
    @GetMapping("/users/{id}")
    public ApiResponse<List<LeaveRequestResponse>> getLeaveRequests(@PathVariable Long id) {
        return ApiResponse.<List<LeaveRequestResponse>>builder()
                .result(absenceRequestService.getLeaveRequests(id)).build();
    }

    // For myself
    @GetMapping("/me")
    public ApiResponse<List<LeaveRequestResponse>> getMyLeaveRequests() {
        return ApiResponse.<List<LeaveRequestResponse>>builder()
                .result(absenceRequestService.getAllMyLeaveRequests()).build();
    }

    // a specific request for myself
    @GetMapping("/{id}")
    public ApiResponse<LeaveRequestResponse> getLeaveRequest(@PathVariable Long id) {
        return ApiResponse.<LeaveRequestResponse>builder()
                .result(absenceRequestService.getMyLeaveRequest(id)).build();
    }

    @PreAuthorize("hasAnyRole('PROJECT_MANAGER', 'ADMIN')")
    @PatchMapping("/{id}")
    public ApiResponse<LeaveRequestResponse> updateLeaveRequest(
            @PathVariable Long id,
            @RequestBody AbsenceRequestUpdateRequest request) {
        return ApiResponse.<LeaveRequestResponse>builder()
                .result(absenceRequestService.updateLeaveRequest(id, request)).build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteLeaveRequest(@PathVariable Long id) {
        absenceRequestService.deleteLeaveRequest(id);
        return ApiResponse.<Void>builder().message("Remove leave request " + id).build();
    }
}
