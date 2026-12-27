package com.example.multicurrencywallet.repository;

import com.example.multicurrencywallet.model.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Wallet entity
 */
@Repository
public interface WalletRepository extends JpaRepository<Wallet, Long> {

    /**
     * Find wallet by user ID
     */
    Optional<Wallet> findByUserId(String userId);

    /**
     * Find all wallets ordered by last updated date descending
     */
    List<Wallet> findAllOrderByLastUpdatedDesc();

    /**
     * Check if a wallet exists for a specific user
     */
    boolean existsByUserId(String userId);

    /**
     * Find wallet with the highest total balance in base currency
     */
    Optional<Wallet> findHighestBalanceByTotalBalanceInBaseCurrency();

    /**
     * Check if a wallet exists for a specific user and currency (boolean check)
     */
    boolean existsByUserIdAndCurrency(String userId, String currency);

    /**
     * Find wallet by user ID and currency
     */
    Optional<Wallet> findByUserIdAndCurrency(String userId, String currency);

    /**
     * Find the wallet with the highest balance for a specific user
     */
    Optional<Wallet> findHighestBalanceWalletByUserId(String userId);
}