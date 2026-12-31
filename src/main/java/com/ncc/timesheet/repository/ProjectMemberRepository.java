package com.ncc.timesheet.repository;

import com.ncc.timesheet.entity.ProjectMember;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {
    boolean existsByProjectIdAndUserId(Long projectId, Long userId);
    Optional<ProjectMember> findByProjectIdAndUserId(Long projectId, Long userId);
    List<ProjectMember> findAllByProjectId(Long projectId);

    @EntityGraph(attributePaths = {"project"})
    List<ProjectMember> findAllByUser_IdInAndIsActiveTrue(Collection<Long> userIds);

    @EntityGraph(attributePaths = {"project"})
    List<ProjectMember> findAllByUser_IdInAndProject_IdAndIsActiveTrue(
            Collection<Long> userIds,
            Long projectId
    );
}
