package com.bank.transaction.dto;

import com.bank.transaction.model.ProductType;
import com.bank.transaction.model.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        String id,
        String productId,
        ProductType productType,
        String customerId,
        TransactionType type,
        BigDecimal amount,
        BigDecimal commission,
        LocalDateTime date,
        String description) { }