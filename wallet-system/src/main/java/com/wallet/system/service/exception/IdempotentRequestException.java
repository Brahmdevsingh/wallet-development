package com.wallet.system.service.exception;

import com.wallet.system.domain.WalletTransaction;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class IdempotentRequestException extends RuntimeException {

	private final WalletTransaction existingTransaction;

}
