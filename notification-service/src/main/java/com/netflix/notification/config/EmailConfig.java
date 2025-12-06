package com.netflix.notification.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Properties;

@Configuration
public class EmailConfig {

    // Spring Boot auto-configuration usually handles this, but explicit config can
    // ensure properties are picked up if needed.
    // Given the application.yml, auto-config should suffice, but I'll add this if
    // custom tuning is needed later.
    // For now, I will rely on Spring Boot's auto-configuration for JavaMailSender
    // based on application.yml properties.
    // If specific bean definition is required, I can uncomment/implement here.

    // Actually, to be safe and ensure the user's specific settings (like
    // auth/starttls) are respected if auto-config is flaky:
    /*
     * @Bean
     * public JavaMailSender getJavaMailSender() {
     * JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
     * // Properties are loaded from application.yml via @Value or
     * ConfigurationProperties
     * // But for now, let's stick to standard Spring Boot auto-config which is
     * robust.
     * return mailSender;
     * }
     */
}
