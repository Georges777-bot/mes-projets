package com.example.multicurrencywallet.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity representing a currency and its exchange rates
 */
@Entity
@Table(name = "currencies")
public class Currency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * ISO 4217 currency code (USD, EUR, CFA, etc.)
     */
    @Column(nullable = false, unique = true)
    private String code;

    /**
     * Currency name
     */
    @Column(nullable = false)
    private String name;

    /**
     * Symbol (e.g., $, €, FCFA)
     */
    @Column(nullable = false)
    private String symbol;

    /**
     * Decimal places for this currency
     */
    @Column(name = "decimal_places", nullable = false)
    private Integer decimalPlaces = 2;

    /**
     * Exchange rate to base currency (USD)
     */
    @Column(name = "exchange_rate_to_base", precision = 19, scale = 6)
    private BigDecimal exchangeRateToBase;

    /**
     * Last updated timestamp for rates
     */
    @Column(name = "last_updated", nullable = false)
    private LocalDateTime lastUpdated;

    // Constructors
    public Currency() {}

    public Currency(String code, String name, String symbol) {
        this.code = code;
        this.name = name;
        this.symbol = symbol;
        this.exchangeRateToBase = BigDecimal.ONE;
        this.lastUpdated = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    
    public void setId(Long id) { this.id = id; }
    
    public String getCode() { return code; }
    
    public void setCode(String code) { this.code = code; }
    
    public String getName() { return name; }
    
    public void setName(String name) { this.name = name; }
    
    public String getSymbol() { return symbol; }
    
    public void setSymbol(String symbol) { this.symbol = symbol; }
    
    public Integer getDecimalPlaces() { return decimalPlaces; }
    
    public void setDecimalPlaces(Integer decimalPlaces) { 
        this.decimalPlaces = decimalPlaces; 
    }
    
    public BigDecimal getExchangeRateToBase() { return exchangeRateToBase; }
    
    public void setExchangeRateToBase(BigDecimal exchangeRateToBase) { 
        this.exchangeRateToBase = exchangeRateToBase; 
        this.lastUpdated = LocalDateTime.now();
    }
    
    public LocalDateTime getLastUpdated() { return lastUpdated; }
    
    public void setLastUpdated(LocalDateTime lastUpdated) { 
        this.lastUpdated = lastUpdated; 
    }

    @Override
    public String toString() {
        return "Currency{" +
                "code='" + code + '\'' +
                ", name='" + name + '\'' +
                ", symbol='" + symbol + '\'' +
                ", exchangeRateToBase=" + exchangeRateToBase +
                '}';
    }
}
