package com.ncc.timesheet.repository;

import com.ncc.timesheet.entity.WorkingTimeRegistration;
import com.ncc.timesheet.entity.enums.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WorkTimeRepository extends JpaRepository<WorkingTimeRegistration, Long> {
    Optional<WorkingTimeRegistration> findByUser_Id(Long userId);
}
