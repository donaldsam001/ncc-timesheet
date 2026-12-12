package com.ncc.timesheet.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.time.LocalDate;

@Entity
@Table(name = "public_holidays")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @SuperBuilder
public class PublicHoliday extends BaseEntity {
    @Column(name = "holiday_date", nullable = false)
    private LocalDate holidayDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(length = 255)
    private String note;
}