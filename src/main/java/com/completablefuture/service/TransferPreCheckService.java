package com.completablefuture.service;

import com.completablefuture.model.PreCheckResult;
import com.completablefuture.model.TransferRequest;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

public class TransferPreCheckService {

    private final ExternalValidationServices validationServices;
    private final ExecutorService executorService;


    public TransferPreCheckService(ExternalValidationServices validationServices, ExecutorService executorService) {
        this.validationServices = validationServices;
        this.executorService = executorService;
    }

    /**
     * Последовательное выполнение проверок в одном потоке
     */
    public PreCheckResult checkSequential(TransferRequest request){
        long start = System.nanoTime();

        boolean clientOk = validationServices.isClientActive(request.clientId());
        boolean fraudOk = validationServices.isNotFraud(request.fromAccountId(), request.toAccountId(), request.amount());
        boolean limitOk = validationServices.isWithinDailyLimit(request.fromAccountId(), request.amount());

        long elapsedMs = (System.nanoTime() - start)/ 1_000_000;
        return new PreCheckResult(clientOk, fraudOk, limitOk, elapsedMs);
    }

    /**
     * Параллельное выполнение через CompletableFuture + allOf
     */
    public PreCheckResult checkParallel(TransferRequest request){
        long start = System.nanoTime();

        CompletableFuture<Boolean> clientOkFuture = CompletableFuture.supplyAsync(
                () -> validationServices.isClientActive(request.clientId()), executorService
        );

        CompletableFuture<Boolean> fraudOkFuture = CompletableFuture.supplyAsync(
                () -> validationServices.isNotFraud(request.fromAccountId(), request.toAccountId(), request.amount()), executorService
        );

        CompletableFuture<Boolean> limitOkFuture = CompletableFuture.supplyAsync(
                () -> validationServices.isWithinDailyLimit(request.fromAccountId(), request.amount()), executorService
        );

        CompletableFuture<Void> allChecks = CompletableFuture.allOf(clientOkFuture, fraudOkFuture, limitOkFuture);
        allChecks.join();

        boolean clientOk = clientOkFuture.join();
        boolean fraudOk = fraudOkFuture.join();
        boolean limitOk = limitOkFuture.join();

        long elapsedMs = (System.nanoTime() - start)/1_000_000;
        return new PreCheckResult(clientOk, fraudOk, limitOk, elapsedMs);
    }
}
