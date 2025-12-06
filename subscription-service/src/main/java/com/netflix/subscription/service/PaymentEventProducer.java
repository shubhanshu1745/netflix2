package com.netflix.subscription.service;

import com.netflix.subscription.payment.PaymentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Kafka producer for payment events.
 * Publishes payment lifecycle events for tracking and analytics.
 * 
 * Requirements: 7.1
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentEventProducer {

    private static final String PAYMENT_EVENTS_TOPIC = "payment.events";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Publish a payment initiated event.
     */
    public void publishPaymentInitiated(String userId, String subscriptionId, 
                                         BigDecimal amount, String currency) {
        PaymentEvent event = PaymentEvent.paymentInitiated(userId, subscriptionId, amount, currency);
        publishEvent(event);
    }

    /**
     * Publish a payment completed event.
     */
    public void publishPaymentCompleted(String userId, String subscriptionId,
                                         String paymentReferenceId, BigDecimal amount, String currency) {
        PaymentEvent event = PaymentEvent.paymentCompleted(userId, subscriptionId, 
                paymentReferenceId, amount, currency);
        publishEvent(event);
    }

    /**
     * Publish a payment failed event.
     */
    public void publishPaymentFailed(String userId, String subscriptionId,
                                      String errorCode, String errorMessage) {
        PaymentEvent event = PaymentEvent.paymentFailed(userId, subscriptionId, errorCode, errorMessage);
        publishEvent(event);
    }

    /**
     * Publish a refund completed event.
     */
    public void publishRefundCompleted(String userId, String subscriptionId,
                                        String paymentReferenceId, BigDecimal amount, String currency) {
        PaymentEvent event = PaymentEvent.refundCompleted(userId, subscriptionId, 
                paymentReferenceId, amount, currency);
        publishEvent(event);
    }

    /**
     * Publish a generic payment event.
     */
    public void publishEvent(PaymentEvent event) {
        try {
            kafkaTemplate.send(PAYMENT_EVENTS_TOPIC, event.getUserId(), event);
            log.info("[PAYMENT_EVENT] Published event - eventId: {}, type: {}, userId: {}, ref: {}",
                    event.getEventId(), event.getEventType(), event.getUserId(), event.getPaymentReferenceId());
        } catch (Exception e) {
            log.error("[PAYMENT_EVENT] Failed to publish event - eventId: {}, error: {}",
                    event.getEventId(), e.getMessage());
        }
    }
}
