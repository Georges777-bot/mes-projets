package com.example.multicurrencywallet.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity representing a Digital Wallet with multi-currency support
 */
@Entity
@Table(name = "wallets")
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * User identifier (email or username)
     */
    @Column(nullable = false, unique = true)
    private String userId;

    /**
     * Wallet name/description
     */
    @Column(nullable = false)
    private String walletName;

    /**
     * Base currency of the wallet (default: USD)
     */
    @Column(nullable = false)
    private String baseCurrency = "USD";

    /**
     * Total balance in base currency
     */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal totalBalance;

    /**
     * Last updated timestamp
     */
    @Column(name = "last_updated", nullable = false)
    private LocalDateTime lastUpdated;

    // Constructors
    public Wallet() {}

    public Wallet(String userId, String walletName) {
        this.userId = userId;
        this.walletName = walletName;
        this.baseCurrency = "USD";
        this.totalBalance = BigDecimal.ZERO;
        this.lastUpdated = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    
    public void setId(Long id) { this.id = id; }
    
    public String getUserId() { return userId; }
    
    public void setUserId(String userId) { this.userId = userId; }
    
    public String getWalletName() { return walletName; }
    
    public void setWalletName(String walletName) { this.walletName = walletName; }
    
    public String getBaseCurrency() { return baseCurrency; }
    
    public void setBaseCurrency(String baseCurrency) { this.baseCurrency = baseCurrency; }
    
    public BigDecimal getTotalBalance() { return totalBalance; }
    
    public void setTotalBalance(BigDecimal totalBalance) { 
        this.totalBalance = totalBalance; 
        this.lastUpdated = LocalDateTime.now();
    }
    
    public LocalDateTime getLastUpdated() { return lastUpdated; }
    
    public void setLastUpdated(LocalDateTime lastUpdated) { 
        this.lastUpdated = lastUpdated; 
    }

    @Override
    public String toString() {
        return "Wallet{" +
                "id=" + id +
                ", userId='" + userId + '\'' +
                ", walletName='" + walletName + '\'' +
                ", baseCurrency='" + baseCurrency + '\'' +
                ", totalBalance=" + totalBalance +
                '}';
    }
}
