package com.completablefuture.model;

import java.math.BigDecimal;

public record TransferRequest(
        Long clientId,
        Long fromAccountId,
        Long toAccountId,
        BigDecimal amount
) {}

