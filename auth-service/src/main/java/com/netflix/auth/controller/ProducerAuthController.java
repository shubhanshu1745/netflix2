package com.netflix.auth.controller;

import com.netflix.auth.dto.ProducerAuthDto.*;
import com.netflix.auth.service.ProducerAuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/producer/auth")
@RequiredArgsConstructor
public class ProducerAuthController {

    private final ProducerAuthService producerAuthService;

    @PostMapping("/login")
    public ResponseEntity<ProducerLoginResponse> login(@Valid @RequestBody ProducerLoginRequest request) {
        return ResponseEntity.ok(producerAuthService.login(request));
    }

    @PostMapping("/register")
    public ResponseEntity<ProducerRegistrationResponse> register(@Valid @RequestBody ProducerRegistrationRequest request) {
        return ResponseEntity.ok(producerAuthService.register(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ProducerLoginResponse> refreshToken(@RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(producerAuthService.refreshToken(request.getRefreshToken()));
    }
}
