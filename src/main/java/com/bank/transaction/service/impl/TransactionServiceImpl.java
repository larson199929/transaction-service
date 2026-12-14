package com.bank.transaction.service.impl;

import com.bank.transaction.exception.NotFoundException;
import com.bank.transaction.model.Transaction;
import com.bank.transaction.repository.TransactionRepository;
import com.bank.transaction.service.TransactionService;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository repository;

    @Override
    public Single<Transaction> create(Transaction transaction) {
        transaction.setDate(LocalDateTime.now());
        return repository.save(transaction)
                .doOnSuccess(t -> log.info("Movimiento {} de {} registrado para producto {}",
                        t.getType(), t.getAmount(), t.getProductId()));
    }

    @Override
    public Flowable<Transaction> findAll() {
        return repository.findAll();
    }

    @Override
    public Flowable<Transaction> findByProductId(String productId) {
        return repository.findByProductIdOrderByDateDesc(productId);
    }

    @Override
    public Flowable<Transaction> findByCustomerId(String customerId) {
        return repository.findByCustomerIdOrderByDateDesc(customerId);
    }

    @Override
    public Single<Transaction> findById(String id) {
        return repository.findById(id)
                .switchIfEmpty(Single.error(new NotFoundException("Movimiento no encontrado: " + id)));
    }

    @Override
    public Single<Transaction> update(String id, Transaction changes) {
        return findById(id)
                .map(current -> {
                    current.setDescription(changes.getDescription());
                    return current;
                })
                .flatMap(repository::save);
    }

    @Override
    public Completable delete(String id) {
        return findById(id).flatMapCompletable(repository::delete);
    }
}