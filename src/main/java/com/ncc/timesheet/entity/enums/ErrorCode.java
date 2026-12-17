package com.ncc.timesheet.entity.enums;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(4000, "Uncategorized error", HttpStatus.BAD_REQUEST),
    UNAUTHENTICATED(4001, "Unauthenticated", HttpStatus.UNAUTHORIZED),

    INVALID_PROJECT(4447, "Invalid project.", HttpStatus.BAD_REQUEST),
    INVALID_WORKING_HOURS(4446, "Invalid working hours.", HttpStatus.BAD_REQUEST),
    INVALID_DATE(4445, "Invalid date.", HttpStatus.BAD_REQUEST),
    INVALID_STATUS(4444, "Invalid status.", HttpStatus.BAD_REQUEST),
    INVALID_TOKEN(4002, "Invalid token.", HttpStatus.FORBIDDEN),
    INVALID_KEY(4003, "Invalid massage key.", HttpStatus.BAD_REQUEST),
    USERNAME_INVALID(4004, "Username must have {min} -> 20 characters.", HttpStatus.BAD_REQUEST),
    PASSWORD_INVALID(4005, "Password must be at least 8 characters, contain A-z, !@#...", HttpStatus.BAD_REQUEST),
    INVALID_NAME(4006, "Name must contain only letters and space.", HttpStatus.BAD_REQUEST),
    INVALID_EMAIL(4007, "Email must include @, and size <= 40.", HttpStatus.BAD_REQUEST),
    INVALID_PHONE(4008, "Phone numbers must have {min} -> 11 numbers.", HttpStatus.BAD_REQUEST),
    USER_NOT_EXISTED(4009, "User is not existed.", HttpStatus.NOT_FOUND),
    USER_EXISTED(40011, "User already exists.", HttpStatus.BAD_REQUEST),
    USER_IS_INACTIVE(4010, "User is inactive.", HttpStatus.BAD_REQUEST),
    INVALID_ROLE(4012, "This role is invalid.", HttpStatus.FORBIDDEN),
    PERMISSION_EXISTED(4013, "This permission is existed", HttpStatus.BAD_REQUEST),
    PERMISSION_NOT_FOUND(4014, "This permission is not existed", HttpStatus.NOT_FOUND),
    PERMISSION_HAS_CHILDREN(4014, "This permission has children", HttpStatus.BAD_REQUEST),
    PERMISSION_INVALID_PARENT(4015, "Invalid parent", HttpStatus.BAD_REQUEST),
    ROLE_EXISTED(4016, "This role already exists", HttpStatus.BAD_REQUEST),
    ROLE_NOT_FOUND(4017, "This role does not exist", HttpStatus.NOT_FOUND),
    CLIENT_EXISTED(4018, "Client already exists", HttpStatus.BAD_REQUEST),
    CLIENT_NOT_FOUND(4019, "Client does not exist", HttpStatus.NOT_FOUND),
    TASK_EXISTED(4020, "Task already exists", HttpStatus.BAD_REQUEST),
    TASK_NOT_FOUND(4021, "Task does not exist", HttpStatus.NOT_FOUND),
    LEAVE_TYPE_EXISTED(4022, "Leave type already exists", HttpStatus.BAD_REQUEST),
    LEAVE_TYPE_NOT_FOUND(4023, "Leave type does not exist", HttpStatus.NOT_FOUND),
    BRANCH_EXISTED(4024, "Branch already exists", HttpStatus.BAD_REQUEST),
    BRANCH_NOT_FOUND(4025, "Branch does not exist", HttpStatus.NOT_FOUND),
    POSITION_EXISTED(4026, "Position already exists", HttpStatus.BAD_REQUEST),
    POSITION_NOT_FOUND(4027, "Position type does not exist", HttpStatus.NOT_FOUND),
    PUBLIC_HOLIDAY_EXISTED(4028, "Public holiday already exists", HttpStatus.BAD_REQUEST),
    PUBLIC_HOLIDAY_NOT_FOUND(4029, "Public holiday does not exist", HttpStatus.NOT_FOUND),
    PROJECT_EXISTED(4030, "Project already exists", HttpStatus.BAD_REQUEST),
    PROJECT_NOT_FOUND(4031, "Project does not exist", HttpStatus.NOT_FOUND),
    PROJECT_TASK_EXISTED(4032, "Task is already assigned to this project", HttpStatus.BAD_REQUEST),
    PROJECT_TASK_NOT_FOUND(4033, "Task assignment does not exist", HttpStatus.NOT_FOUND),
    PROJECT_MEMBER_EXISTED(4034, "Member is already assigned to this project", HttpStatus.BAD_REQUEST),
    TIMESHEET_ENTRY_NOT_FOUND(4035, "Timesheet entry does not exist", HttpStatus.NOT_FOUND),
    TIMESHEET_ENTRY_NOT_EDITABLE(4036, "Only draft timesheet entries can be changed", HttpStatus.BAD_REQUEST),
    TIMESHEET_SUBMISSION_INVALID(4037, "Timesheets contain missing or invalid required fields", HttpStatus.BAD_REQUEST),

    ABSENCE_REQUEST_NOT_FOUND(4038, "Absence request does not exist", HttpStatus.NOT_FOUND),
    ABSENCE_REQUEST_NOT_EDITABLE(4039, "Only pending absence requests can be changed", HttpStatus.BAD_REQUEST),
    ABSENCE_REQUEST_INVALID_DATES(4040, "The absence request date is invalid", HttpStatus.BAD_REQUEST),
    WORKING_TIME_REGISTRATION_EXISTED(4040, "The working time is existed", HttpStatus.BAD_REQUEST),
    WORKING_TIME_REGISTRATION_NOT_FOUND(4040, "The working time is not found", HttpStatus.NOT_FOUND),
    WORKING_TIME_REGISTRATION_INVALID(4040, "The working time is invalid", HttpStatus.BAD_REQUEST),
    ;

    private final int code;
    private final String description;
    private final HttpStatus status;
    ErrorCode (int code, String description, HttpStatus status){
        this.code = code;
        this.description = description;
        this.status = status;
    }


}
