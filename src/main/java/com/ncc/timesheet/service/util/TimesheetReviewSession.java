package com.ncc.timesheet.service.util;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

@Data
@Component
@SessionScope
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TimesheetReviewSession {
    String projectName;
    String branchName;
    String status;

    public void updateFilter( String projectName, String branchName, String status){
        this.projectName = projectName;
        this.branchName = branchName;
        this.status = status;
    }


}
