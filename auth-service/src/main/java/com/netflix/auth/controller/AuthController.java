package com.netflix.auth.controller;

import com.netflix.auth.dto.AuthDto;
import com.netflix.auth.entity.UserCredential;
import com.netflix.auth.repository.UserCredentialRepository;
import com.netflix.auth.service.AuthService;
import com.netflix.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService service;
    private final UserCredentialRepository repository;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public ApiResponse<AuthDto.AuthResponse> register(@RequestBody AuthDto.RegisterRequest request) {
        return ApiResponse.success(service.registerUser(request), "User registered successfully");
    }

    @PostMapping("/login")
    public ApiResponse<AuthDto.AuthResponse> login(@RequestBody AuthDto.AuthRequest request) {
        UserCredential user = repository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ApiResponse.success(service.generateToken(request.getEmail()), "Login successful");
        } else {
            throw new RuntimeException("Invalid credentials");
        }
    }

    @GetMapping("/validate")
    public ApiResponse<String> validateToken(@RequestParam("token") String token) {
        service.validateToken(token);
        return ApiResponse.success("Token is valid", "Valid");
    }

    @PostMapping("/refresh")
    public ApiResponse<AuthDto.AuthResponse> refreshToken(@RequestBody String refreshToken) {
        return ApiResponse.success(service.refreshToken(refreshToken), "Token refreshed");
    }

    @PostMapping("/logout")
    public ApiResponse<String> logout(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody(required = false) AuthDto.LogoutRequest logoutRequest) {
        String accessToken = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            accessToken = authHeader.substring(7);
        }
        String refreshToken = logoutRequest != null ? logoutRequest.getRefreshToken() : null;
        service.logout(accessToken, refreshToken);
        return ApiResponse.success("Logged out", "Success");
    }

    @ExceptionHandler(AuthService.TokenExpiredException.class)
    public ApiResponse<String> handleTokenExpired(AuthService.TokenExpiredException ex) {
        return ApiResponse.error(ex.getMessage(), "token_expired");
    }
}
