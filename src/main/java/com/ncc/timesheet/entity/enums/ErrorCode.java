package com.ncc.timesheet.entity.enums;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(404, "Uncategorized error", HttpStatus.BAD_REQUEST),
    UNAUTHENTICATED(402, "Unauthenticated", HttpStatus.UNAUTHORIZED),

    INVALID_TOKEN(403, "Invalid token.", HttpStatus.BAD_REQUEST),
    INVALID_KEY(401, "Invalid massage key.", HttpStatus.BAD_REQUEST),
    USERNAME_INVALID(1044, "Username must have {min} -> 20 characters.", HttpStatus.BAD_REQUEST),
    PASSWORD_INVALID(1045, "Password must be at least 8 characters, contain A-z, !@#...", HttpStatus.BAD_REQUEST),
    INVALID_NAME(1061, "Just use A-> z characters.", HttpStatus.BAD_REQUEST),
    INVALID_EMAIL(1062, "Email must include @, and size <= 40.", HttpStatus.BAD_REQUEST),
    INVALID_PHONE(1063, "Phone numbers must have {min} -> 11 numbers.", HttpStatus.BAD_REQUEST);

    private final int code;
    private final String description;
    private final HttpStatus status;
    ErrorCode (int code, String description, HttpStatus status){
        this.code = code;
        this.description = description;
        this.status = status;
    }


}
