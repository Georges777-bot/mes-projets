package com.univ.yaounde.inf151.flexwallet.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Table(name = "exchange_rates")
public class ExchangeRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "from_currency", length = 3, nullable = false)
    private String fromCurrency;

    @Column(name = "to_currency", length = 3, nullable = false)
    private String toCurrency;

    @Column(precision = 10, scale = 6, nullable = false)
    private BigDecimal rate;

    @Column(name = "effective_at")
    private LocalDateTime effectiveAt;

    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    public ExchangeRate() {
        this.effectiveAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFromCurrency() { return fromCurrency; }
    public void setFromCurrency(String fromCurrency) { this.fromCurrency = fromCurrency; }

    public String getToCurrency() { return toCurrency; }
    public void setToCurrency(String toCurrency) { this.toCurrency = toCurrency; }

    public BigDecimal getRate() { return rate; }
    public void setRate(BigDecimal rate) {
        if (rate == null || rate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Taux de change invalide.");
        }
        this.rate = rate.setScale(6, RoundingMode.HALF_UP);
    }

    public LocalDateTime getEffectiveAt() { return effectiveAt; }
    public void setEffectiveAt(LocalDateTime effectiveAt) { this.effectiveAt = effectiveAt; }

    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }

    public BigDecimal calculateTargetAmount(BigDecimal sourceAmount) {
        if (sourceAmount == null || sourceAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Montant invalide.");
        }
        return sourceAmount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }
}