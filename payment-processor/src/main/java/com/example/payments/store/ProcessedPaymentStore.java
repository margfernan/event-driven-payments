package com.example.payments.store;

import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ProcessedPaymentStore {

    private final Set<UUID> processedPayments = ConcurrentHashMap.newKeySet();

    public boolean alreadyProcessed(UUID paymentId) {
        return processedPayments.contains(paymentId);
    }

    public void markAsProcessed(UUID paymentId) {
        processedPayments.add(paymentId);
    }
}
