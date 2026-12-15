package com.ncc.timesheet.dto.response;


import com.ncc.timesheet.entity.enums.AbsenceType;
import com.ncc.timesheet.entity.enums.RequestType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AbsenceRequestResponse {
    String fullName;
    List<String> projectName;
    RequestType requestType;
    AbsenceType offType;
    LocalDateTime createdAt;
    LocalDateTime lastModifiedAt;
}
