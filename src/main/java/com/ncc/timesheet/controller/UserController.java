package com.ncc.timesheet.controller;

import com.ncc.timesheet.dto.request.UserCreationRequest;
import com.ncc.timesheet.dto.request.UserUpdateRequest;
import com.ncc.timesheet.dto.response.ApiResponse;
import com.ncc.timesheet.dto.response.BrieflyUserResponse;
import com.ncc.timesheet.dto.response.UserResponse;
import com.ncc.timesheet.entity.User;
import com.ncc.timesheet.entity.enums.UserLevel;
import com.ncc.timesheet.repository.projection.UserClosedProjection;
import com.ncc.timesheet.repository.projection.UserOpenProjection;
import com.ncc.timesheet.service.PermissionService;
import com.ncc.timesheet.service.UserService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Slice;
import org.springframework.data.repository.query.Param;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RequestMapping("/users")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RestController
public class UserController {
    UserService userService;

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

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/native-query")
    public ApiResponse<List<UserResponse>> getUsersByNativeQuery(){
        return ApiResponse.<List<UserResponse>>builder()
                .result(userService.getUsersByNativeQuery())
                .build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/customizing-result")
    public ApiResponse<List<BrieflyUserResponse>> getUsersWithCustomizingResult(){
        return ApiResponse.<List<BrieflyUserResponse>>builder()
                .result(userService.getUsersWithCustomizingResult())
                .build();
    }

    // Closed Projections
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/closed-projection")
    public ApiResponse<List<UserClosedProjection>> closedProjections(@RequestParam String fullName){
        return ApiResponse.<List<UserClosedProjection>>builder()
                .result(userService.closedProjections(fullName))
                .build();
    }

    // Open Projections
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/open-projection")
    public ApiResponse<List<UserOpenProjection>> openProjections(@RequestParam UserLevel level){
        return ApiResponse.<List<UserOpenProjection>>builder()
                .result(userService.openProjections(level))
                .build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/sort")
    public ApiResponse<List<UserResponse>> testSorting(@RequestParam UserLevel level){
        return ApiResponse.<List<UserResponse>>builder()
                .result(userService.testSorting(level))
                .build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/pageable")
    public ApiResponse<Page<UserResponse>> testPageable(@RequestParam UserLevel level,
    @RequestParam int page, @RequestParam int size){
        return ApiResponse.<Page<UserResponse>>builder()
                .result(userService.testPageable(level, page, size))
                .build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/slice")
    public ApiResponse<Slice<UserResponse>> testSlice(@RequestParam UserLevel level,
                                                      @RequestParam int page, @RequestParam int size){
        return ApiResponse.<Slice<UserResponse>>builder()
                .result(userService.testSlice(level, page, size))
                .build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/jpql")
    public ApiResponse<Page<UserResponse>> testJPQL(@RequestParam UserLevel level,
                                                        @RequestParam int page, @RequestParam int size){
        return ApiResponse.<Page<UserResponse>>builder()
                .result(userService.testJPQL(level, page, size))
                .build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/pageable-native-query")
    public ApiResponse<Page<UserResponse>> testNativeQuery(@RequestParam UserLevel level,
                                                    @RequestParam int page, @RequestParam int size){
        return ApiResponse.<Page<UserResponse>>builder()
                .result(userService.testNativeQuery(level, page, size))
                .build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/cache-query")
    public ApiResponse<List<UserResponse>> testCachedQuery(@RequestParam UserLevel level){
        return ApiResponse.<List<UserResponse>>builder()
                .result(userService.testCacheQuery(level))
                .build();
    }
}
