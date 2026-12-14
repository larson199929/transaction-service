package com.bank.transaction.service.impl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.bank.transaction.exception.NotFoundException;
import com.bank.transaction.model.ProductType;
import com.bank.transaction.model.Transaction;
import com.bank.transaction.model.TransactionType;
import com.bank.transaction.repository.TransactionRepository;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Pruebas unitarias del servicio de movimientos. */
@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock
    private TransactionRepository repository;

    @InjectMocks
    private TransactionServiceImpl service;

    private Transaction transaction;

    @BeforeEach
    void setUp() {
        transaction = Transaction.builder()
                .id("t1")
                .productId("a1")
                .productType(ProductType.ACCOUNT)
                .customerId("c1")
                .type(TransactionType.DEPOSIT)
                .amount(new BigDecimal("100"))
                .commission(BigDecimal.ZERO)
                .description("Depósito")
                .build();
    }

    private void saveReturnsArgument() {
        when(repository.save(any(Transaction.class)))
                .thenAnswer(invocation -> Single.just(invocation.getArgument(0)));
    }

    @Test
    void create_assignsCurrentDate() {
        LocalDateTime before = LocalDateTime.now().minusSeconds(1);
        saveReturnsArgument();

        service.create(transaction).test()
                .assertValue(t -> t.getDate() != null && t.getDate().isAfter(before));
    }

    @Test
    void findAll_returnsAll() {
        when(repository.findAll()).thenReturn(Flowable.just(transaction, transaction));

        service.findAll().test().assertValueCount(2);
    }

    @Test
    void findByProductId_returnsProductMovements() {
        when(repository.findByProductIdOrderByDateDesc("a1")).thenReturn(Flowable.just(transaction));

        service.findByProductId("a1").test().assertValue(transaction);
    }

    @Test
    void findByCustomerId_returnsCustomerMovements() {
        when(repository.findByCustomerIdOrderByDateDesc("c1")).thenReturn(Flowable.just(transaction));

        service.findByCustomerId("c1").test().assertValueCount(1);
    }

    @Test
    void findById_whenMissing_returnsNotFound() {
        when(repository.findById("x")).thenReturn(Maybe.empty());

        service.findById("x").test().assertError(NotFoundException.class);
    }

    @Test
    void update_changesOnlyDescription() {
        Transaction changes = Transaction.builder()
                .description("Corregido")
                .amount(new BigDecimal("999"))
                .build();
        when(repository.findById("t1")).thenReturn(Maybe.just(transaction));
        saveReturnsArgument();

        service.update("t1", changes).test()
                .assertValue(t -> "Corregido".equals(t.getDescription())
                        && t.getAmount().compareTo(new BigDecimal("100")) == 0);
    }

    @Test
    void delete_whenExists_deletesTransaction() {
        when(repository.findById("t1")).thenReturn(Maybe.just(transaction));
        when(repository.delete(transaction)).thenReturn(Completable.complete());

        service.delete("t1").test().assertComplete();
    }
}