package com.bank.transaction.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Reporte de un producto en un rango de fechas. */
public record ProductReport(
        String productId,
        LocalDate from,
        LocalDate to,
        long totalMovements,
        BigDecimal totalAmount,
        BigDecimal totalCommission,
        List<TransactionResponse> movements) { }
