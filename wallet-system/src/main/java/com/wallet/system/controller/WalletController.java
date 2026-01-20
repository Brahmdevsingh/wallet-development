package com.wallet.system.controller;

import java.math.BigDecimal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.wallet.system.domain.Wallet;
import com.wallet.system.dto.response.WalletBalanceResponse;
import com.wallet.system.dto.response.WalletResponse;
import com.wallet.system.service.WalletService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/wallets")
public class WalletController {

	private final WalletService walletService;

	 // Create wallet
    @PostMapping
    public WalletResponse createWallet(@RequestParam Long userId) {
        Wallet wallet = walletService.createWallet(userId);
        return WalletResponse.from(wallet);
    }

    // Get wallet details
    @GetMapping("/{walletId}")
    public WalletResponse getWallet(@PathVariable Long walletId) {
        Wallet wallet = walletService.getWallet(walletId);
        return WalletResponse.from(wallet);
    }

    // Get wallet balance
    @GetMapping("/{walletId}/balance")
    public WalletBalanceResponse getBalance(@PathVariable Long walletId) {
        BigDecimal balance = walletService.getWalletBalance(walletId);
        return new WalletBalanceResponse(walletId, balance);
    }

}
