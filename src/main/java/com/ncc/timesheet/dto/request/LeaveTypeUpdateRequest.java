package com.ncc.timesheet.dto.request;

import com.ncc.timesheet.entity.enums.CommonStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LeaveTypeUpdateRequest {
    @NotBlank(message = "INVALID_NAME")
    @Size(max = 255, message = "INVALID_NAME")
    String name;

    @NotNull(message = "LEAVE_TYPE_DAYS_INVALID")
    @Min(value = 0, message = "LEAVE_TYPE_DAYS_INVALID")
    Integer daysAllowed;

    @Size(max = 500, message = "INVALID_KEY")
    String description;

    @NotNull(message = "INVALID_KEY")
    CommonStatus status;
}
