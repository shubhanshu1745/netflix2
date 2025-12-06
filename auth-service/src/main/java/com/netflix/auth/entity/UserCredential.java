package com.netflix.auth.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "users")
public class UserCredential {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String email;

    private String password;
    
    private String firstName;
    
    private String lastName;
    
    @Builder.Default
    private String role = "USER";
    
    @Builder.Default
    private String subscriptionTier = "FREE";
    
    @Builder.Default
    private Instant createdAt = Instant.now();
}
