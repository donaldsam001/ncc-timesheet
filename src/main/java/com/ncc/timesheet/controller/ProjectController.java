package com.ncc.timesheet.controller;

import com.ncc.timesheet.dto.request.ProjectCreationRequest;
import com.ncc.timesheet.dto.request.TaskAssignmentRequest;
import com.ncc.timesheet.dto.request.MemberAssignmentRequest;
import com.ncc.timesheet.dto.request.ProjectUpdateRequest;
import com.ncc.timesheet.dto.response.ApiResponse;
import com.ncc.timesheet.dto.response.ProjectResponse;
import com.ncc.timesheet.dto.response.ProjectTaskResponse;
import com.ncc.timesheet.dto.response.ProjectMemberResponse;
import com.ncc.timesheet.service.ProjectService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.repository.query.Param;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProjectController {
    ProjectService projectService;

    @GetMapping
    public ApiResponse<List<ProjectResponse>> listProjects(
            @RequestParam(required = false) String customerName,
            @RequestParam(required = false) String projectName
    ) {
        return ApiResponse.<List<ProjectResponse>>builder().result(projectService.listProjects(customerName, projectName)).build();
    }

//    @GetMapping
////    @PreAuthorize("hasAnyRole('PROJECT_MANAGER', 'ADMIN')")
//    public ApiResponse<List<ProjectResponse>> getProjects() {
//        return ApiResponse.<List<ProjectResponse>>builder().result(projectService.getProjects()).build();
//    }

    @GetMapping("/{id}")
//    @PreAuthorize("hasAnyRole('PROJECT_MANAGER', 'ADMIN')")
    public ApiResponse<ProjectResponse> getProject(@PathVariable Long id) {
        return ApiResponse.<ProjectResponse>builder().result(projectService.getProject(id)).build();
    }

    @PostMapping
//    @PreAuthorize("hasAnyRole('PROJECT_MANAGER', 'ADMIN')")
    public ApiResponse<ProjectResponse> createProject(@RequestBody @Valid ProjectCreationRequest request) {
        return ApiResponse.<ProjectResponse>builder().result(projectService.createProject(request)).build();
    }

    @PatchMapping("/{id}")
//    @PreAuthorize("hasAnyRole('PROJECT_MANAGER', 'ADMIN')")
    public ApiResponse<ProjectResponse> updateProject(@PathVariable Long id,
                                                       @RequestBody @Valid ProjectUpdateRequest request) {
        return ApiResponse.<ProjectResponse>builder().result(projectService.updateProject(id, request)).build();
    }

    @DeleteMapping("/{id}")
//    @PreAuthorize("hasAnyRole('PROJECT_MANAGER', 'ADMIN')")
    public ApiResponse<Void> deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return ApiResponse.<Void>builder().message("Remove project " + id).build();
    }

    @GetMapping("/{projectId}/tasks")
//    @PreAuthorize("hasAnyRole('PROJECT_MANAGER', 'ADMIN')")
    public ApiResponse<List<ProjectTaskResponse>> getProjectTasks(@PathVariable Long projectId) {
        return ApiResponse.<List<ProjectTaskResponse>>builder()
                .result(projectService.getProjectTasks(projectId)).build();
    }

    @PostMapping("/{projectId}/tasks")
//    @PreAuthorize("hasAnyRole('PROJECT_MANAGER', 'ADMIN')")
    public ApiResponse<List<ProjectTaskResponse>> assignTasks(
            @PathVariable Long projectId,
            @RequestBody @Valid TaskAssignmentRequest request) {
        return ApiResponse.<List<ProjectTaskResponse>>builder()
                .result(projectService.assignTasks(projectId, request.getTaskIds())).build();
    }

    @PostMapping("/{projectId}/tasks/{taskId}")
//    @PreAuthorize("hasAnyRole('PROJECT_MANAGER', 'ADMIN')")
    public ApiResponse<ProjectTaskResponse> assignTask(@PathVariable Long projectId,
                                                       @PathVariable Long taskId) {
        return ApiResponse.<ProjectTaskResponse>builder()
                .result(projectService.assignTask(projectId, taskId)).build();
    }

    @DeleteMapping("/{projectId}/tasks/{taskId}")
//    @PreAuthorize("hasAnyRole('PROJECT_MANAGER', 'ADMIN')")
    public ApiResponse<Void> unassignTask(@PathVariable Long projectId,
                                           @PathVariable Long taskId) {
        projectService.unassignTask(projectId, taskId);
        return ApiResponse.<Void>builder().message("Unassign task " + taskId).build();
    }

    @GetMapping("/{projectId}/members")
//    @PreAuthorize("hasAnyRole('PROJECT_MANAGER', 'ADMIN')")
    public ApiResponse<List<ProjectMemberResponse>> getProjectMembers(@PathVariable Long projectId) {
        return ApiResponse.<List<ProjectMemberResponse>>builder()
                .result(projectService.getProjectMembers(projectId)).build();
    }

    @PostMapping("/{projectId}/members")
//    @PreAuthorize("hasAnyRole('PROJECT_MANAGER', 'ADMIN')")
    public ApiResponse<List<ProjectMemberResponse>> assignMembers(
            @PathVariable Long projectId,
            @RequestBody @Valid MemberAssignmentRequest request) {
        return ApiResponse.<List<ProjectMemberResponse>>builder()
                .result(projectService.assignMembers(projectId, request.getUserIds())).build();
    }
}
