package com.wallet.system.service.impl;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.wallet.system.domain.AppUser;
import com.wallet.system.domain.Wallet;
import com.wallet.system.domain.enums.LedgerEntryType;
import com.wallet.system.domain.enums.WalletStatus;
import com.wallet.system.repository.AppUserRepository;
import com.wallet.system.repository.LedgerEntryRepository;
import com.wallet.system.repository.WalletRepository;
import com.wallet.system.service.WalletService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletService {

	private WalletRepository walletRepository;
	private AppUserRepository appUserRepository;
	private LedgerEntryRepository ledgerEntryRepository;

	/**
	 * Create a wallet for an existing user. Business rule: - User must exist - One
	 * active wallet per user (for now)
	 */
	@Transactional
	@Override
	public Wallet createWallet(Long userId) {
		AppUser user = appUserRepository.findById(userId)
				.orElseThrow(() -> new IllegalArgumentException("User not found"));
		if (walletRepository.existsByUser(user)) {
			throw new IllegalStateException("Wallet already exists for user");
		}
		Wallet wallet = new Wallet();
		wallet.setUser(user);
		wallet.setStatus(WalletStatus.ACTIVE);

		return walletRepository.save(wallet);
	}

	/**
	 * Fetch wallet by id.
	 */
	@Transactional
	@Override
	public Wallet getWallet(Long walletId) {
		return walletRepository.findById(walletId).orElseThrow(() -> new IllegalArgumentException("Wallet not found"));
	}

	/**
	 * Validate that wallet exists and is ACTIVE. Used by TransactionService later.
	 */
	@Transactional
	@Override
	public Wallet validateActiveWallet(Long walletId) {
		return walletRepository.findByIdAndStatus(walletId, WalletStatus.ACTIVE)
				.orElseThrow(() -> new IllegalStateException("Wallet is not active or does not exist"));
	}

	@Override
	public BigDecimal getWalletBalance(Long walletId) {
		Wallet wallet = validateActiveWallet(walletId);
		return ledgerEntryRepository.calculateBalance(wallet, LedgerEntryType.CREDIT, LedgerEntryType.CREDIT);
	}

}
