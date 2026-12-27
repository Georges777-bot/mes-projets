package com.example.multicurrencywallet.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for Wallet operations
 */
public class WalletDTO {

    private Long id;
    private String userId;
    private String walletName;
    private String baseCurrency;
    private BigDecimal totalBalance;
    private LocalDateTime createdAt;
    private LocalDateTime lastUpdated;

    // Constructors
    public WalletDTO() {}

    public WalletDTO(String userId, String walletName) {
        this.userId = userId;
        this.walletName = walletName;
        this.baseCurrency = "USD";
        this.totalBalance = BigDecimal.ZERO;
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
    }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getLastUpdated() { return lastUpdated; }
    
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }

    @Override
    public String toString() {
        return "WalletDTO{" +
                "id=" + id +
                ", userId='" + userId + '\'' +
                ", walletName='" + walletName + '\'' +
                ", baseCurrency='" + baseCurrency + '\'' +
                ", totalBalance=" + totalBalance +
                '}';
    }
}
