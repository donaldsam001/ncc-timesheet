package com.ncc.timesheet.exception;

import com.ncc.timesheet.entity.enums.ErrorCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApplicationException extends RuntimeException{
    private ErrorCode errorCode;

    public ApplicationException (ErrorCode errorCode) {
        this.errorCode = errorCode;
    }
}
