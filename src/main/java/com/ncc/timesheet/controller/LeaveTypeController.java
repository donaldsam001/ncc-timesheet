package com.ncc.timesheet.controller;

import com.ncc.timesheet.dto.request.LeaveTypeCreationRequest;
import com.ncc.timesheet.dto.request.LeaveTypeUpdateRequest;
import com.ncc.timesheet.dto.response.ApiResponse;
import com.ncc.timesheet.dto.response.LeaveTypeResponse;
import com.ncc.timesheet.service.LeaveTypeService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/leave-types")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LeaveTypeController {
    LeaveTypeService leaveTypeService;

    @GetMapping
    public ApiResponse<List<LeaveTypeResponse>> getLeaveTypes(){
        return ApiResponse.<List<LeaveTypeResponse>>builder()
                .result(leaveTypeService.getLeaveTypes())
                .build();
    }

//    @GetMapping
//    public ApiResponse<Page<LeaveTypeResponse>> getLeaveTypes(
//            @RequestParam(required = false) String search,
//            @RequestParam(required = false) CommonStatus status,
//            @RequestParam(defaultValue = "false") boolean activeOnly,
//            @RequestParam(defaultValue = "0") int page,
//            @RequestParam(defaultValue = "20") int size,
//            @RequestParam(defaultValue = "name") String sortBy,
//            @RequestParam(defaultValue = "asc") String direction) {
//        return ApiResponse.<Page<LeaveTypeResponse>>builder()
//                .result(leaveTypeService.getLeaveTypes(search, status, activeOnly, page, size, sortBy, direction))
//                .build();
//    }

    @GetMapping("/{id}")
    public ApiResponse<LeaveTypeResponse> getLeaveType(@PathVariable Long id) {
        return ApiResponse.<LeaveTypeResponse>builder()
                .result(leaveTypeService.getLeaveType(id))
                .build();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<LeaveTypeResponse> createLeaveType(@RequestBody @Valid LeaveTypeCreationRequest request) {
        return ApiResponse.<LeaveTypeResponse>builder()
                .result(leaveTypeService.createLeaveType(request))
                .build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<LeaveTypeResponse> updateLeaveType(@PathVariable Long id,
                                                            @RequestBody @Valid LeaveTypeUpdateRequest request) {
        return ApiResponse.<LeaveTypeResponse>builder()
                .result(leaveTypeService.updateLeaveType(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deactivateLeaveType(@PathVariable Long id) {
        leaveTypeService.deactivateLeaveType(id);
        return ApiResponse.<Void>builder().message("Leave type deactivated").build();
    }
}
