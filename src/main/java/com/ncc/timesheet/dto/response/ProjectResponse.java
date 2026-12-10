package com.ncc.timesheet.dto.response;

import com.ncc.timesheet.entity.enums.CommonStatus;
import com.ncc.timesheet.entity.enums.ProjectType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProjectResponse {
    Long id;
    String code;
    String name;
    ProjectType projectType;
    Long clientId;
    String clientCode;
    String clientName;
    CommonStatus status;
    LocalDate startDate;
    LocalDate endDate;
    String note;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
