package com.ncc.timesheet.dto.response;

import com.ncc.timesheet.entity.enums.CommonStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PositionResponse {
    Long id;
    String code;
    String name;
    String shortName;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
