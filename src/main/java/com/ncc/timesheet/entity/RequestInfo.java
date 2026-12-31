package com.ncc.timesheet.entity;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import java.util.UUID;

@Data
@Component
@RequestScope
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RequestInfo {
    String requestId;
    String requestUri;
    String requestMethod;

    public RequestInfo(HttpServletRequest request) {
        this.requestId = UUID.randomUUID().toString();
        this.requestUri = request.getRequestURI();
        this.requestMethod = request.getMethod();

        System.out.println("Create " + requestId);
    }



}
