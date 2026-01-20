package com.wallet.system.dto.request;

import java.math.BigDecimal;

public record DebitRequest(
        Long walletId,
        BigDecimal amount,
        String idempotencyKey,
        String referenceId
) {}
