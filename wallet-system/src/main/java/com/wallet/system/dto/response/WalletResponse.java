package com.wallet.system.dto.response;

import com.wallet.system.domain.Wallet;
import com.wallet.system.domain.enums.WalletStatus;

public record WalletResponse(Long walletId, Long userId, WalletStatus status) {

	public static WalletResponse from(Wallet wallet) {

		return new WalletResponse(wallet.getId(), wallet.getUser().getId(), wallet.getStatus());
	}
}
