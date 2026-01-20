package com.wallet.system.dto.response;

import java.time.Instant;

import com.wallet.system.domain.WalletTransaction;
import com.wallet.system.domain.enums.TransactionStatus;
import com.wallet.system.domain.enums.TransactionType;

public record TransactionResponse(
        Long transactionId,
        TransactionType type,
        TransactionStatus status,
        String referenceId,
        Instant createdAt
) {
    public static TransactionResponse from(WalletTransaction tx) {
        return new TransactionResponse(
                tx.getId(),
                tx.getType(),
                tx.getStatus(),
                tx.getReferenceId(),
                tx.getCreatedAt()
		);
	}
}
