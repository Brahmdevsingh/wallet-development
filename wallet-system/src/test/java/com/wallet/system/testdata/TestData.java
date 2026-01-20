package com.wallet.system.testdata;

import java.time.Instant;

import com.wallet.system.domain.AppUser;
import com.wallet.system.domain.Wallet;
import com.wallet.system.domain.enums.UserStatus;
import com.wallet.system.domain.enums.WalletStatus;

public final class TestData {

	private TestData() {
		// prevent instantiation
	}

	public static AppUser user() {
		AppUser user = new AppUser();
		user.setName("Test User");
		user.setEmail("testuser@example.com");
		user.setStatus(UserStatus.ACTIVE);
		user.setCreatedAt(Instant.now());
		return user;
	}

	public static Wallet wallet(AppUser user) {
		Wallet wallet = new Wallet();
		wallet.setStatus(WalletStatus.ACTIVE);
		wallet.setCreatedAt(Instant.now());
		wallet.setUser(user);
		return wallet;
	}
}
