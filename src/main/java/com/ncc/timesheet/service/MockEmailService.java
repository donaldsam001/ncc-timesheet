package com.ncc.timesheet.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Slf4j
//@Profile("dev")
@Service("mockEmailService")
public class MockEmailService implements EmailService {

    @Override
    public void sendEmail(String to, String content){
        log.info("Mock email {}",to);
        log.info("Body: {}",content);
    }
}
