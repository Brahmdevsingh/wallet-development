package com.wallet.system.service.impl;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.wallet.system.domain.LedgerEntry;
import com.wallet.system.domain.Wallet;
import com.wallet.system.domain.WalletTransaction;
import com.wallet.system.domain.enums.LedgerEntryType;
import com.wallet.system.domain.enums.TransactionStatus;
import com.wallet.system.domain.enums.TransactionType;
import com.wallet.system.repository.LedgerEntryRepository;
import com.wallet.system.repository.WalletTransactionRepository;
import com.wallet.system.service.TransactionService;
import com.wallet.system.service.WalletService;
import com.wallet.system.service.exception.IdempotentRequestException;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

	private final WalletService walletService;
	private final WalletTransactionRepository transactionRepository;
	private final LedgerEntryRepository ledgerEntryRepository;

	/**
	 * Top-up wallet with idempotency.
	 */
	@Transactional
	@Override
	public WalletTransaction topUp(Long walletId, BigDecimal amount, String idempotencyKey) {
		if (amount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new IllegalArgumentException("Top-up amount must be positive");
		}

		// Idempotency check
		transactionRepository.findByIdempotencyKey(idempotencyKey).ifPresent(existingTx -> {
			throw new IdempotentRequestException(existingTx);
		});

		Wallet wallet = walletService.validateActiveWallet(walletId);

		// Create Transaction Record
		WalletTransaction walletTransaction = new WalletTransaction();
		walletTransaction.setIdempotencyKey(idempotencyKey);
		walletTransaction.setType(TransactionType.TOP_UP);
		walletTransaction.setStatus(TransactionStatus.SUCCESS);

		WalletTransaction savedTx = transactionRepository.save(walletTransaction);

		// Create Ledger entry with credit
		LedgerEntry ledgerEntry = new LedgerEntry();
		ledgerEntry.setAmount(amount);
		ledgerEntry.setEntryType(LedgerEntryType.CREDIT);
		ledgerEntry.setTransaction(savedTx);
		ledgerEntry.setWallet(wallet);
		ledgerEntryRepository.save(ledgerEntry);
		return savedTx;
	}

}
