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

    @PostConstruct
    public void initExchangeRates() {
        addRateIfAbsent("XAF", "NGN", "1.8");
        addRateIfAbsent("NGN", "XAF", "0.55");
        addRateIfAbsent("XAF", "USD", "0.0016");
        addRateIfAbsent("USD", "XAF", "625");
        addRateIfAbsent("XAF", "EUR", "0.001524");
        addRateIfAbsent("EUR", "XAF", "656");
        addRateIfAbsent("USD", "NGN", "1100");
        addRateIfAbsent("NGN", "USD", "0.0009");
        addRateIfAbsent("EUR", "USD", "1.05");
        addRateIfAbsent("USD", "EUR", "0.95");
        addRateIfAbsent("EUR", "NGN", "1155");
        addRateIfAbsent("NGN", "EUR", "0.00086");
    }

    private void addRateIfAbsent(String from, String to, String rate) {
        if (!exchangeRateRepository.findByFromCurrencyAndToCurrency(from, to).isPresent()) {
            ExchangeRate r = new ExchangeRate();
            r.setFromCurrency(from);
            r.setToCurrency(to);
            r.setRate(new BigDecimal(rate));
            r.setUpdatedBy("system");
            exchangeRateRepository.save(r);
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
