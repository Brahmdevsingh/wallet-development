package com.wallet.system.domain.enums;

public enum WalletStatus {

	ACTIVE, // Wallet can be used for transactions
	SUSPENDED, // Temporarily blocked (compliance, risk, etc.)
	CLOSED // Permanently closed, no further transactions
}
