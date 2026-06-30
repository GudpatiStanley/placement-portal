package com.example.placement.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(@Autowired(required = false) JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendEmail(String to, String subject, String content) {
        System.out.println("----------------------------------------");
        System.out.println("SENDING NOTIFICATION EMAIL:");
        System.out.println("To: " + to);
        System.out.println("Subject: " + subject);
        System.out.println("Content: \n" + content);
        System.out.println("----------------------------------------");

        if (mailSender != null) {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setTo(to);
                message.setSubject(subject);
                message.setText(content);
                message.setFrom("placement-portal@college.edu");
                mailSender.send(message);
                System.out.println("Email successfully sent via SMTP.");
            } catch (Exception e) {
                System.err.println("SMTP Mail server failed to send email: " + e.getMessage());
                System.out.println("Continuing with console fallback.");
            }
        } else {
            System.out.println("MailSender bean not configured. Simulated delivery successful.");
        }
    }
}
