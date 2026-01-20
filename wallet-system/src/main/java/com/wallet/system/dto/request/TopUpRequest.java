package com.wallet.system.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.Positive;

public record TopUpRequest(@Positive(message = "walletId cannot be null") Long walletId,
		@Positive(message = "amount cannot be 0 or -ve") BigDecimal amount, String idempotencyKey, String referenceId) {
}
