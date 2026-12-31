package com.ncc.timesheet.dto.response;


import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ExternalPostResponse {
    Long userId;
    Long id;
    String title;
    String body;
}
