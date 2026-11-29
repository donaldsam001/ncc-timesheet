package com.ncc.timesheet.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.math.BigDecimal;

@Entity
@Table(name = "leave_types")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @SuperBuilder
public class LeaveType extends BaseEntity {
    @Column(nullable = false, unique = true, length = 120)
    private String name;

    @Column(name = "days_allowed", precision = 5, scale = 2)
    private BigDecimal daysAllowed;

    @Column(length = 255)
    private String description;
}