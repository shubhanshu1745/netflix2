package com.netflix.auth.service;

import com.netflix.auth.config.TestRedisConfiguration;
import com.netflix.auth.dto.AdminAuthDto;
import com.netflix.auth.entity.AdminRole;
import com.netflix.auth.entity.AdminUser;
import com.netflix.auth.repository.AdminUserRepository;
import com.netflix.auth.repository.RefreshTokenRepository;
import net.jqwik.api.*;
import net.jqwik.api.lifecycle.BeforeProperty;
import net.jqwik.spring.JqwikSpringSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Property-based tests for Admin Authentication.
 * 
 * **Feature: admin-panel, Property 1: Admin Authentication Validation**
 * **Validates: Requirements 1.3**
 * 
 * Property: For any login attempt with invalid credentials, the system should reject 
 * the request and return an unauthorized error without revealing which field 
 * (email or password) was incorrect.
 */
@JqwikSpringSupport
@SpringBootTest
@ActiveProfiles("test")
@Import(TestRedisConfiguration.class)
public class AdminAuthServicePropertyTest {

    @Autowired
    private AdminAuthService adminAuthService;

    @Autowired
    private AdminUserRepository adminUserRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final String VALID_ADMIN_EMAIL = "admin@test.com";
    private static final String VALID_ADMIN_PASSWORD = "ValidPassword123!";

    @BeforeProperty
    void setUp() {
        refreshTokenRepository.deleteAll();
        adminUserRepository.deleteAll();
        
        // Create a valid admin user for testing
        AdminUser validAdmin = AdminUser.builder()
                .email(VALID_ADMIN_EMAIL)
                .passwordHash(passwordEncoder.encode(VALID_ADMIN_PASSWORD))
                .name("Test Admin")
                .role(AdminRole.SUPER_ADMIN)
                .permissions(List.of("ALL"))
                .createdAt(Instant.now())
                .active(true)
                .build();
        adminUserRepository.save(validAdmin);
    }

    /**
     * Property 1: Admin Authentication Validation
     * 
     * For any login attempt with invalid credentials (wrong email or wrong password),
     * the system should reject the request with a generic "Invalid credentials" message
     * that does not reveal which field was incorrect.
     */
    @Property(tries = 100)
    void invalidCredentialsShouldReturnGenericErrorMessage(
            @ForAll("randomEmailPrefix") String emailPrefix,
            @ForAll("randomPassword") String randomPassword) {
        
        // Test with wrong email (non-existent user)
        AdminAuthDto.LoginRequest wrongEmailRequest = new AdminAuthDto.LoginRequest();
        wrongEmailRequest.setEmail(emailPrefix + "@invalid.com");
        wrongEmailRequest.setPassword(VALID_ADMIN_PASSWORD);

        assertThatThrownBy(() -> adminAuthService.login(wrongEmailRequest))
                .isInstanceOf(AdminAuthService.InvalidCredentialsException.class)
                .hasMessage("Invalid credentials");

        // Test with wrong password (existing user, wrong password)
        AdminAuthDto.LoginRequest wrongPasswordRequest = new AdminAuthDto.LoginRequest();
        wrongPasswordRequest.setEmail(VALID_ADMIN_EMAIL);
        wrongPasswordRequest.setPassword(randomPassword + "wrong");

        assertThatThrownBy(() -> adminAuthService.login(wrongPasswordRequest))
                .isInstanceOf(AdminAuthService.InvalidCredentialsException.class)
                .hasMessage("Invalid credentials");
    }

    /**
     * Property: Valid credentials should always result in successful authentication
     * with a valid token containing the correct role and permissions.
     */
    @Property(tries = 10)
    void validCredentialsShouldReturnValidTokenWithRoleClaims(
            @ForAll("adminRoles") AdminRole role,
            @ForAll("permissionLists") List<String> permissions) {
        
        // Clean up and create admin with specific role and permissions
        refreshTokenRepository.deleteAll();
        adminUserRepository.deleteAll();
        
        String email = "admin_" + role.name().toLowerCase() + "@test.com";
        String password = "TestPassword123!";
        
        AdminUser admin = AdminUser.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .name("Test " + role.name())
                .role(role)
                .permissions(permissions)
                .createdAt(Instant.now())
                .active(true)
                .build();
        adminUserRepository.save(admin);

        AdminAuthDto.LoginRequest request = new AdminAuthDto.LoginRequest();
        request.setEmail(email);
        request.setPassword(password);

        AdminAuthDto.AuthResponse response = adminAuthService.login(request);

        // Verify response contains valid tokens
        assertThat(response.getToken()).isNotNull().isNotEmpty();
        assertThat(response.getRefreshToken()).isNotNull().isNotEmpty();
        
        // Verify user info matches
        assertThat(response.getUser().getEmail()).isEqualTo(email);
        assertThat(response.getUser().getRole()).isEqualTo(role);
        assertThat(response.getUser().getPermissions()).containsExactlyInAnyOrderElementsOf(permissions);
        
        // Verify expiration is set (1 hour = 3600 seconds)
        assertThat(response.getExpiresIn()).isEqualTo(3600L);
    }

    /**
     * Property: Inactive admin accounts should be rejected with generic error message.
     */
    @Property(tries = 20)
    void inactiveAdminShouldBeRejectedWithGenericError(
            @ForAll("randomEmailPrefix") String nameSuffix) {
        
        String email = "inactive_" + nameSuffix + "@test.com";
        String password = "TestPassword123!";
        
        // Create inactive admin
        AdminUser inactiveAdmin = AdminUser.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .name("Inactive Admin " + nameSuffix)
                .role(AdminRole.CONTENT_MODERATOR)
                .permissions(List.of())
                .createdAt(Instant.now())
                .active(false)  // Inactive account
                .build();
        adminUserRepository.save(inactiveAdmin);

        AdminAuthDto.LoginRequest request = new AdminAuthDto.LoginRequest();
        request.setEmail(email);
        request.setPassword(password);

        // Should reject with generic error (not revealing that account is inactive)
        assertThatThrownBy(() -> adminAuthService.login(request))
                .isInstanceOf(AdminAuthService.InvalidCredentialsException.class)
                .hasMessage("Invalid credentials");
    }

    @Provide
    Arbitrary<AdminRole> adminRoles() {
        return Arbitraries.of(AdminRole.values());
    }

    @Provide
    Arbitrary<List<String>> permissionLists() {
        return Arbitraries.of(
                List.of("ALL"),
                List.of("VIDEO_READ", "VIDEO_WRITE"),
                List.of("USER_READ", "USER_WRITE"),
                List.of("VIDEO_READ", "VIDEO_WRITE", "CATEGORY_READ", "CATEGORY_WRITE"),
                List.of()
        );
    }

    @Provide
    Arbitrary<String> randomEmailPrefix() {
        return Arbitraries.strings()
                .alpha()
                .ofMinLength(5)
                .ofMaxLength(20);
    }

    @Provide
    Arbitrary<String> randomPassword() {
        return Arbitraries.strings()
                .alpha()
                .ofMinLength(8)
                .ofMaxLength(30);
    }
}
