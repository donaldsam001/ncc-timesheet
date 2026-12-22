package com.ncc.timesheet.controller;

import com.ncc.timesheet.dto.request.UserCreationRequest;
import com.ncc.timesheet.dto.request.UserUpdateRequest;
import com.ncc.timesheet.dto.response.ApiResponse;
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
@RequestMapping("/users")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RestController
public class UserController {
    UserService userService;
    PermissionService permissionService;

    @GetMapping("/profile")
    public String getProfile(
            @RequestHeader(value = "X-Request-Id", required = false) String requestId
    ){
        return "Request ID: " + requestId;
    }

    @PostMapping()
    public ApiResponse<UserResponse> createUser(@RequestBody @Valid UserCreationRequest request){
        return ApiResponse.<UserResponse>builder()
                .result(userService.createUser(request))
                .build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping()
    public ApiResponse<List<UserResponse>> getUsers(){
        return ApiResponse.<List<UserResponse>>builder()
                .result(userService.getUsers())
                .build();
    }

    @PatchMapping("/{id}")
    public ApiResponse<UserResponse> updateUser(@PathVariable Long id, @RequestBody @Valid UserUpdateRequest request){
        return ApiResponse.<UserResponse>builder()
                .result(userService.updateUser(id, request))
                .build();
    }

//    @PreAuthorize("hasAuthority('Admin.Users.Delete')")
    @PreAuthorize("@permissionService.hasPermission(authentication, 'Admin.Users.Delete')")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> disableUser(@PathVariable Long id){
        userService.disableUser(id);
        return ApiResponse.<Void>builder()
                .message("Delete user "+ id)
                .build();
    }
}
