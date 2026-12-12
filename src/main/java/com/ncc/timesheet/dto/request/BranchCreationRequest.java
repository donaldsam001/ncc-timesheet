package com.ncc.timesheet.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BranchCreationRequest {
    @NotBlank
    @Size(min = 5, max= 20)
    private String code;

    @Pattern(regexp = "^\\p{L}+(?:\\s+\\p{L}+)*$", message = "INVALID_NAME")
    private String name;

    @Pattern(regexp = "^\\p{L}+(?:\\s+\\p{L}+)*$", message = "INVALID_NAME")
    private String displayName;


    private LocalTime morningStart;

    private LocalTime morningEnd;

    private LocalTime afternoonStart;

    private LocalTime afternoonEnd;
}
