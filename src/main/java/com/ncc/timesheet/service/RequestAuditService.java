package com.ncc.timesheet.service;

import com.ncc.timesheet.entity.RequestInfo;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RequestAuditService {
    RequestInfo requestInfo;

    public String logRequest(){
        System.out.println(requestInfo.getRequestId() + " | " + requestInfo.getRequestMethod()
        + " " + requestInfo.getRequestUri());
        return requestInfo.getRequestMethod() + " " + requestInfo.getRequestUri();
    }
}
