package com.ncc.timesheet.repository;

import com.ncc.timesheet.entity.TimesheetEntry;
import com.ncc.timesheet.entity.enums.TimesheetStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TimesheetEntryRepository extends JpaRepository<TimesheetEntry, Long> {
    List<TimesheetEntry> findAllByUser_Id(Long userId);

    List<TimesheetEntry> findAllByUser_IdAndStatus(Long userId, TimesheetStatus status);
}
