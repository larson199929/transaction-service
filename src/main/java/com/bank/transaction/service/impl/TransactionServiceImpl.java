package com.bank.transaction.service.impl;

import com.bank.transaction.dto.ProductReport;
import com.bank.transaction.dto.ProductTypeSummary;
import com.bank.transaction.exception.BusinessException;
import com.bank.transaction.mapper.TransactionMapper;
import com.bank.transaction.model.ProductType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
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

    /** Reporte completo de un producto entre dos fechas (incluidas). */
    @Override
    public Single<ProductReport> productReport(String productId, LocalDate from, LocalDate to) {
        validateRange(from, to);
        return repository.findByProductIdAndDateBetweenOrderByDateDesc(productId,
                        from.atStartOfDay(), to.plusDays(1).atStartOfDay())
                .toList()
                .map(list -> new ProductReport(productId, from, to, list.size(),
                        sum(list, Transaction::getAmount),
                        sum(list, Transaction::getCommission),
                        list.stream().map(TransactionMapper::toResponse).toList()));
    }

    /** Reporte general: totales por tipo de producto entre dos fechas (incluidas). */
    @Override
    public Single<List<ProductTypeSummary>> generalReport(LocalDate from, LocalDate to) {
        validateRange(from, to);
        return repository.findByDateBetweenOrderByDateDesc(from.atStartOfDay(), to.plusDays(1).atStartOfDay())
                .filter(t -> t.getProductType() != null)
                .toList()
                .map(list -> list.stream()
                        .collect(Collectors.groupingBy(Transaction::getProductType))
                        .entrySet().stream()
                        .map(entry -> new ProductTypeSummary(entry.getKey(), entry.getValue().size(),
                                sum(entry.getValue(), Transaction::getAmount),
                                sum(entry.getValue(), Transaction::getCommission)))
                        .sorted(Comparator.comparing(ProductTypeSummary::productType))
                        .toList());
    }

    /** Últimos 10 movimientos de una tarjeta de crédito o débito. */
    @Override
    public Flowable<Transaction> lastCardMovements(String productId) {
        return repository.findByProductIdOrderByDateDesc(productId)
                .filter(t -> t.getProductType() == ProductType.CREDIT_CARD
                        || t.getProductType() == ProductType.DEBIT_CARD)
                .take(10);
    }

    private static void validateRange(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new BusinessException("INVALID_DATE_RANGE", "La fecha inicial no puede ser mayor a la final");
        }
    }

    private static BigDecimal sum(List<Transaction> transactions, Function<Transaction, BigDecimal> field) {
        return transactions.stream()
                .map(field)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
