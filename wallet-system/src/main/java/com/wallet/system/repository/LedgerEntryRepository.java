package com.wallet.system.repository;

import java.math.BigDecimal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.wallet.system.domain.LedgerEntry;
import com.wallet.system.domain.Wallet;
import com.wallet.system.domain.enums.LedgerEntryType;

@Repository
public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {

	@Query("""
					SELECT COALESCE(SUM(
					CASE
					   WHEN le.entryType = :credit THEN le.amount
					   WHEN le.entryType = :debit THEN -le.amount
					   ELSE 0
					END
				),0)
			    FROM LedgerEntry le
			    WHERE le.wallet = :wallet
			""")
	BigDecimal calculateBalance(@Param("wallet") Wallet wallet, @Param("credit") LedgerEntryType credit,
			@Param("debit") LedgerEntryType debit);
}
