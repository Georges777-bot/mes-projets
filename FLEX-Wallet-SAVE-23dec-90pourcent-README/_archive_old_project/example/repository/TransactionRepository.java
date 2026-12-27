package com.example.multicurrencywallet.repository;

import com.example.multicurrencywallet.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Transaction entity
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * Find transactions by wallet ID
     */
    List<Transaction> findByWalletIdOrderByTransactionDateDesc(Long walletId);

    /**
     * Find all transactions ordered by transaction date descending
     */
    List<Transaction> findAllByOrderByTransactionDateDesc();

    /**
     * Count transactions by type (DEPOSIT, WITHDRAWAL, CONVERSION)
     */
    long countByType(String type);

    /**
     * Find total number of transactions for a wallet
     */
    long countByWalletId(Long walletId);

    /**
     * Check if any transaction exists for a specific wallet ID
     */
    boolean existsByWalletId(Long walletId);

    /**
     * Find the most recent transaction for a wallet
     */
    Optional<Transaction> findMostRecentByWalletIdOrderByTransactionDateDesc(Long walletId);

    /**
     * Find transactions by status (e.g., COMPLETED, FAILED)
     */
    List<Transaction> findByStatus(String status);

    /**
     * Find all completed transactions for a specific wallet
     */
    List<Transaction> findByWalletIdAndStatusOrderByTransactionDateDesc(Long walletId, String status);
}