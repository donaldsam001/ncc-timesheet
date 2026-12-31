package com.ncc.timesheet.service;

import java.util.Locale;
import java.util.Map;

public interface EmailService {
    void sendEmail(String to, String content);

    void sendTemplateEmail(String to, String template, String subjectCode,
                           Map<String, Object> variables, Locale locale);
}
