package com.ncc.timesheet.repository;

import com.ncc.timesheet.entity.PublicHoliday;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PublicHolidayRepository extends JpaRepository<PublicHoliday, Long> {
    boolean existsByHolidayDate(LocalDate holidayDate);

    boolean existsByHolidayDateAndIdNot(LocalDate holidayDate, Long id);

    @Query("""
    SELECT p FROM PublicHoliday p
        WHERE p.holidayDate <= :periodEnd
        AND COALESCE(p.endDate, p.holidayDate) >= :periodStart
        ORDER BY p.holidayDate ASC
    """)
    List<PublicHoliday> findByPeriod(
            @Param("periodStart") LocalDate periodStart,
            @Param("periodEnd") LocalDate periodEnd
    );
}
