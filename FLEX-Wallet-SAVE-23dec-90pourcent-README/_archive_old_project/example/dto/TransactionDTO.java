package com.example.multicurrencywallet.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for Transaction operations
 */
public class TransactionDTO {

    private Long id;
    private String type;
    private BigDecimal amount;
    private String currency;
    private String status;
    private LocalDateTime transactionDate;
    private String description;
    
    // For conversion transactions only
    private BigDecimal convertedAmount;
    private String convertedCurrency;

    // Constructors
    public TransactionDTO() {}

    public TransactionDTO(String type, BigDecimal amount, String currency) {
        this.type = type;
        this.amount = amount;
        this.currency = currency;
        this.status = "PENDING";
        this.transactionDate = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    
    public void setId(Long id) { this.id = id; }
    
    public String getType() { return type; }
    
    public void setType(String type) { this.type = type; }
    
    public BigDecimal getAmount() { return amount; }
    
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    
    public String getCurrency() { return currency; }
    
    public void setCurrency(String currency) { this.currency = currency; }
    
    public String getStatus() { return status; }
    
    public void setStatus(String status) { 
        this.status = status; 
    }
    
    public LocalDateTime getTransactionDate() { return transactionDate; }
    
    public void setTransactionDate(LocalDateTime transactionDate) { 
        this.transactionDate = transactionDate; 
    }
    
    public String getDescription() { return description; }
    
    public void setDescription(String description) { this.description = description; }
    
    public BigDecimal getConvertedAmount() { return convertedAmount; }
    
    public void setConvertedAmount(BigDecimal convertedAmount) { 
        this.convertedAmount = convertedAmount; 
    }
    
    public String getConvertedCurrency() { return convertedCurrency; }
    
    public void setConvertedCurrency(String convertedCurrency) { 
        this.convertedCurrency = convertedCurrency; 
    }

    @Override
    public String toString() {
        return "TransactionDTO{" +
                "id=" + id +
                ", type='" + type + '\'' +
                ", amount=" + amount +
                ", currency='" + currency + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
