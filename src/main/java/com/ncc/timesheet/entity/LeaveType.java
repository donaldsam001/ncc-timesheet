package com.ncc.timesheet.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import com.ncc.timesheet.entity.enums.CommonStatus;

@Entity
@Table(name = "leave_types")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @SuperBuilder
public class LeaveType extends BaseEntity {
    @Column(nullable = false, unique = true, length = 255)
    private String name;

    @Column(name = "days_allowed", nullable = false)
    private Integer daysAllowed;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private CommonStatus status = CommonStatus.ACTIVE;
}
