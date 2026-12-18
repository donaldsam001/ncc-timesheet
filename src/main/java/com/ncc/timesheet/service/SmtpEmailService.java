package com.ncc.timesheet.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Slf4j
@Profile({"alpha", "beta", "stg", "prod"})
@Service("smtpEmailService")
@Primary
public class SmtpEmailService implements EmailService {

    @Override
    public void sendEmail(String to, String content){
        log.info("SMTP email {}",to);
        log.info("Body: {}",content);

        // implement
    }
}
