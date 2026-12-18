
package com.smartqueue.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log =
            LoggerFactory.getLogger(EmailService.class);

    private final ObjectProvider<JavaMailSender> mailSender;

    @Value("${app.mail.enabled:false}")
    private boolean enabled;

    @Value("${app.mail.from:no-reply@smartqueue.local}")
    private String from;

    public EmailService(ObjectProvider<JavaMailSender> mailSender) {
        this.mailSender = mailSender;
    }

    public boolean isEnabled() {
        return enabled;
    }

    // Send registration verification OTP email
    public void sendVerificationCode(String to, String otp) {

        if (!enabled) {
            throw new IllegalStateException(
                "Email is disabled. Enable MAIL_ENABLED first."
            );
        }

        JavaMailSender sender = mailSender.getIfAvailable();

        if (sender == null) {
            throw new IllegalStateException(
                "Email sender is not configured."
            );
        }

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(from);
        message.setTo(to);
        message.setSubject("SmartQueueBank - Email Verification");

        message.setText(
            "Hello,\n\n" +
            "Your SmartQueueBank registration OTP is: " + otp +
            "\n\nThis OTP is valid for 5 minutes." +
            "\nDo not share this OTP with anyone.\n\n" +
            "Thank you,\nSmartQueueBank Team"
        );

        sender.send(message);

        log.info("Registration OTP email sent to {}", to);
    }

    // Send forgot password OTP email
    public void sendPasswordResetOtp(String to, String otp) {

        if (!enabled) {
            throw new IllegalStateException(
                "Email is disabled. Enable MAIL_ENABLED first."
            );
        }

        JavaMailSender sender = mailSender.getIfAvailable();

        if (sender == null) {
            throw new IllegalStateException(
                "Email sender is not configured."
            );
        }

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(from);
        message.setTo(to);
        message.setSubject("SmartQueueBank - Password Reset OTP");

        message.setText(
            "Hello,\n\n" +
            "Your SmartQueueBank password reset OTP is: " + otp +
            "\n\nThis OTP is valid for 5 minutes." +
            "\nDo not share this OTP with anyone.\n\n" +
            "If you did not request a password reset, " +
            "please ignore this email.\n\n" +
            "Thank you,\nSmartQueueBank Team"
        );

        sender.send(message);

        log.info("Password reset OTP email sent to {}", to);
    }

    // Existing notification email functionality
    @Async
    public void send(String to, String subject, String body) {

        if (!enabled) {
            log.info("Email disabled. Would send to {}: {}", to, subject);
            return;
        }

        JavaMailSender sender = mailSender.getIfAvailable();

        if (sender == null) {
            log.warn("No JavaMailSender configured");
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();

            message.setFrom(from);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);

            sender.send(message);

            log.info("Email sent to {}", to);

        } catch (Exception ex) {
            log.warn("Email failed: {}", ex.getMessage());
        }
    }
}
