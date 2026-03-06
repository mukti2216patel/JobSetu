package com.jobsetu.jobapplicationservice.services;


import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendShortlistEmail(String to, String name, String jobTitle, String companyName) {

        String subject = "Application Update – Shortlisted";

        String body = "Dear " + name + ",\n\n" +
                "We are pleased to inform you that you have been shortlisted for the position of "
                + jobTitle + " at " + companyName + ".\n\n" +
                "We will contact you shortly with further details.\n\n" +
                "Best regards,\n" +
                companyName;

        sendEmail(to, subject, body);
    }

    public void sendRejectionEmail(String to, String name, String jobTitle, String companyName) {

        String subject = "Application Update – " + jobTitle;

        String body = "Dear " + name + ",\n\n" +
                "Thank you for applying for the position of "
                + jobTitle + " at " + companyName + ".\n\n" +
                "After careful consideration, we regret to inform you that you have not been selected at this time.\n\n" +
                "We appreciate your interest and wish you success in your job search.\n\n" +
                "Best regards,\n" +
                companyName;

        sendEmail(to, subject, body);
    }

    private void sendEmail(String to, String subject, String body) {

        System.out.println("Sending email to: " + to);
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        message.setFrom("no-reply@jobsetu.com");

        mailSender.send(message);
    }
}