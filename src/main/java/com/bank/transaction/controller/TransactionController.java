package com.bank.transaction.controller;

import com.bank.transaction.dto.TransactionRequest;
import com.bank.transaction.dto.TransactionResponse;
import com.bank.transaction.mapper.TransactionMapper;
import com.bank.transaction.model.Transaction;
import com.bank.transaction.service.TransactionService;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Single<TransactionResponse> create(@Valid @RequestBody TransactionRequest request) {
        return service.create(TransactionMapper.toEntity(request))
                .map(TransactionMapper::toResponse);
    }

    @GetMapping
    public Flowable<TransactionResponse> find(
            @RequestParam(required = false) String productId,
            @RequestParam(required = false) String customerId) {
        Flowable<Transaction> transactions;
        if (productId != null) {
            transactions = service.findByProductId(productId);
        } else if (customerId != null) {
            transactions = service.findByCustomerId(customerId);
        } else {
            transactions = service.findAll();
        }
        return transactions.map(TransactionMapper::toResponse);
    }

    @GetMapping("/{id}")
    public Single<TransactionResponse> findById(@PathVariable String id) {
        return service.findById(id).map(TransactionMapper::toResponse);
    }

    @PutMapping("/{id}")
    public Single<TransactionResponse> update(@PathVariable String id,
                                              @Valid @RequestBody TransactionRequest request) {
        return service.update(id, TransactionMapper.toEntity(request))
                .map(TransactionMapper::toResponse);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Completable delete(@PathVariable String id) {
        return service.delete(id);
    }
}