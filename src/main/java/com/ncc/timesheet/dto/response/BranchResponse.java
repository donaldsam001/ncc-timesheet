package com.ncc.timesheet.dto.response;

import com.ncc.timesheet.entity.enums.CommonStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BranchResponse {
    private String code;

    private String name;

    private String displayName;

    private LocalTime morningStart;

    private LocalTime morningEnd;

    private LocalTime afternoonStart;

    private LocalTime afternoonEnd;

    private CommonStatus status;
}
