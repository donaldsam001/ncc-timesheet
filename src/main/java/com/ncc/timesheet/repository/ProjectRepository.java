package com.ncc.timesheet.repository;

import com.ncc.timesheet.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    boolean existsByCodeIgnoreCase(String code);
}
