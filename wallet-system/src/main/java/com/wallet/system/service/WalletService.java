package com.wallet.system.service;

import java.math.BigDecimal;

import com.wallet.system.domain.Wallet;

public interface WalletService {

	public Wallet createWallet(Long userId);

	public Wallet getWallet(Long walletId);

	public Wallet validateActiveWallet(Long walletId);

	public BigDecimal getWalletBalance(Long walletId);
}
