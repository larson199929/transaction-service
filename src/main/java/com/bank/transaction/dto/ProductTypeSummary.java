package com.bank.transaction.dto;

import com.bank.transaction.model.ProductType;
import java.math.BigDecimal;

/** Resumen de movimientos de un tipo de producto (reporte general). */
public record ProductTypeSummary(
        ProductType productType,
        long totalMovements,
        BigDecimal totalAmount,
        BigDecimal totalCommission) { }
