package com.ncc.timesheet.service.util;

import com.ncc.timesheet.entity.enums.ErrorCode;
import com.ncc.timesheet.exception.ApplicationException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ValidateInputService {

    public String validateStringInput(String input){
        if (input == null || input.isBlank()){
            return null;
        } else {
            return input.trim();
        }
    }

    public LocalDate validateDates(LocalDate date) {
        if (LocalDate.now().isAfter(date)) {
            throw new ApplicationException(ErrorCode.ABSENCE_REQUEST_INVALID_DATES);
        } else{
            return date;
        }
    }
}
