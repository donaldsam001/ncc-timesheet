package com.ncc.timesheet.dto.request;

import com.ncc.timesheet.entity.enums.RequestStatus;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AbsenceRequestUpdateRequest {
    @NotNull
    RequestStatus status;
}
