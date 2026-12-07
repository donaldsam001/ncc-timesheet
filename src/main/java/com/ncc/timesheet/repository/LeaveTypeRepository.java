package com.ncc.timesheet.repository;

import com.ncc.timesheet.entity.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface LeaveTypeRepository extends JpaRepository<LeaveType, Long> {
    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    Optional<LeaveType> findByIdAndStatus(Long id, com.ncc.timesheet.entity.enums.CommonStatus status);
}
