package com.ncc.timesheet.service;

import com.ncc.timesheet.entity.User;
import com.ncc.timesheet.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Profile({"dev", "alpha", "beta", "stg", "prod"})
@Service("smtpEmailService")
@Primary
@RequiredArgsConstructor
public class SmtpEmailService implements EmailService {
    private final UserRepository userRepository;

    @Override
    public void sendEmail(String to, String content){
        log.info("SMTP email {}",to);
        log.info("Body: {}",content);

        // implement
    }

    @Scheduled(cron = "0 0 0 20 12 *", zone = "Asia/Ho_Chi_Minh")
    public void sendYEP(){
        sendToAllEmployees("Happy year-end party!");
    }

    @Scheduled(cron = "0 0 9 * * *",
            zone = "Asia/Ho_Chi_Minh")
    public void sendDaily(){
        String content = "Don't forget to daily, dude! Don't be mad at me, we are friends I mean we are best friends.";
        sendToAllEmployees(content);
    }

//    @Scheduled(cron = "*/20 * * * * *", zone = "Asia/Ho_Chi_Minh")
//    public void testCron(){
//        sendToAllEmployees("Test cron");
//    }
//
//    @Scheduled(fixedRate = 20000, zone = "Asia/Ho_Chi_Minh")
//    public void testFixedRate(){
//        sendToAllEmployees("Test fixedRate");
//        LocalDateTime localDateTime = LocalDateTime.now();
//        log.info(localDateTime.toString());
//    }
//
//    @Scheduled(fixedRateString = "15000", zone = "Asia/Ho_Chi_Minh")
//    public void testFixedRateString(){
//        sendToAllEmployees("Test fixedRateString");
//        LocalDateTime localDateTime = LocalDateTime.now();
//        log.info(localDateTime.toString());
//    }
//
//    @Scheduled(fixedDelay = 30000, zone = "Asia/Ho_Chi_Minh")
//    public void testFixedDelay(){
//        sendToAllEmployees("Test fixedDelay");
//        LocalDateTime localDateTime = LocalDateTime.now();
//        log.info(localDateTime.toString());
//    }
//
//    @Scheduled(fixedDelayString = "25000", zone = "Asia/Ho_Chi_Minh")
//    public void testFixedDelayString(){
//        sendToAllEmployees("Test fixedDelayString");
//        LocalDateTime localDateTime = LocalDateTime.now();
//        log.info(localDateTime.toString());
//    }
//
//    @Scheduled(initialDelay = 20000, fixedDelay = 20000, zone = "Asia/Ho_Chi_Minh")
//    public void testInitialDelay(){
//        sendToAllEmployees("Test initialDelay");
//    }
//
//    @Scheduled(initialDelayString = "20000", fixedDelayString = "20000", zone = "Asia/Ho_Chi_Minh")
//    public void testInitialDelayString(){
//        sendToAllEmployees("Test initialDelayString");
//    }

    private void sendToAllEmployees(String content) {
        List<User> users = userRepository.findAll();
        for(User user: users){
            sendEmail(user.getEmail(), content);
            log.info("Sent {}", user.getEmail());
        }
        log.info("Sent email to all employees");
    }
}
