package com.stylehub.service.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.stylehub.entity.User;
import com.stylehub.service.EmailService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.base-url}")
    private String baseUrl;

    @Value("${app.mail.from}")
    private String fromEmail;

    @Value("${spring.mail.username:}")
    private String mailUsername;


    @Override
    public void sendVerificationEmail(User user) {

        String verificationLink = baseUrl + "/api/auth/verify-email?token="
                + user.getVerificationToken();

        String subject = "StyleHub – Verify Your Email Address";
        String body = "Hello " + user.getFirstName() + ",\n\n"
                + "Thank you for registering with StyleHub.\n\n"
                + "Please click the link below to verify your email address:\n"
                + verificationLink + "\n\n"
                + "This link expires in 24 hours.\n\n"
                + "If you did not create an account, please ignore this email.\n\n"
                + "Regards,\nThe StyleHub Team";

        sendEmail(user.getEmail(), subject, body, verificationLink, "Verification");
    }


    @Override
    public void sendPasswordResetEmail(User user) {

        String resetLink = baseUrl + "/reset-password?token=" + user.getResetToken();

        String subject = "StyleHub – Password Reset Request";
        String body = "Hello " + user.getFirstName() + ",\n\n"
                + "We received a request to reset your StyleHub password.\n\n"
                + "Click the link below to reset it:\n"
                + resetLink + "\n\n"
                + "This link expires in 1 hour.\n\n"
                + "If you did not request a password reset, please ignore this email.\n\n"
                + "Regards,\nThe StyleHub Team";

        sendEmail(user.getEmail(), subject, body, resetLink, "Password Reset");
    }


    // ── Internal helper ───────────────────────────────────────────────────────

    private void sendEmail(String to, String subject, String body,
                           String linkForLog, String emailType) {

        // If mail is not configured (no username), just log the link
        if (mailUsername == null || mailUsername.isBlank()) {
            log.info("──────────────────────────────────────────────");
            log.info("[DEV MODE] {} email for: {}", emailType, to);
            log.info("[DEV MODE] Link: {}", linkForLog);
            log.info("──────────────────────────────────────────────");
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("{} email sent to: {}", emailType, to);
        } catch (Exception e) {
            log.error("Failed to send {} email to {}: {}", emailType, to, e.getMessage());
            // Don't propagate — registration should not fail because of mail
        }
    }

}
