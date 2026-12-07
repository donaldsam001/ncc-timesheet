package com.ncc.timesheet.controller;

import com.ncc.timesheet.dto.request.TaskCreationRequest;
import com.ncc.timesheet.dto.request.TaskUpdateRequest;
import com.ncc.timesheet.dto.response.ApiResponse;
import com.ncc.timesheet.dto.response.TaskResponse;
import com.ncc.timesheet.service.TaskService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TaskController {
    TaskService taskService;

    @GetMapping
    @PreAuthorize("hasAnyRole('PROJECT_MANAGER', 'ADMIN')")
    public ApiResponse<List<TaskResponse>> getTasks() {
        return ApiResponse.<List<TaskResponse>>builder().result(taskService.getTasks()).build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROJECT_MANAGER', 'ADMIN')")
    public ApiResponse<TaskResponse> getTask(@PathVariable Long id) {
        return ApiResponse.<TaskResponse>builder().result(taskService.getTask(id)).build();
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PROJECT_MANAGER', 'ADMIN')")
    public ApiResponse<TaskResponse> createTask(@RequestBody @Valid TaskCreationRequest request) {
        return ApiResponse.<TaskResponse>builder().result(taskService.createTask(request)).build();
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROJECT_MANAGER', 'ADMIN')")
    public ApiResponse<TaskResponse> updateTask(@PathVariable Long id,
                                                @RequestBody @Valid TaskUpdateRequest request) {
        return ApiResponse.<TaskResponse>builder().result(taskService.updateTask(id, request)).build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROJECT_MANAGER', 'ADMIN')")
    public ApiResponse<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ApiResponse.<Void>builder().message("Remove task " + id).build();
    }
}
