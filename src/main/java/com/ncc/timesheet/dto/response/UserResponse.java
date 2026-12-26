package com.ncc.timesheet.dto.response;

import com.ncc.timesheet.entity.enums.CommonStatus;
import com.ncc.timesheet.entity.enums.UserLevel;
import com.ncc.timesheet.entity.enums.UserType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String email;
    private String fullName;
    private CommonStatus status;

    private Long branchId;

    private Long positionId;

    private Long trainerId;

    private UserType userType;

    private UserLevel level;

    private LocalDate startDate;

    private BigDecimal leaveDays;

    private String avatarUrl;

    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
