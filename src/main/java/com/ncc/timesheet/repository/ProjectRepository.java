package com.ncc.timesheet.repository;

import com.ncc.timesheet.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    boolean existsByCodeIgnoreCase(String code);

    Optional<Project> findByCodeIgnoreCase(String code);

    @Query("""
    SELECT p FROM Project p
    LEFT JOIN FETCH p.client c
    WHERE (:customerName IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', :customerName, '%')))
    AND (:projectName IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :projectName, '%')))
    ORDER BY c.name ASC, p.createdAt ASC
    """)
    List<Project> findAllProject(@Param("customerName") String customerName,
                                 @Param("projectName") String projectName);
}
