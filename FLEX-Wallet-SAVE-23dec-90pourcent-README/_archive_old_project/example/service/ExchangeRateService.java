package com.example.multicurrencywallet.service;

import com.example.multicurrencywallet.model.Currency;
import com.example.multicurrencywallet.repository.CurrencyRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing currency exchange rates
 */
@Service
public class ExchangeRateService {

    private final CurrencyRepository currencyRepository;
    private static final String BASE_CURRENCY = "USD";

    @Autowired
    public ExchangeRateService(CurrencyRepository currencyRepository) {
        this.currencyRepository = currencyRepository;
    }

    /**
     * Initialize exchange rates on application startup
     */
    @PostConstruct
    public void initExchangeRates() {
        System.out.println("Initializing exchange rates...");
        // Default USD rate is 1.0
        Currency usd = new Currency();
        usd.setCode(BASE_CURRENCY);
        usd.setName("US Dollar");
        usd.setSymbol("$");
        usd.setExchangeRateToBase(BigDecimal.ONE);
        usd.setLastUpdated(java.time.LocalDateTime.now());
        currencyRepository.save(usd);

        // EUR to USD rate (approximately 1.08)
        Currency eur = new Currency();
        eur.setCode("EUR");
        eur.setName("Euro");
        eur.setSymbol("€");
        eur.setExchangeRateToBase(new BigDecimal("1.08"));
        eur.setLastUpdated(java.time.LocalDateTime.now());
        currencyRepository.save(eur);

        // CFA to USD rate (approximately 0.0002)
        Currency cfa = new Currency();
        cfa.setCode("CFA");
        cfa.setName("Central African CFA Franc");
        cfa.setSymbol("FCFA");
        cfa.setExchangeRateToBase(new BigDecimal("0.0002"));
        cfa.setLastUpdated(java.time.LocalDateTime.now());
        currencyRepository.save(cfa);

        System.out.println("Exchange rates initialized successfully!");
    }

    /**
     * Get exchange rate from one currency to another (to base currency)
     */
    public BigDecimal getRateFromCurrency(String fromCurrency, String toCurrency) {
        Optional<Currency> fromOpt = currencyRepository.findByCode(fromCurrency);
        Optional<Currency> toOpt = currencyRepository.findByCode(toCurrency);

        if (!fromOpt.isPresent() || !toOpt.isPresent()) {
            throw new IllegalArgumentException("Invalid currency code");
        }

        BigDecimal rateToBase = fromOpt.get().getExchangeRateToBase();
        BigDecimal baseRate = toOpt.get().getExchangeRateToBase();

        // Rate from A to B = (A to Base) / (B to Base)
        return rateToBase.divide(baseRate, 10, java.math.RoundingMode.HALF_UP);
    }

    /**
     * Get exchange rate between two currencies (to base currency)
     */
    public BigDecimal getRateBetweenCurrencies(String fromCurrency, String toCurrency) {
        return getRateFromCurrency(fromCurrency, toCurrency);
    }

    /**
     * Get the most recent exchange rate for a specific currency pair
     */
    public Optional<Currency> getMostRecentRate(String fromCurrency, String toCurrency) {
        return currencyRepository.findMostRecentByCode(fromCurrency, toCurrency);
    }

    /**
     * Calculate amount in target currency given source amount and rates
     */
    public BigDecimal convertAmount(BigDecimal amountInFromCurrency, String fromCurrency, String toCurrency) {
        if (fromCurrency.equals(toCurrency)) {
            return amountInFromCurrency;
        }

        // Convert from -> base -> to
        BigDecimal rateToBase = getRateFromCurrency(fromCurrency, BASE_CURRENCY);
        BigDecimal baseAmount = amountInFromCurrency.multiply(rateToBase);
        
        BigDecimal rateFromBase = getRateFromCurrency(BASE_CURRENCY, toCurrency);
        return baseAmount.divide(rateFromBase, 10, java.math.RoundingMode.HALF_UP);
    }

    /**
     * Get all available currencies
     */
    public List<Currency> getAllCurrencies() {
        return currencyRepository.findAllOrderByLastUpdatedDesc();
    }

    /**
     * Check if a currency exists
     */
    public boolean hasCurrency(String code) {
        return currencyRepository.existsByCode(code);
    }
}