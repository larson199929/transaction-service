package com.bank.transaction.mapper;

import com.bank.transaction.dto.TransactionRequest;
import com.bank.transaction.dto.TransactionResponse;
import com.bank.transaction.model.Transaction;
import java.math.BigDecimal;

public final class TransactionMapper {

    private TransactionMapper() { }

    public static Transaction toEntity(TransactionRequest request) {
        return Transaction.builder()
                .productId(request.productId())
                .productType(request.productType())
                .customerId(request.customerId())
                .type(request.type())
                .amount(request.amount())
                .commission(request.commission() != null ? request.commission() : BigDecimal.ZERO)
                .description(request.description())
                .build();
    }

    public static TransactionResponse toResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getProductId(),
                transaction.getProductType(),
                transaction.getCustomerId(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getCommission(),
                transaction.getDate(),
                transaction.getDescription());
    }
}