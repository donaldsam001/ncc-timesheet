package com.ncc.timesheet.repository;

import com.ncc.timesheet.entity.Branch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BranchRepository extends JpaRepository<Branch, Long> {
    Optional<Branch> findByDisplayName(String displayName);
    boolean existsByDisplayName(String name);
}
