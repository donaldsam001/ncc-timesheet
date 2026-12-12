package com.ncc.timesheet.dto.response;

import com.ncc.timesheet.entity.enums.AbsenceType;
import com.ncc.timesheet.entity.enums.RequestStatus;
import com.ncc.timesheet.entity.enums.RequestType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LeaveRequestResponse {
    Long id;
    Long userId;
    String userEmail;
    String leaveTypeName;
    RequestType requestType;
    AbsenceType absenceType;
    LocalDate absenceDate;
    String reason;
    RequestStatus status;
    Long approvedById;
    LocalDateTime approvedAt;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
