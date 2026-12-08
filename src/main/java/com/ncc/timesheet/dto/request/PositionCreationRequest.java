package com.ncc.timesheet.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PositionCreationRequest {

    @NotBlank
    String code;

    @NotBlank(message = "INVALID_NAME")
    @Size(max = 255, message = "INVALID_NAME")
    String name;

    @NotBlank(message = "INVALID_NAME")
    @Size(max = 255, message = "INVALID_NAME")
    String shortName;
}
