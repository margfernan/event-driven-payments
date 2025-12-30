package com.example.payments.kafka;

import com.example.payments.common.event.PaymentRequestedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventProducer {

    private static final String TOPIC = "payments.requested";

    private final KafkaTemplate<String, PaymentRequestedEvent> kafkaTemplate;

    public PaymentEventProducer(KafkaTemplate<String, PaymentRequestedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void send (PaymentRequestedEvent event) {
        kafkaTemplate.send(TOPIC, event.getData().getPaymentId().toString(), event);
    }

}
