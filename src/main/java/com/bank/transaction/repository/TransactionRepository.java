package com.bank.transaction.repository;

import com.bank.transaction.model.Transaction;
import io.reactivex.rxjava3.core.Flowable;
import org.springframework.data.repository.reactive.RxJava3CrudRepository;

public interface TransactionRepository extends RxJava3CrudRepository<Transaction, String> {
    Flowable<Transaction> findByProductIdOrderByDateDesc(String productId);

    Flowable<Transaction> findByCustomerIdOrderByDateDesc(String customerId);
}