package com.ncc.timesheet.repository;

import com.ncc.timesheet.entity.AbsenceRequest;
import com.ncc.timesheet.entity.enums.AbsenceType;
import com.ncc.timesheet.entity.enums.RequestStatus;
import com.ncc.timesheet.entity.enums.RequestType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AbsenceRequestRepository extends JpaRepository<AbsenceRequest, Long> {
    List<AbsenceRequest> findAllByUser_IdOrderByAbsenceDateDesc(Long userId);

    boolean existsByAbsenceDateAndAbsenceType(LocalDate absenceDate, AbsenceType absenceType);

    boolean existsByUser_IdAndAbsenceDateAndRequestType(
            Long userId,
            LocalDate absenceDate,
            com.ncc.timesheet.entity.enums.RequestType requestType
    );

    @Query("""
        SELECT a FROM AbsenceRequest a
            WHERE a.absenceDate <= :periodEnd
                AND a.absenceDate >= :periodStart
                    ORDER BY a.absenceDate ASC
    """)
    List<AbsenceRequest> findByPeriod(
            @Param("periodStart") LocalDate periodStart,
            @Param("periodEnd") LocalDate periodEnd
    );

    @Query("""
    SELECT a
    FROM AbsenceRequest a
    JOIN FETCH a.user u
    LEFT JOIN FETCH a.leaveType
    WHERE a.absenceDate >= :startDate
      AND a.absenceDate < :endDateExclusive
      AND (:email IS NULL OR LOWER(u.email) LIKE LOWER(CONCAT('%', :email, '%')))
      AND (:status IS NULL OR a.status = :status)
      AND (:requestType IS NULL OR a.requestType = :requestType)
      AND (:projectId IS NULL OR EXISTS (
              SELECT pm.id
              FROM ProjectMember pm
              WHERE pm.user = u
                AND pm.project.id = :projectId
                AND pm.isActive = true
          )
      )
    ORDER BY a.absenceDate ASC, u.fullName ASC, a.createdAt ASC
""")
    List<AbsenceRequest> findAllForTeamCalendar(
            @Param("startDate") LocalDate startDate,
            @Param("endDateExclusive") LocalDate endDateExclusive,
            @Param("email") String email,
            @Param("status") RequestStatus status,
            @Param("projectId") Long projectId,
            @Param("requestType") RequestType requestType
    );
}
