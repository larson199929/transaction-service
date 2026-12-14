package com.bank.transaction.dto;

import com.bank.transaction.model.ProductType;
import com.bank.transaction.model.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record TransactionRequest(
        @NotBlank String productId,
        @NotNull ProductType productType,
        @NotBlank String customerId,
        @NotNull TransactionType type,
        @NotNull @Positive BigDecimal amount,
        @PositiveOrZero BigDecimal commission,
        String description) { }