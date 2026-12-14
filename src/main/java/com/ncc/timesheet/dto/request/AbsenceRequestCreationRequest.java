package com.ncc.timesheet.dto.request;

import com.ncc.timesheet.entity.enums.AbsenceType;
import com.ncc.timesheet.entity.enums.RequestType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AbsenceRequestCreationRequest {
    Long leaveTypeId;

    @NotNull
    RequestType requestType;

    @NotNull
    AbsenceType absenceType;

    @NotNull
    LocalDate absenceDate;

    @Size(max = 2000)
    String reason;
}
