package com.netflix.auth.config;

import com.netflix.auth.entity.AdminRole;
import com.netflix.auth.entity.AdminUser;
import com.netflix.auth.repository.AdminUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class AdminDataInitializer implements CommandLineRunner {

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Override
    public void run(String... args) throws Exception {
        if (!adminUserRepository.existsByEmail(adminEmail)) {
            log.info("Creating default admin user with email: {}", adminEmail);

            AdminUser adminUser = AdminUser.builder()
                    .email(adminEmail)
                    .passwordHash(passwordEncoder.encode(adminPassword))
                    .name("Super Admin")
                    .role(AdminRole.SUPER_ADMIN)
                    .permissions(List.of("ALL"))
                    .active(true)
                    .createdAt(Instant.now())
                    .build();

            adminUserRepository.save(adminUser);
            log.info("Default admin user created successfully.");
        } else {
            log.info("Default admin user already exists.");
        }
    }
}
