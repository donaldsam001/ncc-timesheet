package com.ncc.timesheet.repository;

import com.ncc.timesheet.entity.AbsenceRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AbsenceRequestRepository extends JpaRepository<AbsenceRequest, Long> {
    List<AbsenceRequest> findAllByUser_IdOrderByAbsenceDateDesc(Long userId);
}
