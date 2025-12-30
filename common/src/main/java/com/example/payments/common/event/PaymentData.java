package com.example.payments.common.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentData {

    private UUID paymentId;
    private BigDecimal amount;
    private String currency;
    private String source;
    private String status;

}
