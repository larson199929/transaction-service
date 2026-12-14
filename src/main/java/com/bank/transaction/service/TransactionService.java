package com.bank.transaction.service;

import com.bank.transaction.dto.ProductReport;
import com.bank.transaction.dto.ProductTypeSummary;
import java.time.LocalDate;
import java.util.List;
import com.bank.transaction.model.Transaction;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;


public interface TransactionService {
    Single<Transaction> create(Transaction transaction);

    Flowable<Transaction> findAll();

    Flowable<Transaction> findByProductId(String productId);

    Flowable<Transaction> findByCustomerId(String customerId);

    Single<Transaction> findById(String id);

    Single<Transaction> update(String id, Transaction changes);

    Completable delete(String id);

    Single<ProductReport> productReport(String productId, LocalDate from, LocalDate to);

    Single<List<ProductTypeSummary>> generalReport(LocalDate from, LocalDate to);

    Flowable<Transaction> lastCardMovements(String productId);
}