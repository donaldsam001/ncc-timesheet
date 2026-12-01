package com.ncc.timesheet.dto.request;

import lombok.*;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserCreationRequest {
    private String email;
    private String fullName;
    private String password;
}
