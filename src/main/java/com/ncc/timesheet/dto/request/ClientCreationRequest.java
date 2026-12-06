package com.ncc.timesheet.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ClientCreationRequest {
    @Size(min=6, max= 10, message = "Client code must be at least 6 characters")
    String code;

    @Pattern(regexp = "^[A-Za-z]+$", message = "Last name must contain only letters")
    String name;

    @Size(min=2, message = "Client code must be at least 2 characters")
    String address;
}
