package com.ncc.timesheet.service;

import com.ncc.timesheet.service.util.TimesheetReviewSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class TimesheetReviewService {
    private final TimesheetReviewSession session;

    public void savedFilter(String projectName, String branchName, String status){
        session.updateFilter(projectName, branchName, status);
    }

    public TimesheetReviewSession getCurrentFilter(){
        return session;
    }
}
