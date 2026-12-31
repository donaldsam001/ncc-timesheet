package com.ncc.timesheet.controller;

import com.ncc.timesheet.dto.response.ApiResponse;
import com.ncc.timesheet.service.RequestAuditService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/bean-scope")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeanScopeController {
    RequestAuditService requestAuditService;

    @GetMapping("/request")
    public ApiResponse<String> requestScope(){
        return  ApiResponse.<String>builder()
                .result(requestAuditService.logRequest())
                .build();
    }
}
