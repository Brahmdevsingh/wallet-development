package com.wallet.system.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.wallet.system.domain.AppUser;
import com.wallet.system.domain.Wallet;
import com.wallet.system.domain.enums.WalletStatus;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, Long> {

	boolean existsByUser(AppUser user);

	List<Wallet> findByUser(AppUser user);

	Optional<Wallet> findByIdAndStatus(Long id, WalletStatus status);
}
