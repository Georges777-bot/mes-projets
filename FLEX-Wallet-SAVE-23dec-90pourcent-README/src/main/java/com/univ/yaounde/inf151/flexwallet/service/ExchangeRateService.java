package com.univ.yaounde.inf151.flexwallet.service;

import com.univ.yaounde.inf151.flexwallet.entity.ExchangeRate;
import com.univ.yaounde.inf151.flexwallet.repository.ExchangeRateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class ExchangeRateService {

    private final ExchangeRateRepository exchangeRateRepository;

    @Autowired
    public ExchangeRateService(ExchangeRateRepository exchangeRateRepository) {
        this.exchangeRateRepository = exchangeRateRepository;
    }

    /**
     * Initialise les taux de change par défaut pour la démo.
     * Taux simple : 1 XAF = 1.8 NGN, donc 1 USD ≈ 4200 NGN (si 1 USD = 55556 XAF)
     */
    @PostConstruct
    public void initExchangeRates() {
        // Ajouter les taux démo si n'existent pas déjà
        if (!exchangeRateRepository.findByFromCurrencyAndToCurrency("XAF", "NGN").isPresent()) {
            ExchangeRate rate = new ExchangeRate();
            rate.setFromCurrency("XAF");
            rate.setToCurrency("NGN");
            rate.setRate(new BigDecimal("1.8"));
            rate.setUpdatedBy("system");
            exchangeRateRepository.save(rate);
        }
        if (!exchangeRateRepository.findByFromCurrencyAndToCurrency("USD", "NGN").isPresent()) {
            ExchangeRate rate = new ExchangeRate();
            rate.setFromCurrency("USD");
            rate.setToCurrency("NGN");
            rate.setRate(new BigDecimal("1100"));
            rate.setUpdatedBy("system");
            exchangeRateRepository.save(rate);
        }
    }

    public BigDecimal getRate(String fromCurrency, String toCurrency) {
        if (fromCurrency.equals(toCurrency)) {
            return BigDecimal.ONE;
        }
        return exchangeRateRepository.findByFromCurrencyAndToCurrency(fromCurrency, toCurrency)
                .map(ExchangeRate::getRate)
                .orElseThrow(() -> new IllegalArgumentException("Taux introuvable"));
    }

    public BigDecimal convert(BigDecimal amount, String fromCurrency, String toCurrency) {
        return amount.multiply(getRate(fromCurrency, toCurrency));
    }

    public Optional<ExchangeRate> findEntity(String fromCurrency, String toCurrency) {
        return exchangeRateRepository.findByFromCurrencyAndToCurrency(fromCurrency, toCurrency);
    }

    public ExchangeRate updateRate(String fromCurrency, String toCurrency, BigDecimal rate, String updatedBy) {
        ExchangeRate exchangeRate = exchangeRateRepository.findByFromCurrencyAndToCurrency(fromCurrency, toCurrency)
                .orElseGet(ExchangeRate::new);
        exchangeRate.setFromCurrency(fromCurrency);
        exchangeRate.setToCurrency(toCurrency);
        exchangeRate.setRate(rate);
        exchangeRate.setEffectiveAt(LocalDateTime.now());
        exchangeRate.setUpdatedBy(updatedBy);
        return exchangeRateRepository.save(exchangeRate);
    }
}