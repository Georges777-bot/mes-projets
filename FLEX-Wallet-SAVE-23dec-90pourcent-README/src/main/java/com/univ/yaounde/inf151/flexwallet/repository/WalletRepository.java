package com.univ.yaounde.inf151.flexwallet.repository;

import com.univ.yaounde.inf151.flexwallet.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, Long> {
  List<Wallet> findByUserId(Long userId);
  Optional<Wallet> findByUserIdAndCurrencyCode(Long userId, String currencyCode);
}