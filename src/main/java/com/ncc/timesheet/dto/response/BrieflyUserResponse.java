package com.ncc.timesheet.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BrieflyUserResponse {
    private Long id;
    private String email;
    private String fullName;
    private List<String> roles;
    LocalDateTime createdAt;

    public BrieflyUserResponse(
            Long id,
            String email,
            String fullName,
            LocalDateTime createdAt,
            String role
    ) {
        this.id = id;
        this.email = email;
        this.fullName = fullName;
        this.createdAt = createdAt;
        this.roles = role == null ? List.of() : List.of(role);
    }
}
