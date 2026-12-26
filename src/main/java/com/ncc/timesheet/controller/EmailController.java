package com.ncc.timesheet.controller;

import com.ncc.timesheet.dto.response.ApiResponse;
import com.ncc.timesheet.service.SmtpEmailService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/email")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RestController
public class EmailController {
    SmtpEmailService emailService;

    @PostMapping("/simple-mail")
    public ApiResponse<Void> testSimpleMail(
            @RequestParam String to, @RequestParam String subject, @RequestParam String content ){
        emailService.sendSimpleMailMessage(to, subject, content);

        return ApiResponse.<Void>builder().message("Send simple mail").build();
    }

    @PostMapping("/mime-mail")
    public ApiResponse<Void> testMimeMessage(
            @RequestParam String to, @RequestParam String subject, @RequestParam String content ){
        emailService.sendMimeMessage(to, subject, content);

        return ApiResponse.<Void>builder().message("Send MIME mail").build();
    }
}
