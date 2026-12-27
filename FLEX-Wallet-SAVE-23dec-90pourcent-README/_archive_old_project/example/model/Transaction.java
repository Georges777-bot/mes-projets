package com.example.multicurrencywallet.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity representing a transaction in the wallet system
 */
@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Reference to the wallet
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wallet_id", nullable = false)
    private Wallet wallet;

    /**
     * Transaction type: DEPOSIT, WITHDRAWAL, CONVERSION
     */
    @Column(nullable = false)
    private String type;

    /**
     * Amount in the transaction currency
     */
    @Column(name = "amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    /**
     * Currency of the transaction
     */
    @Column(nullable = false)
    private String currency;

    /**
     * Transaction status: PENDING, COMPLETED, FAILED
     */
    @Column(name = "status", nullable = false)
    private String status = "PENDING";

    /**
     * Description/memo of the transaction
     */
    @Column(length = 500)
    private String description;

    /**
     * Transaction timestamp
     */
    @Column(name = "transaction_date", nullable = false)
    private LocalDateTime transactionDate;

    // Constructors
    public Transaction() {}

    public Transaction(String type, BigDecimal amount, String currency) {
        this.type = type;
        this.amount = amount;
        this.currency = currency;
        this.status = "PENDING";
        this.transactionDate = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    
    public void setId(Long id) { this.id = id; }
    
    public Wallet getWallet() { return wallet; }
    
    public void setWallet(Wallet wallet) { this.wallet = wallet; }
    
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
    
    public String getDescription() { return description; }
    
    public void setDescription(String description) { this.description = description; }
    
    public LocalDateTime getTransactionDate() { return transactionDate; }
    
    public void setTransactionDate(LocalDateTime transactionDate) { 
        this.transactionDate = transactionDate; 
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + id +
                ", type='" + type + '\'' +
                ", amount=" + amount +
                ", currency='" + currency + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
