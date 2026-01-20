package com.wallet.system.dto.response;

import java.math.BigDecimal;

public record WalletBalanceResponse(Long walletId, BigDecimal balance) {

}
