package com.wallet.system.service;

import java.math.BigDecimal;

import com.wallet.system.domain.WalletTransaction;

public interface TransactionService {

	public WalletTransaction topUp(Long walletId, BigDecimal amount, String idempotencyKey);
}
