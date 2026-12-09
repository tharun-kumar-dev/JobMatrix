package com.jobmatrix.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Sends simple email notifications to users.
 *
 * <p>This is a thin wrapper around {@link JavaMailSender}. All exceptions are
 * caught and logged rather than propagated - email is a best-effort feature,
 * and a mail server outage should never break the core workflow (e.g. an
 * application submission must succeed even if the notification fails).
 */
@Service
public class NotificationService {

    private final JavaMailSender mailSender;

    public NotificationService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendEmailNotification(String toEmail, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("noreply@jobmatrix.com");
            message.setTo(toEmail);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
        } catch (Exception e) {
            // Fallback logging if email server not configured
            System.out.println("Email Notification [To: " + toEmail + ", Subject: " + subject + "]: " + body);
        }
    }
}