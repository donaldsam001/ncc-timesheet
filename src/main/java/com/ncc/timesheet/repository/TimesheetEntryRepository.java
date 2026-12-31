package com.ncc.timesheet.repository;

import com.ncc.timesheet.entity.TimesheetEntry;
import com.ncc.timesheet.entity.enums.TimesheetStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TimesheetEntryRepository extends JpaRepository<TimesheetEntry, Long> {
    List<TimesheetEntry> findAllByUser_Id(Long userId);

    List<TimesheetEntry> findAllByUser_IdAndStatus(Long userId, TimesheetStatus status);

    boolean existsByUser_IdAndProject_IdAndTask_IdAndWorkDate(
            Long userId, Long projectId, Long taskId, LocalDate workDate);

    // MANUAL CUSTOM QUERY
    @Query("""
    SELECT te
    FROM TimesheetEntry te
    LEFT JOIN FETCH te.user u
    LEFT JOIN FETCH te.project p
    LEFT JOIN FETCH te.task t
    WHERE (:projectName IS NULL OR LOWER(p.name) = :projectName)
      AND (:userName IS NULL OR LOWER(u.fullName) = :userName)
      AND (:taskName IS NULL OR LOWER(t.name) LIKE LOWER(CONCAT('%', :taskName, '%')))
      AND (:date IS NULL OR te.workDate = :date)
    """)
    List<TimesheetEntry> findAllTimesheet(
            @Param("projectName") String projectName, @Param("userName") String userName,
            @Param("date") LocalDate date, @Param("taskName") String taskName);

    @Query("""
    SELECT te
    FROM TimesheetEntry te
    JOIN FETCH te.user u
    JOIN FETCH te.project p
    JOIN FETCH te.task t
    LEFT JOIN FETCH u.branch b
    WHERE (:branchId IS NULL OR b.id = :branchId) 
      AND (:projectName IS NULL OR LOWER(p.name) = LOWER(:projectName))
      AND (:userName IS NULL OR LOWER(u.fullName) = LOWER(:userName))
      AND (:taskName IS NULL OR LOWER(t.name) LIKE LOWER(CONCAT('%', :taskName, '%')))
      AND (:date IS NULL OR te.workDate = :date)
      AND (:fromDate IS NULL OR te.workDate >= :fromDate)
      AND (:toDate IS NULL OR te.workDate <= :toDate)
      AND (:status IS NULL OR te.status = :status)
    ORDER BY te.workDate DESC, te.id DESC
    """)
    List<TimesheetEntry> findForReview(
            @Param("branchId") Long branchId,
            @Param("projectName") String projectName,
            @Param("userName") String userName,
            @Param("date") LocalDate date,
            @Param("taskName") String taskName,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            @Param("status") TimesheetStatus status
    );
}
