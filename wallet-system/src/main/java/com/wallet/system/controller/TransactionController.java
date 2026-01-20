package com.wallet.system.controller;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wallet.system.domain.WalletTransaction;
import com.wallet.system.dto.request.DebitRequest;
import com.wallet.system.dto.request.TopUpRequest;
import com.wallet.system.dto.request.TransferRequest;
import com.wallet.system.dto.response.TransactionResponse;
import com.wallet.system.service.TransactionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
@Validated
public class TransactionController {

	private final TransactionService transactionService;

	@PostMapping("/top-up")
	public TransactionResponse topUp(@RequestBody @Valid TopUpRequest request) {
		WalletTransaction tx = transactionService.topUp(request.walletId(), request.amount(), request.idempotencyKey(),
				request.referenceId());
		return TransactionResponse.from(tx);
	}

	@PostMapping("/debit")
	public TransactionResponse debit(@RequestBody DebitRequest request) {
		WalletTransaction tx = transactionService.debit(request.walletId(), request.amount(), request.idempotencyKey(),
				request.referenceId());
		return TransactionResponse.from(tx);
	}

	@PostMapping("/transfer")
	public TransactionResponse transfer(@RequestBody TransferRequest request) {
		WalletTransaction tx = transactionService.transfer(request.fromWalletId(), request.toWalletId(),
				request.amount(), request.idempotencyKey(), request.referenceId());
		return TransactionResponse.from(tx);
	}
}
