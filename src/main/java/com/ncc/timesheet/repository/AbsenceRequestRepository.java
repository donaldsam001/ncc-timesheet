package com.ncc.timesheet.repository;

import com.ncc.timesheet.entity.AbsenceRequest;
import com.ncc.timesheet.entity.enums.AbsenceType;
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
}
