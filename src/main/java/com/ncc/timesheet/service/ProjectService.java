package com.ncc.timesheet.service;

import com.ncc.timesheet.dto.request.ProjectCreationRequest;
import com.ncc.timesheet.dto.request.ProjectUpdateRequest;
import com.ncc.timesheet.dto.response.ProjectMemberResponse;
import com.ncc.timesheet.dto.response.ProjectResponse;
import com.ncc.timesheet.dto.response.ProjectTaskResponse;
import com.ncc.timesheet.entity.Client;
import com.ncc.timesheet.entity.Project;
import com.ncc.timesheet.entity.ProjectTask;
import com.ncc.timesheet.entity.ProjectMember;
import com.ncc.timesheet.entity.Task;
import com.ncc.timesheet.entity.enums.CommonStatus;
import com.ncc.timesheet.entity.enums.ErrorCode;
import com.ncc.timesheet.exception.ApplicationException;
import com.ncc.timesheet.mapper.ProjectMapper;
import com.ncc.timesheet.mapper.ProjectMemberMapper;
import com.ncc.timesheet.mapper.ProjectTaskMapper;
import com.ncc.timesheet.repository.ClientRepository;
import com.ncc.timesheet.repository.ProjectRepository;
import com.ncc.timesheet.repository.ProjectTaskRepository;
import com.ncc.timesheet.repository.ProjectMemberRepository;
import com.ncc.timesheet.repository.TaskRepository;
import com.ncc.timesheet.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProjectService {
    ProjectRepository projectRepository;
    ProjectTaskRepository projectTaskRepository;
    ProjectMemberRepository projectMemberRepository;
    TaskRepository taskRepository;
    UserRepository userRepository;
    ClientRepository clientRepository;
    ProjectMapper projectMapper;
    ProjectMemberMapper projectMemberMapper;
    ProjectTaskMapper projectTaskMapper;

    @Transactional(readOnly = true)
    public List<ProjectResponse> listProjects(String customerName, String projectName){
         String customerFilter = validateInput(customerName);
         String projectFilter = validateInput(projectName);

         List<Project> projects = projectRepository.findAllProject(customerFilter, projectFilter);

         return projects.stream()
                 .map(project-> projectMapper.toProjectResponse(project))
                 .toList();
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjects() {
        return projectRepository.findAll().stream().map(projectMapper::toProjectResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse getProject(Long id) {
        return projectMapper.toProjectResponse(findProject(id));
    }

    public ProjectResponse createProject(ProjectCreationRequest request) {
        if (projectRepository.existsByCodeIgnoreCase(request.getCode())) {
            throw new ApplicationException(ErrorCode.PROJECT_EXISTED);
        }

        Project project = projectMapper.toProject(request);
        project.setClient(findClient(request.getClientId()));
        project.setStatus(CommonStatus.ACTIVE);
        project.setCreatedAt(LocalDateTime.now());
        return projectMapper.toProjectResponse(projectRepository.save(project));
    }

    public ProjectResponse updateProject(Long id, ProjectUpdateRequest request) {
        Project project = findProject(id);
        if (request.getCode() != null && !request.getCode().equalsIgnoreCase(project.getCode())
                && projectRepository.existsByCodeIgnoreCase(request.getCode())) {
            throw new ApplicationException(ErrorCode.PROJECT_EXISTED);
        }
        if (request.getCode() != null) project.setCode(request.getCode());
        if (request.getName() != null) project.setName(request.getName());
        if (request.getProjectType() != null) project.setProjectType(request.getProjectType());
        if (request.getClientId() != null) project.setClient(findClient(request.getClientId()));
        if (request.getStatus() != null) project.setStatus(request.getStatus());
        if (request.getStartDate() != null) project.setStartDate(request.getStartDate());
        if (request.getEndDate() != null) project.setEndDate(request.getEndDate());
        if (request.getNote() != null) project.setNote(request.getNote());
        if (project.getStartDate() != null && project.getEndDate() != null
                && project.getEndDate().isBefore(project.getStartDate())) {
            throw new IllegalArgumentException("End date must be on or after start date");
        }
        project.setUpdatedAt(LocalDateTime.now());
        return projectMapper.toProjectResponse(projectRepository.save(project));
    }

    public void deleteProject(Long id) {
        Project project = findProject(id);
        project.setStatus(CommonStatus.INACTIVE);
        project.setUpdatedAt(LocalDateTime.now());
        projectRepository.save(project);
    }

    @Transactional(readOnly = true)
    public List<ProjectTaskResponse> getProjectTasks(Long projectId) {
        findProject(projectId);
        return projectTaskRepository.findAllByProjectId(projectId).stream()
                .map(projectTask -> projectTaskMapper.toProjectTaskResponse(projectTask))
                .toList();
    }

    @Transactional
    public List<ProjectTaskResponse> assignTasks(Long projectId, List<Long> taskIds) {
        Project project = findProject(projectId);
        if (taskIds.stream().distinct().count() != taskIds.size()) {
            throw new ApplicationException(ErrorCode.PROJECT_TASK_EXISTED);
        }
        Set<ProjectTask> projectTasks = new HashSet<>();
        for (Long id : taskIds) {
            Task task = findTask(id);
            if (projectTaskRepository.existsByProjectIdAndTaskId(projectId, id)) {
                throw new ApplicationException(ErrorCode.PROJECT_TASK_EXISTED);
            }
            ProjectTask projectTask = ProjectTask.builder()
                    .project(project)
                    .task(task)
                    .isDefault(false)
                    .build();
            projectTasks.add(projectTask);
        }

        return projectTaskRepository.saveAll(projectTasks).stream()
                .map(projectTask -> projectTaskMapper.toProjectTaskResponse(projectTask))
                .toList();
    }

    @Transactional
    public ProjectTaskResponse assignTask(Long projectId, Long taskId) {
        Project project = findProject(projectId);
        Task task = findTask(taskId);
        if (projectTaskRepository.existsByProjectIdAndTaskId(projectId, taskId)) {
            throw new ApplicationException(ErrorCode.PROJECT_TASK_EXISTED);
        }
        ProjectTask projectTask = ProjectTask.builder()
                .project(project)
                .task(task)
                .isDefault(false)
                .build();
        return projectTaskMapper.toProjectTaskResponse(projectTaskRepository.save(projectTask));
    }

    @Transactional
    public void unassignTask(Long projectId, Long taskId) {
        findProject(projectId);
        ProjectTask projectTask = projectTaskRepository.findByProjectIdAndTaskId(projectId, taskId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.PROJECT_TASK_NOT_FOUND));
        projectTaskRepository.delete(projectTask);
    }

    @Transactional(readOnly = true)
    public List<ProjectMemberResponse> getProjectMembers(Long projectId) {
        findProject(projectId);
        return projectMemberRepository.findAllByProjectId(projectId).stream()
                .map(projectMemberMapper::toProjectMemberResponse)
                .toList();
    }

    @Transactional
    public List<ProjectMemberResponse> assignMembers(Long projectId, List<Long> userIds) {
        Project project = findProject(projectId);
        if (userIds.stream().distinct().count() != userIds.size()) {
            throw new ApplicationException(ErrorCode.PROJECT_MEMBER_EXISTED);
        }

        List<ProjectMember> members = new ArrayList<>();
        for (Long userId : userIds) {
            if (projectMemberRepository.existsByProjectIdAndUserId(projectId, userId)) {
                throw new ApplicationException(ErrorCode.PROJECT_MEMBER_EXISTED);
            }
            members.add(ProjectMember.builder()
                    .project(project)
                    .user(userRepository.findById(userId)
                            .orElseThrow(() -> new ApplicationException(ErrorCode.USER_NOT_EXISTED)))
                    .isActive(true)
                    .build());
        }

        return projectMemberRepository.saveAll(members).stream()
                .map(projectMemberMapper::toProjectMemberResponse)
                .toList();
    }

    private String validateInput(String input){
        if (input == null || input.isBlank()){
            return null;
        } else {
            return input.trim();
        }
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorCode.PROJECT_NOT_FOUND));
    }

    private Client findClient(Long id) {
        if (id == null) return null;
        return clientRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorCode.CLIENT_NOT_FOUND));
    }

    private Task findTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorCode.TASK_NOT_FOUND));
    }
}
