package com.bank.transaction.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.bank.transaction.exception.NotFoundException;
import com.bank.transaction.model.ProductType;
import com.bank.transaction.model.Transaction;
import com.bank.transaction.model.TransactionType;
import com.bank.transaction.service.TransactionService;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;

/** Pruebas del controlador REST de movimientos. */
@WebFluxTest(TransactionController.class)
class TransactionControllerTest {

    private static final String BODY = """
      {"productId":"a1","productType":"ACCOUNT","customerId":"c1",
       "type":"DEPOSIT","amount":100,"description":"Deposito"}
      """;

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private TransactionService service;

    private Transaction transaction() {
        return Transaction.builder().id("t1").productId("a1").productType(ProductType.ACCOUNT)
                .customerId("c1").type(TransactionType.DEPOSIT).amount(new BigDecimal("100"))
                .commission(BigDecimal.ZERO).date(LocalDateTime.now()).build();
    }

    @Test
    void create_returns201() {
        when(service.create(any(Transaction.class))).thenReturn(Single.just(transaction()));

        webTestClient.post().uri("/api/v1/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(BODY)
                .exchange()
                .expectStatus().isCreated()
                .expectBody().jsonPath("$.id").isEqualTo("t1");
    }

    @Test
    void create_withNegativeAmount_returns400() {
        webTestClient.post().uri("/api/v1/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(BODY.replace("\"amount\":100", "\"amount\":-5"))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.code").isEqualTo("VALIDATION_ERROR");
    }

    @Test
    void find_withProductId_usesProductFilter() {
        when(service.findByProductId("a1")).thenReturn(Flowable.just(transaction()));

        webTestClient.get().uri("/api/v1/transactions?productId=a1")
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$[0].productId").isEqualTo("a1");
    }

    @Test
    void find_withCustomerId_usesCustomerFilter() {
        when(service.findByCustomerId("c1")).thenReturn(Flowable.just(transaction()));

        webTestClient.get().uri("/api/v1/transactions?customerId=c1")
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$[0].customerId").isEqualTo("c1");
    }

    @Test
    void find_withoutParams_returnsAll() {
        when(service.findAll()).thenReturn(Flowable.just(transaction()));

        webTestClient.get().uri("/api/v1/transactions")
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void findById_whenMissing_returns404() {
        when(service.findById("x")).thenReturn(Single.error(new NotFoundException("No existe")));

        webTestClient.get().uri("/api/v1/transactions/x")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void update_returns200() {
        when(service.update(eq("t1"), any(Transaction.class))).thenReturn(Single.just(transaction()));

        webTestClient.put().uri("/api/v1/transactions/t1")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(BODY)
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void delete_returns204() {
        when(service.delete("t1")).thenReturn(Completable.complete());

        webTestClient.delete().uri("/api/v1/transactions/t1")
                .exchange()
                .expectStatus().isNoContent();
    }
}