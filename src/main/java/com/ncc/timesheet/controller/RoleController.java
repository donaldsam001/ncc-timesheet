package com.ncc.timesheet.controller;

import com.ncc.timesheet.dto.request.RoleCreationRequest;
import com.ncc.timesheet.dto.request.UserCreationRequest;
import com.ncc.timesheet.dto.request.UserUpdateRequest;
import com.ncc.timesheet.dto.response.ApiResponse;
import com.ncc.timesheet.dto.response.RoleDetailsResponse;
import com.ncc.timesheet.dto.response.RoleResponse;
import com.ncc.timesheet.dto.response.UserResponse;
import com.ncc.timesheet.entity.RolePermission;
import com.ncc.timesheet.service.PermissionService;
import com.ncc.timesheet.service.RoleService;
import com.ncc.timesheet.service.UserService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RequestMapping("/roles")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RestController
public class RoleController {
    RoleService roleService;

    @GetMapping
    public ResponseEntity<List<RoleResponse>> getAllRoles() {

        return ResponseEntity.ok(roleService.getAllRoles());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<RoleResponse> createRole(
            @Valid @RequestBody RoleCreationRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(roleService.createRole(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RoleDetailsResponse> getRoleDetails(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                roleService.getRoleDetails(id));
    }
}
