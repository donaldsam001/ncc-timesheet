package com.ncc.timesheet.dto.request;

import com.ncc.timesheet.entity.enums.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateRequest {
    private String email;

    private String fullName;

    private Long branchId;

    private Long positionId;

    private BigDecimal salary;

    private CommonStatus status;

    private Long trainerId;

    private UserType userType;

    private UserLevel level;

    private LocalDate startDate;

    private String avatarUrl;
}