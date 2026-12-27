package com.univ.yaounde.inf151.flexwallet.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_user_id", nullable = false)
    private User senderUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_user_id", nullable = false)
    private User receiverUser;

    @Column(name = "transaction_type", length = 50, nullable = false)
    private String transactionType;

    @Column(precision = 19, scale = 2, nullable = false)
    private BigDecimal sourceAmount;

    @Column(name = "source_currency_code", length = 3, nullable = false)
    private String sourceCurrency;

    @Column(precision = 19, scale = 2, nullable = false)
    private BigDecimal targetAmount;

    @Column(name = "target_currency_code", length = 3, nullable = false)
    private String targetCurrency;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exchange_rate_id")
    private ExchangeRate exchangeRateUsed;

    @Column(precision = 19, scale = 2)
    private BigDecimal percentageFee;

    @Column(precision = 10, scale = 6)
    private BigDecimal fixedFee;

    @Column(precision = 19, scale = 2)
    private BigDecimal totalFee;

    @Column(precision = 19, scale = 2)
    private BigDecimal taxAmount;

    @Column(precision = 10, scale = 4)
    private BigDecimal commissionRate;

    @Column(precision = 19, scale = 2)
    private BigDecimal commissionAmount;

    @Column(precision = 10, scale = 4)
    private BigDecimal taxRate;

    @Column(name = "sender_debit", precision = 19, scale = 2)
    private BigDecimal senderDebit;

    @Column(name = "receiver_credit", precision = 19, scale = 2)
    private BigDecimal receiverCredit;

    @Column(name = "status", length = 50, nullable = false)
    private String status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public Transaction() {
        this.status = "PENDING";
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getSenderUser() { return senderUser; }
    public void setSenderUser(User senderUser) { this.senderUser = senderUser; }

    public User getReceiverUser() { return receiverUser; }
    public void setReceiverUser(User receiverUser) { this.receiverUser = receiverUser; }

    public String getTransactionType() { return transactionType; }
    public void setTransactionType(String transactionType) { this.transactionType = transactionType; }

    public BigDecimal getSourceAmount() { return sourceAmount; }
    public void setSourceAmount(BigDecimal sourceAmount) {
        if (sourceAmount == null || sourceAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Montant invalide.");
        }
        this.sourceAmount = sourceAmount.setScale(2, RoundingMode.HALF_UP);
    }

    public String getSourceCurrency() { return sourceCurrency; }
    public void setSourceCurrency(String sourceCurrency) { this.sourceCurrency = sourceCurrency; }

    public BigDecimal getTargetAmount() { return targetAmount; }
    public void setTargetAmount(BigDecimal targetAmount) {
        if (targetAmount == null || targetAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Montant invalide.");
        }
        this.targetAmount = targetAmount.setScale(2, RoundingMode.HALF_UP);
    }

    public String getTargetCurrency() { return targetCurrency; }
    public void setTargetCurrency(String targetCurrency) { this.targetCurrency = targetCurrency; }

    public ExchangeRate getExchangeRateUsed() { return exchangeRateUsed; }
    public void setExchangeRateUsed(ExchangeRate exchangeRateUsed) { this.exchangeRateUsed = exchangeRateUsed; }

    public BigDecimal getPercentageFee() { return percentageFee; }
    public void setPercentageFee(BigDecimal percentageFee) {
        if (percentageFee == null || percentageFee.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Taux de commission invalide.");
        }
        this.percentageFee = percentageFee.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getFixedFee() { return fixedFee; }
    public void setFixedFee(BigDecimal fixedFee) {
        if (fixedFee == null || fixedFee.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Frais fixes invalide.");
        }
        this.fixedFee = fixedFee.setScale(6, RoundingMode.HALF_UP);
    }

    public BigDecimal getTotalFee() { return totalFee; }
    public void setTotalFee(BigDecimal totalFee) {
        if (totalFee == null || totalFee.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Frais totaux invalide.");
        }
        this.totalFee = totalFee.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getTaxRate() { return taxRate; }
    public void setTaxRate(BigDecimal taxRate) {
        if (taxRate == null || taxRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Taux d'impôt invalide.");
        }
        this.taxRate = taxRate.setScale(4, RoundingMode.HALF_UP);
    }

    public BigDecimal getTaxAmount() { return taxAmount; }
    public void setTaxAmount(BigDecimal taxAmount) {
        if (taxAmount == null || taxAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Montant d'impôt invalide.");
        }
        this.taxAmount = taxAmount.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getCommissionRate() { return commissionRate; }
    public void setCommissionRate(BigDecimal commissionRate) {
        if (commissionRate == null || commissionRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Taux de commission invalide.");
        }
        this.commissionRate = commissionRate.setScale(4, RoundingMode.HALF_UP);
    }

    public BigDecimal getCommissionAmount() { return commissionAmount; }
    public void setCommissionAmount(BigDecimal commissionAmount) {
        if (commissionAmount == null || commissionAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Montant de commission invalide.");
        }
        this.commissionAmount = commissionAmount.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getSenderDebit() { return senderDebit; }
    public void setSenderDebit(BigDecimal senderDebit) {
        if (senderDebit == null || senderDebit.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Débiteur invalide.");
        }
        this.senderDebit = senderDebit.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getReceiverCredit() { return receiverCredit; }
    public void setReceiverCredit(BigDecimal receiverCredit) {
        if (receiverCredit == null || receiverCredit.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Créditeur invalide.");
        }
        this.receiverCredit = receiverCredit.setScale(2, RoundingMode.HALF_UP);
    }

    public String getStatus() { return status; }
    public void setStatus(String status) {
        if (!"PENDING".equals(status) && !"COMPLETED".equals(status) && !"FAILED".equals(status)) {
            throw new IllegalArgumentException("Statut invalide.");
        }
        this.status = status;
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}