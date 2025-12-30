package com.example.payments.api;

import com.example.payments.api.dto.PaymentRequest;
import com.example.payments.common.event.PaymentData;
import com.example.payments.common.event.PaymentRequestedEvent;
import com.example.payments.kafka.PaymentEventProducer;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentEventProducer producer;

    public PaymentController(PaymentEventProducer producer) {
        this.producer = producer;
    }

    @PostMapping
    public void createPayment(@RequestBody PaymentRequest request) {
        UUID paymentId = UUID.randomUUID();

        PaymentRequestedEvent event =
                new PaymentRequestedEvent(
                        UUID.randomUUID(),
                        "PaymentRequested",
                        Instant.now(),
                        new PaymentData(
                                paymentId,
                                request.getAmount(),
                                request.getCurrency(),
                                request.getSource(),
                                "REQUESTED"
                        )
                );
        producer.send(event);
    }
}
