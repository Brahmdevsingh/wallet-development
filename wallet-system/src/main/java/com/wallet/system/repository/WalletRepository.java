package com.wallet.system.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.wallet.system.domain.AppUser;
import com.wallet.system.domain.Wallet;
import com.wallet.system.domain.enums.WalletStatus;

import jakarta.persistence.LockModeType;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, Long> {

	boolean existsByUser(AppUser user);

	List<Wallet> findByUser(AppUser user);

	/**
	 * This method was unsafe and concurrency was not achieved
	 * 
	 * @param id
	 * @param status
	 * @return
	 */
	Optional<Wallet> findByIdAndStatus(Long id, WalletStatus status);

	/**
	 * This method is unsafe with concurrency achieved
	 * 
	 * @param id
	 * @param status
	 * @return
	 */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
			Select w from Wallet w where w.id = :id and w.status = :status
			""")
	Optional<Wallet> findByIdAndStatusForUpdate(@Param("id") Long id, @Param("status") WalletStatus status);
}
