package com.bank.transaction.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "transactions")
public class Transaction {
    @Id
    private String id;
    @Indexed
    private String productId;
    private ProductType productType;
    @Indexed
    private String customerId;
    private TransactionType type;
    private BigDecimal amount;
    private BigDecimal commission;
    private LocalDateTime date;
    private String description;
}