package com.ncc.timesheet.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Map;

@Slf4j
//@Profile("dev")
@Service("mockEmailService")
public class MockEmailService implements EmailService {

    @Override
    public void sendEmail(String to, String content){
        log.info("Mock email {}",to);
        log.info("Body: {}",content);
    }

    @Override
    public void sendTemplateEmail(String to, String template, String subjectCode,
                                  Map<String, Object> variables, Locale locale) {
        log.info("Mock template email {} using {} ({})", to, template, locale);
        log.info("Subject code: {}, variables: {}", subjectCode, variables);
    }
}
