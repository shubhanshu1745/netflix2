package com.netflix.subscription.service;

import com.netflix.subscription.entity.Payment;
import com.netflix.subscription.entity.Subscription;
import com.netflix.subscription.entity.SubscriptionPlan;
import com.netflix.subscription.payment.CardDetails;
import com.netflix.subscription.payment.DummyPaymentProcessor;
import com.netflix.subscription.payment.PaymentProcessor;
import com.netflix.subscription.repository.PaymentRepository;
import com.netflix.subscription.repository.SubscriptionPlanRepository;
import com.netflix.subscription.repository.SubscriptionRepository;
import net.jqwik.api.*;
import org.mockito.ArgumentCaptor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Property-based tests for SubscriptionPaymentService.
 * 
 * **Feature: subscription-payment-flow, Property 1: Subscription Creation Invariants**
 * **Validates: Requirements 1.3, 4.1, 4.2, 4.3**
 * 
 * Property: For any valid payment request with a valid plan ID, creating a subscription SHALL result in:
 * - Subscription status being ACTIVE
 * - Start date being the current date
 * - End date being exactly one month after start date
 * - A payment record with COMPLETED status
 */
public class SubscriptionPaymentServicePropertyTest {

    private SubscriptionPaymentService service;
    private PaymentProcessor paymentProcessor;
    private SubscriptionRepository subscriptionRepository;
    private SubscriptionPlanRepository planRepository;
    private PaymentRepository paymentRepository;
    private KafkaTemplate<String, Object> kafkaTemplate;
    private StringRedisTemplate redisTemplate;
    private ValueOperations<String, String> valueOperations;


    @SuppressWarnings("unchecked")
    private void setupMocks() {
        paymentProcessor = new DummyPaymentProcessor();
        subscriptionRepository = mock(SubscriptionRepository.class);
        planRepository = mock(SubscriptionPlanRepository.class);
        paymentRepository = mock(PaymentRepository.class);
        kafkaTemplate = mock(KafkaTemplate.class);
        redisTemplate = mock(StringRedisTemplate.class);
        valueOperations = mock(ValueOperations.class);
        
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(anyString())).thenReturn(null); // No cached subscription
        when(kafkaTemplate.send(anyString(), anyString(), any())).thenReturn(CompletableFuture.completedFuture(null));
        
        // Mock repository save to return the entity with an ID
        when(subscriptionRepository.save(any(Subscription.class))).thenAnswer(invocation -> {
            Subscription sub = invocation.getArgument(0);
            if (sub.getId() == null) {
                sub.setId(UUID.randomUUID().toString());
            }
            return sub;
        });
        
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment payment = invocation.getArgument(0);
            if (payment.getId() == null) {
                payment.setId(UUID.randomUUID().toString());
            }
            return payment;
        });
        
        // No existing subscription for user
        when(subscriptionRepository.findByUserId(anyString())).thenReturn(Optional.empty());
        
        service = new SubscriptionPaymentService(
                paymentProcessor,
                subscriptionRepository,
                planRepository,
                paymentRepository,
                kafkaTemplate,
                redisTemplate
        );
    }

    /**
     * Property 1: Subscription Creation Invariants
     * 
     * For any valid payment request with a valid plan ID, creating a subscription SHALL result in:
     * - Subscription status being ACTIVE
     * - Start date being the current date
     * - End date being exactly one month after start date
     * - A payment record with COMPLETED status
     * 
     * **Feature: subscription-payment-flow, Property 1: Subscription Creation Invariants**
     * **Validates: Requirements 1.3, 4.1, 4.2, 4.3**
     */
    @Property(tries = 100)
    void subscriptionCreationShouldMaintainInvariants(
            @ForAll("validUserIds") String userId,
            @ForAll("validPlanIds") String planId,
            @ForAll("validPlanNames") String planName,
            @ForAll("validPrices") BigDecimal price,
            @ForAll("validCardDetails") CardDetails cardDetails,
            @ForAll("validIdempotencyKeys") String idempotencyKey) {
        
        // Setup fresh mocks for each test
        setupMocks();
        
        // Setup plan
        SubscriptionPlan plan = SubscriptionPlan.builder()
                .id(planId)
                .name(planName)
                .price(price)
                .maxQuality("1080p")
                .maxStreams(2)
                .active(true)
                .build();
        when(planRepository.findById(planId)).thenReturn(Optional.of(plan));
        
        // Execute
        SubscriptionPaymentService.SubscriptionWithPaymentResult result = 
                service.createSubscriptionWithPayment(userId, planId, cardDetails, idempotencyKey);
        
        // Verify subscription invariants
        Subscription subscription = result.subscription();
        LocalDate today = LocalDate.now();
        
        // Invariant 1: Status should be ACTIVE (Requirement 4.1)
        assertThat(subscription.getStatus())
                .as("Subscription status should be ACTIVE")
                .isEqualTo(Subscription.SubscriptionStatus.ACTIVE);
        
        // Invariant 2: Start date should be current date (Requirement 4.2)
        assertThat(subscription.getStartDate())
                .as("Start date should be today")
                .isEqualTo(today);
        
        // Invariant 3: End date should be exactly one month after start date (Requirement 4.3)
        assertThat(subscription.getEndDate())
                .as("End date should be exactly one month after start date")
                .isEqualTo(today.plusMonths(1));
        
        // Invariant 4: User ID should match
        assertThat(subscription.getUserId())
                .as("User ID should match the request")
                .isEqualTo(userId);
        
        // Invariant 5: Plan ID should match
        assertThat(subscription.getPlanId())
                .as("Plan ID should match the request")
                .isEqualTo(planId);
        
        // Verify payment was saved with correct status
        ArgumentCaptor<Payment> paymentCaptor = ArgumentCaptor.forClass(Payment.class);
        verify(paymentRepository).save(paymentCaptor.capture());
        Payment savedPayment = paymentCaptor.getValue();
        
        // Payment invariant: Status should be COMPLETED
        assertThat(savedPayment.getStatus())
                .as("Payment status should be COMPLETED")
                .isEqualTo(Payment.PaymentStatus.COMPLETED);
        
        // Payment invariant: Amount should match plan price
        assertThat(savedPayment.getAmount())
                .as("Payment amount should match plan price")
                .isEqualByComparingTo(price);
        
        // Payment invariant: Should have reference ID
        assertThat(savedPayment.getPaymentReferenceId())
                .as("Payment should have a reference ID")
                .isNotNull()
                .isNotBlank();
        
        // Verify result is not from cache
        assertThat(result.fromIdempotencyCache())
                .as("Result should not be from idempotency cache for new subscription")
                .isFalse();
    }


    // Providers for valid inputs
    
    @Provide
    Arbitrary<String> validUserIds() {
        return Arbitraries.strings()
                .alpha()
                .numeric()
                .ofMinLength(5)
                .ofMaxLength(36)
                .map(s -> "user-" + s);
    }
    
    @Provide
    Arbitrary<String> validPlanIds() {
        return Arbitraries.of("basic", "standard", "premium")
                .map(name -> UUID.randomUUID().toString());
    }
    
    @Provide
    Arbitrary<String> validPlanNames() {
        return Arbitraries.of("Basic", "Standard", "Premium");
    }
    
    @Provide
    Arbitrary<BigDecimal> validPrices() {
        return Arbitraries.bigDecimals()
                .between(BigDecimal.valueOf(1.00), BigDecimal.valueOf(100.00))
                .ofScale(2);
    }
    
    @Provide
    Arbitrary<CardDetails> validCardDetails() {
        return Combinators.combine(
                validCardNumbers(),
                validExpiryMonths(),
                validExpiryYears(),
                validCvvs(),
                validCardholderNames()
        ).as((cardNumber, month, year, cvv, name) -> 
                CardDetails.builder()
                        .cardNumber(cardNumber)
                        .expiryMonth(month)
                        .expiryYear(year)
                        .cvv(cvv)
                        .cardholderName(name)
                        .build()
        );
    }
    
    @Provide
    Arbitrary<String> validCardNumbers() {
        return Arbitraries.integers().between(0, 9)
                .list().ofSize(16)
                .map(digits -> digits.stream()
                        .map(String::valueOf)
                        .reduce("", String::concat));
    }
    
    @Provide
    Arbitrary<String> validExpiryMonths() {
        return Arbitraries.integers().between(1, 12)
                .map(m -> String.format("%02d", m));
    }
    
    @Provide
    Arbitrary<String> validExpiryYears() {
        int currentYear = YearMonth.now().getYear();
        return Arbitraries.integers().between(currentYear, currentYear + 10)
                .map(y -> String.valueOf(y % 100));
    }
    
    @Provide
    Arbitrary<String> validCvvs() {
        return Arbitraries.oneOf(
                Arbitraries.integers().between(100, 999).map(String::valueOf),
                Arbitraries.integers().between(1000, 9999).map(String::valueOf)
        );
    }
    
    @Provide
    Arbitrary<String> validCardholderNames() {
        return Arbitraries.strings()
                .alpha()
                .ofMinLength(2)
                .ofMaxLength(50)
                .map(s -> s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase());
    }
    
    @Provide
    Arbitrary<String> validIdempotencyKeys() {
        return Arbitraries.strings()
                .alpha()
                .numeric()
                .ofLength(32)
                .map(s -> "idem-" + s);
    }
}
