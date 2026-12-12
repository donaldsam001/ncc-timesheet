package com.ncc.timesheet.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ClientResponse {
    Long id;
    String code;
    String name;
    String address;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}