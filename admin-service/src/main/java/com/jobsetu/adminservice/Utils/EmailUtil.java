package com.jobsetu.adminservice.Utils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailUtil {

    @Autowired
    private final JavaMailSender mailSender;

    /**
     * Sends a simple email to the given recipient.
     *
     * @param to      Recipient email address
     * @param subject Email subject
     * @param body    Email body
     */
    public void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("\"JobSetu\" <mukti2006patel@gmail.com>");
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);

            mailSender.send(message);

            log.info("Email sent successfully to {} with subject '{}'", to, subject);
        } catch (Exception e) {
            log.error("Failed to send email to {} with subject '{}'. Error: {}", to, subject, e.getMessage());
        }
    }
}
