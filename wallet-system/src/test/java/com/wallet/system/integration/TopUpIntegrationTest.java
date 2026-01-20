package com.wallet.system.integration;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.wallet.system.domain.AppUser;
import com.wallet.system.domain.Wallet;
import com.wallet.system.domain.WalletTransaction;
import com.wallet.system.domain.enums.LedgerEntryType;
import com.wallet.system.domain.enums.TransactionStatus;
import com.wallet.system.repository.AppUserRepository;
import com.wallet.system.repository.LedgerEntryRepository;
import com.wallet.system.repository.WalletRepository;
import com.wallet.system.service.impl.TransactionServiceImpl;
import com.wallet.system.testdata.TestData;

public class TopUpIntegrationTest extends BaseIntegrationTest {

	@Autowired
	private TransactionServiceImpl transactionService;
	@Autowired
	private LedgerEntryRepository ledgerRepo;
	@Autowired
	private WalletRepository walletRepo;
	@Autowired
	private AppUserRepository appUserRepo;

	@Test
	void topUp_shouldCreateCreditLedgerEntry() {

		AppUser appUser = appUserRepo.save(TestData.user());
		Wallet wallet = walletRepo.save(TestData.wallet(appUser));

		WalletTransaction tx = transactionService.topUp(wallet.getId(), new BigDecimal("500"), "idem-topup-1",
				"REF123");

		assertThat(tx.getStatus()).isEqualTo(TransactionStatus.SUCCESS);

		BigDecimal balance = ledgerRepo.calculateBalance(wallet, LedgerEntryType.CREDIT, LedgerEntryType.DEBIT);
		assertThat(balance).isEqualByComparingTo("500");
	}

	@Test
	void duplicate_idempotency_key_should_return_same_transaction() {

		AppUser appUser = appUserRepo.save(TestData.user());
		Wallet wallet = walletRepo.save(TestData.wallet(appUser));

		WalletTransaction tx1 = transactionService.topUp(wallet.getId(), new BigDecimal("500"), "idem-topup", "REF123");

		WalletTransaction tx2 = transactionService.topUp(wallet.getId(), new BigDecimal("500"), "idem-topup", "REF123");

		assertThat(tx1.getId()).isEqualByComparingTo(tx2.getId());
	}

	@Test
	void concurrent_debits_should_not_overdraw_wallet() throws Exception {

		AppUser appUser = appUserRepo.save(TestData.user());
		Wallet wallet = walletRepo.save(TestData.wallet(appUser));

		transactionService.topUp(wallet.getId(), new BigDecimal("500"), "idem-init", null);

		ExecutorService executor = Executors.newFixedThreadPool(2);

		Callable<Void> debitTask = () -> {
			try {
				transactionService.debit(wallet.getId(), new BigDecimal("500"), UUID.randomUUID().toString(), null);
			} catch (Exception e) {
			}
			return null;
		};

		executor.invokeAll(List.of(debitTask, debitTask));
		executor.shutdown();

		BigDecimal balance = ledgerRepo.calculateBalance(wallet, LedgerEntryType.CREDIT, LedgerEntryType.DEBIT);
		assertThat(balance).isGreaterThanOrEqualTo(BigDecimal.ZERO);

	}

	@Test
	void transfer_should_move_money_atomically() {

		AppUser appUserFrom = appUserRepo.save(TestData.user());
		Wallet walletFrom = walletRepo.save(TestData.wallet(appUserFrom));
		AppUser appUserTo = appUserRepo.save(TestData.user());
		Wallet walletTo = walletRepo.save(TestData.wallet(appUserTo));

		transactionService.topUp(walletFrom.getId(), new BigDecimal("500"), "idem-init1234", "REF1234");

		transactionService.transfer(walletFrom.getId(), walletTo.getId(), new BigDecimal("300"), "idem-init4321",
				"REF12345");

		BigDecimal fromBalance = ledgerRepo.calculateBalance(walletFrom, LedgerEntryType.CREDIT, LedgerEntryType.DEBIT);
		BigDecimal toBalance = ledgerRepo.calculateBalance(walletTo, LedgerEntryType.CREDIT, LedgerEntryType.DEBIT);

		assertThat(fromBalance).isEqualByComparingTo("200");
		assertThat(toBalance).isEqualByComparingTo("300");
	}

}
