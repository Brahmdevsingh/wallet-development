package com.wallet.system.service;

import java.math.BigDecimal;

import com.wallet.system.domain.WalletTransaction;

public interface TransactionService {

	public WalletTransaction topUp(Long walletId, BigDecimal amount, String idempotencyKey, String referenceId);

	public WalletTransaction debit(Long walletId, BigDecimal amount, String idempotencyKey, String referenceId);

	public WalletTransaction transfer(Long fromWalletId, Long toWalletId, BigDecimal amount, String idempotencyKey,
			String referenceId);
}
