package com.example.multicurrencywallet.repository;

import com.example.multicurrencywallet.model.Currency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Currency entity
 */
@Repository
public interface CurrencyRepository extends JpaRepository<Currency, Long> {

    /**
     * Find currency by code (e.g., USD, EUR)
     */
    Optional<Currency> findByCode(String code);

    /**
     * Find all currencies with exchange rate to base currency >= 1.0
     */
    List<Currency> findAllByExchangeRateToBaseGreaterThanEquals(BigDecimal exchangeRate);

    /**
     * Check if a specific currency exists
     */
    boolean existsByCode(String code);

    /**
     * Find the most recent exchange rate for a currency pair (fromCurrency -> toCurrency)
     */
    Optional<Currency> findMostRecentByCode(String fromCurrency, String toCurrency);

    /**
     * Find all currencies ordered by last updated date descending
     */
    List<Currency> findAllOrderByLastUpdatedDesc();
}