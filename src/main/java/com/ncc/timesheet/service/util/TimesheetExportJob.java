package com.ncc.timesheet.service.util;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Getter
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TimesheetExportJob {
    final String id = UUID.randomUUID().toString();

    Integer month;
    Integer year;

    public void configure(Integer month, Integer year){
        this.month = month;
        this.year = year;
    }

    public void execute(){
        System.out.println("Export job: " + id +" month"+ month + " year" + year);
    }
}
