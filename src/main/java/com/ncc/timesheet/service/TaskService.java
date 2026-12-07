package com.ncc.timesheet.service;

import com.ncc.timesheet.dto.request.TaskCreationRequest;
import com.ncc.timesheet.dto.request.TaskUpdateRequest;
import com.ncc.timesheet.dto.response.TaskResponse;
import com.ncc.timesheet.entity.Task;
import com.ncc.timesheet.entity.enums.CommonStatus;
import com.ncc.timesheet.entity.enums.ErrorCode;
import com.ncc.timesheet.exception.ApplicationException;
import com.ncc.timesheet.mapper.TaskMapper;
import com.ncc.timesheet.repository.TaskRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TaskService {
    TaskRepository taskRepository;
    TaskMapper taskMapper;

    @Transactional(readOnly = true)
    public List<TaskResponse> getTasks() {
        return taskRepository.findAll().stream().map(taskMapper::toTaskResponse).toList();
    }

    @Transactional(readOnly = true)
    public TaskResponse getTask(Long id) {
        return taskMapper.toTaskResponse(findTask(id));
    }

    public TaskResponse createTask(TaskCreationRequest request) {
        if (taskRepository.existsByNameIgnoreCase(request.getName())) {
            throw new ApplicationException(ErrorCode.TASK_EXISTED);
        }
        Task task = taskMapper.toTask(request);
        task.setStatus(CommonStatus.ACTIVE);
        task.setCreatedAt(LocalDateTime.now());

        return taskMapper.toTaskResponse(taskRepository.save(task));
    }

    public TaskResponse updateTask(Long id, TaskUpdateRequest request) {
        Task task = findTask(id);
        if (request.getName() != null && !request.getName().equalsIgnoreCase(task.getName())
                && taskRepository.existsByNameIgnoreCase(request.getName())) {
            throw new ApplicationException(ErrorCode.TASK_EXISTED);
        }
        if (request.getName() != null) task.setName(request.getName());
        if (request.getDescription() != null) task.setDescription(request.getDescription());
        if (request.getStatus() != null) task.setStatus(request.getStatus());
        task.setUpdatedAt(LocalDateTime.now());

        return taskMapper.toTaskResponse(taskRepository.save(task));
    }

    public void deleteTask(Long id) {
        Task task = findTask(id);
        if (task.getStatus() != CommonStatus.INACTIVE) {
            throw new RuntimeException("Task must be deactivated before delete.");
        }
        taskRepository.delete(task);

        taskRepository.save(task);
        log.info("Delete task {}", task.getName());
    }

    private Task findTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorCode.TASK_NOT_FOUND));
    }
}
