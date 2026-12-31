package com.ncc.timesheet.service;

import com.ncc.timesheet.repository.UserRepository;
import jakarta.mail.BodyPart;
import jakarta.mail.Multipart;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.springframework.context.MessageSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.io.InputStream;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SmtpEmailServiceMimeMessageTest {

    @Test
    void attachesPdfAndImageFromClasspath() throws Exception {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        MimeMessage message = new MimeMessage(Session.getInstance(new Properties()));
        when(mailSender.createMimeMessage()).thenReturn(message);
        SmtpEmailService service = new SmtpEmailService(mock(UserRepository.class), mailSender,
                mock(SpringTemplateEngine.class), mock(MessageSource.class));
        ReflectionTestUtils.setField(service, "fromAddress", "sender@example.com");

        ReflectionTestUtils.invokeMethod(service, "sendMimeMessage",
                "recipient@example.com", "Documents", "Please see attached.");

        verify(mailSender).send(message);
        Multipart parts = (Multipart) message.getContent();
        assertEquals(3, parts.getCount());
        Multipart body = (Multipart) parts.getBodyPart(0).getContent();
        assertEquals("Please see attached.", body.getBodyPart(0).getContent());
        assertAttachment(parts.getBodyPart(1), "DevOps_AI_Roadmap_2026.pdf",
                "document/DevOps_AI_Roadmap_2026.pdf");
        assertAttachment(parts.getBodyPart(2), "images.jpeg", "image/images.jpeg");
    }

    private void assertAttachment(BodyPart part, String filename, String resourcePath) throws Exception {
        assertEquals(filename, part.getFileName());
        try (InputStream expected = new ClassPathResource(resourcePath).getInputStream();
             InputStream actual = part.getInputStream()) {
            assertArrayEquals(expected.readAllBytes(), actual.readAllBytes());
        }
    }
}
