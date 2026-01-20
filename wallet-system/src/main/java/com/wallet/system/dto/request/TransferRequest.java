package com.wallet.system.dto.request;

import java.math.BigDecimal;

public record TransferRequest(
        Long fromWalletId,
        Long toWalletId,
        BigDecimal amount,
        String idempotencyKey,
        String referenceId
) {}
