package com.netflix.notification.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender javaMailSender;
    private final com.netflix.notification.client.UserClient userClient;

    @Value("${spring.mail.username}")
    private String senderEmail;

    public void send(String userId, String subject, String body) {
        try {
            com.netflix.notification.dto.UserDto user = userClient.getUserById(userId);
            if (user != null && user.getEmail() != null) {
                sendEmail(user.getEmail(), subject, body);
            } else {
                log.warn("User or email not found for userId: {}", userId);
            }
        } catch (Exception e) {
            log.error("Error fetching user or sending email for userId: {}", userId, e);
        }
    }

    public void sendEmail(String to, String subject, String body) {
        try {
            log.info("Sending email to: {}", to);
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(senderEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);

            javaMailSender.send(message);
            log.info("Email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to: {}", to, e);
        }
    }
}
