package com.ncc.timesheet.service;

import com.ncc.timesheet.event.TemplateEmailRequestedEvent;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class TemplateEmailEventListener {

    private final EmailService emailService;

    public TemplateEmailEventListener(@Qualifier("smtpEmailService") EmailService emailService) {
        this.emailService = emailService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTemplateEmailRequested(TemplateEmailRequestedEvent event) {
        emailService.sendTemplateEmail(event.recipient(), event.template(),
                event.subjectCode(), event.variables(), event.locale());
    }
}
