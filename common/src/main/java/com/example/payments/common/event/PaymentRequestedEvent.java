package com.example.payments.common.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentRequestedEvent {

    private UUID eventId;
    private String eventType;
    private Instant occurredAt;
    private PaymentData data;

}
