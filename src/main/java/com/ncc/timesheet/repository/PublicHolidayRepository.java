package com.ncc.timesheet.repository;

import com.ncc.timesheet.entity.PublicHoliday;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface PublicHolidayRepository extends JpaRepository<PublicHoliday, Long> {
    boolean existsByHolidayDate(LocalDate holidayDate);

    boolean existsByHolidayDateAndIdNot(LocalDate holidayDate, Long id);
}
