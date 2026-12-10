package com.ncc.timesheet.dto.request;

import com.ncc.timesheet.entity.enums.ProjectType;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProjectCreationRequest {
    @NotBlank
    @Size(max = 50)
    String code;

    @NotBlank
    @Size(max = 150)
    String name;

    ProjectType projectType;
    Long clientId;
    LocalDate startDate;
    LocalDate endDate;

    @Size(max = 4000)
    String note;

    @AssertTrue(message = "End date must be on or after start date")
    public boolean isDateRangeValid() {
        return startDate == null || endDate == null || !endDate.isBefore(startDate);
    }
}
