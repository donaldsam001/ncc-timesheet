package com.ncc.timesheet.service;

import com.ncc.timesheet.event.TemplateEmailRequestedEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Locale;
import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@SpringJUnitConfig(classes = {
        TemplateEmailEventListener.class,
        TemplateEmailEventListenerTest.TestConfiguration.class
})
class TemplateEmailEventListenerTest {

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private EmailService emailService;

    @BeforeEach
    void resetEmailService() {
        reset(emailService);
    }

    @Test
    void sendsOnlyAfterCommit() {
        TemplateEmailRequestedEvent event = new TemplateEmailRequestedEvent(
                "manager@ncc.test", "email/absence-request", "email.absence.subject",
                Map.of("employeeName", "Employee"), Locale.ENGLISH);

        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            eventPublisher.publishEvent(event);
            verifyNoInteractions(emailService);
        });

        verify(emailService).sendTemplateEmail(event.recipient(), event.template(),
                event.subjectCode(), event.variables(), event.locale());
    }

    @Test
    void doesNotSendAfterRollback() {
        TemplateEmailRequestedEvent event = new TemplateEmailRequestedEvent(
                "manager@ncc.test", "email/absence-request", "email.absence.subject",
                Map.of("employeeName", "Employee"), Locale.ENGLISH);

        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            eventPublisher.publishEvent(event);
            status.setRollbackOnly();
        });

        verifyNoInteractions(emailService);
    }

    @Configuration
    @EnableTransactionManagement
    static class TestConfiguration {
        @Bean("smtpEmailService")
        EmailService emailService() {
            return mock(EmailService.class);
        }

        @Bean
        PlatformTransactionManager transactionManager() {
            return new AbstractPlatformTransactionManager() {
                @Override
                protected Object doGetTransaction() {
                    return new Object();
                }

                @Override
                protected void doBegin(Object transaction, TransactionDefinition definition) {
                }

                @Override
                protected void doCommit(DefaultTransactionStatus status) {
                }

                @Override
                protected void doRollback(DefaultTransactionStatus status) {
                }
            };
        }
    }
}
