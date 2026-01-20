package com.wallet.system.service.impl;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.wallet.system.domain.LedgerEntry;
import com.wallet.system.domain.Wallet;
import com.wallet.system.domain.WalletTransaction;
import com.wallet.system.domain.enums.LedgerEntryType;
import com.wallet.system.domain.enums.TransactionStatus;
import com.wallet.system.domain.enums.TransactionType;
import com.wallet.system.exception.BusinessException;
import com.wallet.system.exception.ErrorCode;
import com.wallet.system.repository.LedgerEntryRepository;
import com.wallet.system.repository.WalletTransactionRepository;
import com.wallet.system.service.TransactionService;
import com.wallet.system.service.WalletService;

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
	public WalletTransaction topUp(Long walletId, BigDecimal amount, String idempotencyKey, String referenceId) {
		Optional<WalletTransaction> existingTransaction = transactionRepository.findByIdempotencyKey(idempotencyKey);
		if (existingTransaction.isPresent()) {
			return existingTransaction.get();
		}
		Wallet wallet = walletService.validateActiveWallet(walletId);

		// Create Transaction Record
		WalletTransaction walletTransaction = new WalletTransaction();
		walletTransaction.setIdempotencyKey(idempotencyKey);
		walletTransaction.setType(TransactionType.TOP_UP);
		walletTransaction.setStatus(TransactionStatus.SUCCESS);

		WalletTransaction savedTx = transactionRepository.save(walletTransaction);

		try {
			// Create Ledger entry with credit
			LedgerEntry ledgerEntry = new LedgerEntry();
			ledgerEntry.setAmount(amount);
			ledgerEntry.setEntryType(LedgerEntryType.CREDIT);
			ledgerEntry.setTransaction(savedTx);
			ledgerEntry.setWallet(wallet);
			ledgerEntryRepository.save(ledgerEntry);
		} catch (Exception e) {
			savedTx.setStatus(TransactionStatus.FAILED);
			transactionRepository.save(savedTx);
			throw e;
		}
		return savedTx;
	}

	@Override
	@Transactional
	public WalletTransaction debit(Long walletId, BigDecimal amount, String idempotencyKey, String referenceId) {
		Optional<WalletTransaction> existingTransaction = transactionRepository.findByIdempotencyKey(idempotencyKey);
		if (existingTransaction.isPresent()) {
			return existingTransaction.get();
		}
		Wallet wallet = walletService.validateActiveWallet(walletId);
		BigDecimal balance = ledgerEntryRepository.calculateBalance(wallet, LedgerEntryType.CREDIT,
				LedgerEntryType.DEBIT);

		if (balance.compareTo(amount) < 0) {
			throw new BusinessException(ErrorCode.INSUFFICIENT_BALANCE, referenceId);
		}

		WalletTransaction walletTransaction = new WalletTransaction();
		walletTransaction.setIdempotencyKey(idempotencyKey);
		walletTransaction.setReferenceId(referenceId);
		walletTransaction.setStatus(TransactionStatus.SUCCESS);
		walletTransaction.setType(TransactionType.DEBIT);

		WalletTransaction savedTx = transactionRepository.save(walletTransaction);

		try {
			LedgerEntry entry = new LedgerEntry();
			entry.setWallet(wallet);
			entry.setTransaction(savedTx);
			entry.setEntryType(LedgerEntryType.DEBIT);
			entry.setAmount(amount);
			ledgerEntryRepository.save(entry);
		} catch (Exception e) {
			savedTx.setStatus(TransactionStatus.FAILED);
			transactionRepository.save(savedTx);
			throw e;
		}

		return savedTx;

	}

	/**
	 * A transfer must ensure:
	 * 
	 * Source wallet exists & is ACTIVE
	 * 
	 * Destination wallet exists & is ACTIVE
	 * 
	 * Source ≠ Destination
	 * 
	 * Amount > 0
	 * 
	 * Sufficient balance in source
	 * 
	 * Idempotency enforced
	 * 
	 * Debit + Credit happen atomically
	 * 
	 * Same referenceId links both sides
	 */
	@Transactional
	@Override
	public WalletTransaction transfer(Long fromWalletId, Long toWalletId, BigDecimal amount, String idempotencyKey,
			String referenceId) {

		if (fromWalletId.equals(toWalletId)) {
			throw new BusinessException(ErrorCode.SAME_SOURCE_AND_DESTINATION,
					"Source and destination wallets must be different");
		}

		// Idempotency check
		Optional<WalletTransaction> existingTransaction = transactionRepository.findByIdempotencyKey(idempotencyKey);
		if (existingTransaction.isPresent()) {
			return existingTransaction.get();
		}

		// Ordering is required to resolve deadlocks if 2 transaction begins at same
		// time on two
		// it’s fixed by database-level concurrency control
		Long firstLockId = Math.min(fromWalletId, toWalletId);
		Long secondLockId = Math.max(fromWalletId, toWalletId);

		Wallet firstWallet = walletService.validateActiveWallet(firstLockId);
		Wallet secondWallet = walletService.validateActiveWallet(secondLockId);

		Wallet fromWallet = fromWalletId.equals(firstWallet.getId()) ? firstWallet : secondWallet;
		Wallet toWallet = toWalletId.equals(firstWallet.getId()) ? firstWallet : secondWallet;

		BigDecimal sourceBalance = ledgerEntryRepository.calculateBalance(fromWallet, LedgerEntryType.CREDIT,
				LedgerEntryType.DEBIT);

		if (sourceBalance.compareTo(amount) < 0) {
			throw new BusinessException(ErrorCode.INSUFFICIENT_BALANCE, "Insufficient balance in source wallet");
		}

		WalletTransaction walletTransaction = new WalletTransaction();
		walletTransaction.setIdempotencyKey(idempotencyKey);
		walletTransaction.setReferenceId(referenceId);
		walletTransaction.setStatus(TransactionStatus.SUCCESS);
		walletTransaction.setType(TransactionType.DEBIT);

		WalletTransaction savedTx = transactionRepository.save(walletTransaction);

		try {
			// Debit source wallet
			LedgerEntry debitEntry = new LedgerEntry();
			debitEntry.setWallet(fromWallet);
			debitEntry.setTransaction(savedTx);
			debitEntry.setEntryType(LedgerEntryType.DEBIT);
			debitEntry.setAmount(amount);

			// Credit destination wallet
			LedgerEntry creditEntry = new LedgerEntry();
			creditEntry.setWallet(toWallet);
			creditEntry.setTransaction(savedTx);
			creditEntry.setEntryType(LedgerEntryType.CREDIT);
			creditEntry.setAmount(amount);

			ledgerEntryRepository.save(debitEntry);
			ledgerEntryRepository.save(creditEntry);
		} catch (Exception e) {
			savedTx.setStatus(TransactionStatus.FAILED);
			transactionRepository.save(savedTx);
			throw e;
		}

		return savedTx;
	}
}
