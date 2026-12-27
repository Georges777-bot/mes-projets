package com.univ.yaounde.inf151.flexwallet.repository;

import com.univ.yaounde.inf151.flexwallet.entity.ExchangeRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExchangeRateRepository extends JpaRepository<ExchangeRate, Long> {
    Optional<ExchangeRate> findByFromCurrencyAndToCurrency(String fromCurrency, String toCurrency);
    Optional<ExchangeRate> findTopByFromCurrencyAndToCurrencyOrderByEffectiveAtDesc(String fromCurrency, String toCurrency);
    List<ExchangeRate> findByFromCurrency(String fromCurrency);
}