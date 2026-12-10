package com.ncc.timesheet.dto.request;

import com.ncc.timesheet.entity.enums.WorkingType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TimesheetEntryUpdateRequest {
    Long projectId;

    Long taskId;

    @Size(max = 500)
    String note;

    @DecimalMin(value = "0.01")
    BigDecimal workingTime;

    LocalDate workDate;

    WorkingType workingType;
}
