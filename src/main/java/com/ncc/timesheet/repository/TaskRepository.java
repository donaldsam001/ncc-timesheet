package com.ncc.timesheet.repository;

import com.ncc.timesheet.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    boolean existsByNameIgnoreCase(String name);
}
