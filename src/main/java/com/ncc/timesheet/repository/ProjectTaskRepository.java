package com.ncc.timesheet.repository;

import com.ncc.timesheet.entity.ProjectTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectTaskRepository extends JpaRepository<ProjectTask, Long> {
    boolean existsByProjectIdAndTaskId(Long projectId, Long taskId);

    List<ProjectTask> findAllByProjectId(Long projectId);

    Optional<ProjectTask> findByProjectIdAndTaskId(Long projectId, Long taskId);
}
