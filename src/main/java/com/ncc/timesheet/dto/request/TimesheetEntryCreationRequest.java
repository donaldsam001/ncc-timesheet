package com.ncc.timesheet.dto.request;

import com.ncc.timesheet.entity.enums.WorkingType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TimesheetEntryCreationRequest {

    @NotNull
    Long projectId;

    @NotNull
    Long taskId;

    @NotBlank
    @Size(max = 500)
    String note;

    @NotNull
    @DecimalMin(value = "0.01")
    BigDecimal workingTime;

    @NotNull
    LocalDate workDate;

    @NotNull
    WorkingType workingType;
}
