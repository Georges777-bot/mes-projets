package com.univ.yaounde.inf151.flexwallet.repository;

import com.univ.yaounde.inf151.flexwallet.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, Long> {
    Optional<Wallet> findByUserAndCurrencyCode(User user, String currencyCode);
    List<Wallet> findByUser(User user);
    Optional<Wallet> findByUserIdAndCurrencyCode(Long userId, String currencyCode);
}