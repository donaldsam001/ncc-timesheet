package com.ncc.timesheet.service;

import com.ncc.timesheet.entity.User;
import com.ncc.timesheet.repository.UserRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@Slf4j
@Profile({"dev", "alpha", "beta", "stg", "prod"})
@Service("smtpEmailService")
@Primary
@RequiredArgsConstructor
public class SmtpEmailService implements EmailService {
    private final UserRepository userRepository;
    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;
    private final MessageSource messageSource;
    @Value("${mail.from:${mail.username:no-reply@timesheet.local}}")
    private String fromAddress;

    @Override
    public void sendEmail(String to, String content){
        sendEmail(to, "Timesheet", content);
    }

    private void sendEmail(String to, String subject, String content) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
            helper.setFrom(fromAddress);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, false);
            mailSender.send(message);
            log.info("SMTP email sent to {}", to);
        } catch (MessagingException exception) {
            throw new IllegalStateException("Could not create email for " + to, exception);
        }
    }

    @Override
    @Async("emailTaskExecutor")
    public void sendTemplateEmail(String to, String template, String subjectCode,
                                  Map<String, Object> variables, Locale locale) {
        Locale resolvedLocale = locale == null ? Locale.ENGLISH : locale;
        Context context = new Context(resolvedLocale);
        context.setVariables(variables == null ? Map.of() : variables);
        String html = templateEngine.process(template, context);
        String subject = messageSource.getMessage(subjectCode, null, resolvedLocale);

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromAddress);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(message);
            log.info("SMTP template email sent to {} with locale {}", to, resolvedLocale);
        } catch (MessagingException exception) {
            throw new IllegalStateException("Could not create template email for " + to, exception);
        }
    }

    public void sendMimeMessage(String to, String subject, String content) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromAddress);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, false);
            helper.addAttachment("DevOps_AI_Roadmap_2026.pdf",
                    new ClassPathResource("document/DevOps_AI_Roadmap_2026.pdf"));
            helper.addAttachment("images.jpeg", new ClassPathResource("image/images.jpeg"));
            mailSender.send(message);
            log.info("SMTP email sent to {}", to);
        } catch (MessagingException exception) {
            throw new IllegalStateException("Could not create email for " + to, exception);
        }
    }

    public void sendSimpleMailMessage(String to, String subject, String content){
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(content);

        mailSender.send(message);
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
