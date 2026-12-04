package com.ncc.timesheet.controller;

import com.ncc.timesheet.dto.request.PermissionCreationRequest;
import com.ncc.timesheet.dto.request.PermissionUpdateRequest;
import com.ncc.timesheet.dto.request.UserCreationRequest;
import com.ncc.timesheet.dto.request.UserUpdateRequest;
import com.ncc.timesheet.dto.response.ApiResponse;
import com.ncc.timesheet.dto.response.PermissionResponse;
import com.ncc.timesheet.dto.response.UserResponse;
import com.ncc.timesheet.service.PermissionService;
import com.ncc.timesheet.service.UserService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RequestMapping("/permissions")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RestController
public class PermissionController {
    PermissionService permissionService;

    @GetMapping
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Admin.Permissions.View')")
    public ApiResponse<List<PermissionResponse>> getAllPermissions() {

        return ApiResponse.<List<PermissionResponse>>builder()
                .result(permissionService.getAllPermissions())
                .build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Admin.Permissions.View')")
    public ApiResponse<PermissionResponse> getPermission(
            @PathVariable Long id
    ) {
        return ApiResponse.<PermissionResponse>builder()
                .result(permissionService.getPermissionById(id))
                .build();
    }

    @PostMapping
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Admin.Permissions.Create')")
    public ApiResponse<PermissionResponse> createPermission(
            @Valid @RequestBody PermissionCreationRequest request
    ) {
        return ApiResponse.<PermissionResponse>builder()
                .result(permissionService.createPermission(request))
                .build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Admin.Permissions.Update')")
    public ApiResponse<PermissionResponse> updatePermission(
            @PathVariable Long id,
            @Valid @RequestBody PermissionUpdateRequest request
    ) {
        return ApiResponse.<PermissionResponse>builder()
                .result(permissionService.updatePermission(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Admin.Permissions.Delete')")
    public void deletePermission(@PathVariable Long id) {
        permissionService.deletePermission(id);
    }
}