package com.netflix.auth.service;

import com.netflix.auth.dto.ProducerAuthDto.*;
import com.netflix.auth.entity.ContentProducer;
import com.netflix.auth.entity.ContentProducer.ProducerStatus;
import com.netflix.auth.repository.ContentProducerRepository;
import com.netflix.auth.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ProducerAuthService {

    private final ContentProducerRepository producerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public ProducerLoginResponse login(ProducerLoginRequest request) {
        ContentProducer producer = producerRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        if (!passwordEncoder.matches(request.getPassword(), producer.getPasswordHash())) {
            throw new RuntimeException("Invalid credentials");
        }

        if (producer.getStatus() == ProducerStatus.SUSPENDED) {
            throw new RuntimeException("Account is suspended");
        }

        producer.setLastActive(LocalDateTime.now());
        producerRepository.save(producer);

        String token = jwtTokenProvider.generateProducerToken(producer);
        String refreshToken = jwtTokenProvider.generateRefreshToken(producer.getId());

        return ProducerLoginResponse.builder()
                .token(token)
                .refreshToken(refreshToken)
                .producer(mapToProducerInfo(producer))
                .expiresIn(jwtTokenProvider.getExpirationTime())
                .build();
    }

    @Transactional
    public ProducerRegistrationResponse register(ProducerRegistrationRequest request) {
        if (producerRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        ContentProducer producer = ContentProducer.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .name(request.getName())
                .companyName(request.getCompanyName())
                .website(request.getWebsite())
                .description(request.getDescription())
                .status(ProducerStatus.PENDING)
                .build();

        producer = producerRepository.save(producer);

        return ProducerRegistrationResponse.builder()
                .id(producer.getId())
                .message("Registration submitted. Please wait for admin verification.")
                .build();
    }

    public ProducerLoginResponse refreshToken(String refreshToken) {
        String producerId = jwtTokenProvider.validateRefreshToken(refreshToken);
        ContentProducer producer = producerRepository.findById(producerId)
                .orElseThrow(() -> new RuntimeException("Producer not found"));

        String newToken = jwtTokenProvider.generateProducerToken(producer);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(producer.getId());

        return ProducerLoginResponse.builder()
                .token(newToken)
                .refreshToken(newRefreshToken)
                .producer(mapToProducerInfo(producer))
                .expiresIn(jwtTokenProvider.getExpirationTime())
                .build();
    }

    private ProducerInfo mapToProducerInfo(ContentProducer producer) {
        return ProducerInfo.builder()
                .id(producer.getId())
                .email(producer.getEmail())
                .name(producer.getName())
                .companyName(producer.getCompanyName())
                .status(producer.getStatus().name())
                .build();
    }
}
