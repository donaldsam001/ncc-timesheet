package com.ncc.timesheet.service;

import com.ncc.timesheet.configuration.EmailConfiguration;
import com.ncc.timesheet.repository.UserRepository;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringJUnitConfig(classes = {
        EmailConfiguration.class,
        SmtpEmailService.class,
        SmtpEmailServiceAsyncTest.TestDependencies.class
})
@ActiveProfiles("dev")
class SmtpEmailServiceAsyncTest {

    @Autowired
    private EmailService emailService;

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private SpringTemplateEngine templateEngine;

    @Test
    void templateEmailRunsOnEmailExecutor() throws Exception {
        CountDownLatch sent = new CountDownLatch(1);
        AtomicReference<String> sendingThread = new AtomicReference<>();
        when(templateEngine.process(anyString(), any(Context.class))).thenReturn("<p>Test</p>");
        when(mailSender.createMimeMessage()).thenReturn(new MimeMessage(Session.getInstance(new Properties())));
        doAnswer(invocation -> {
            sendingThread.set(Thread.currentThread().getName());
            sent.countDown();
            return null;
        }).when(mailSender).send(any(MimeMessage.class));

        String callerThread = Thread.currentThread().getName();
        assertTrue(emailService instanceof SmtpEmailService);
        emailService.sendTemplateEmail("manager@ncc.test", "email/absence-request",
                "email.absence.subject", Map.of(), Locale.ENGLISH);

        assertTrue(sent.await(5, TimeUnit.SECONDS));
        assertNotEquals(callerThread, sendingThread.get());
        assertTrue(sendingThread.get().startsWith("email-"));
    }

    @Configuration
    static class TestDependencies {
        @Bean
        UserRepository userRepository() {
            return mock(UserRepository.class);
        }

        @Bean
        @Primary
        JavaMailSender testMailSender() {
            return mock(JavaMailSender.class);
        }

        @Bean
        SpringTemplateEngine templateEngine() {
            return mock(SpringTemplateEngine.class);
        }
    }
}
