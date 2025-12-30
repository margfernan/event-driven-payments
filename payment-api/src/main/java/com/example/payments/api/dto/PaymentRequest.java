package com.example.payments.api.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentRequest {

    @NotNull
    private BigDecimal amount;

    @NotNull
    private String currency;

    @NotNull
    private String source;

    // getters & setters
}
