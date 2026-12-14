package com.ncc.timesheet.dto.request;

import com.ncc.timesheet.entity.enums.RequestStatus;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UpdateWorkTimeRegistrationRequest {
    @NotNull
    RequestStatus status;
}
