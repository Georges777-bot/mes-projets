package com.example.multicurrencywallet.service;

import com.example.multicurrencywallet.model.Transaction;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Service for calculating transaction fees and withdrawal taxes
 */
@Service
public class FeeTaxService {

    private static final String BASE_CURRENCY = "USD";
    
    // Fee configuration (can be moved to application.properties)
    private static final double TRANSACTION_FEE_PERCENTAGE = 0.5; // 0.5%
    private static final double WITHDRAWAL_TAX_RATE = 2.0; // 2%
    private static final double DEPOSIT_TAX_RATE = 0.0; // No tax on deposits

    @Autowired
    private ExchangeRateService exchangeRateService;

    /**
     * Initialize fee and tax configuration on application startup
     */
    @PostConstruct
    public void initFeeConfiguration() {
        System.out.println("Fee/Tax configuration initialized:");
        System.out.println("- Transaction Fee: " + TRANSACTION_FEE_PERCENTAGE + "%");
        System.out.println("- Withdrawal Tax: " + WITHDRAWAL_TAX_RATE + "%");
        System.out.println("- Deposit Tax: " + DEPOSIT_TAX_RATE + "%");
    }

    /**
     * Calculate transaction fee for a given amount in base currency (USD)
     */
    public BigDecimal calculateTransactionFee(BigDecimal amountInBaseCurrency) {
        if (amountInBaseCurrency == null || amountInBaseCurrency.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal fee = amountInBaseCurrency.multiply(new BigDecimal(TRANSACTION_FEE_PERCENTAGE))
                .divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);

        // Minimum fee of $1.00
        if (fee.compareTo(BigDecimal.ONE) < 0) {
            return BigDecimal.ONE;
        }

        return fee;
    }

    /**
     * Calculate withdrawal tax for a given amount in base currency (USD)
     */
    public BigDecimal calculateWithdrawalTax(BigDecimal amountInBaseCurrency) {
        if (amountInBaseCurrency == null || amountInBaseCurrency.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal tax = amountInBaseCurrency.multiply(new BigDecimal(WITHDRAWAL_TAX_RATE))
                .divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);

        // Minimum tax of $0.50
        if (tax.compareTo(BigDecimal.valueOf(0.50)) < 0) {
            return BigDecimal.valueOf(0.50);
        }

        return tax;
    }

    /**
     * Calculate deposit tax for a given amount in base currency (USD)
     */
    public BigDecimal calculateDepositTax(BigDecimal amountInBaseCurrency) {
        // Currently no tax on deposits, but method provided for extensibility
        if (amountInBaseCurrency == null || amountInBaseCurrency.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal tax = amountInBaseCurrency.multiply(new BigDecimal(DEPOSIT_TAX_RATE))
                .divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);

        return tax;
    }

    /**
     * Calculate total deduction (fee + tax) for a transaction in base currency
     */
    public BigDecimal calculateTotalDeduction(BigDecimal amountInBaseCurrency, Transaction.Type type) {
        if (type == Transaction.Type.DEPOSIT) {
            // No fee on deposits currently
            return BigDecimal.ZERO;
        } else if (type == Transaction.Type.WITHDRAWAL) {
            // Fee + Withdrawal Tax
            return calculateTransactionFee(amountInBaseCurrency).add(calculateWithdrawalTax(amountInBaseCurrency));
        } else {
            // CONVERSION - only fee, no tax
            return calculateTransactionFee(amountInBaseCurrency);
        }
    }

    /**
     * Calculate net amount after fees and taxes in base currency
     */
    public BigDecimal calculateNetAmount(BigDecimal grossAmountInBaseCurrency, Transaction.Type type) {
        if (grossAmountInBaseCurrency == null || grossAmountInBaseCurrency.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal deduction = calculateTotalDeduction(grossAmountInBaseCurrency, type);
        return grossAmountInBaseCurrency.subtract(deduction);
    }

    /**
     * Calculate fee and tax for an amount in a specific currency (converts to base first)
     */
    public BigDecimal calculateFeeAndTaxForCurrency(BigDecimal amountInCurrency, String currencyCode, Transaction.Type type) {
        if (!exchangeRateService.hasCurrency(currencyCode)) {
            throw new IllegalArgumentException("Invalid currency code: " + currencyCode);
        }

        // Convert to base currency (USD) for fee/tax calculation
        BigDecimal amountInBase = exchangeRateService.convertAmount(amountInCurrency, currencyCode, BASE_CURRENCY);
        
        BigDecimal deduction = calculateTotalDeduction(amountInBase, type);

        return deduction;
    }

    /**
     * Get current transaction fee percentage
     */
    public double getTransactionFeePercentage() {
        return TRANSACTION_FEE_PERCENTAGE;
    }

    /**
     * Get current withdrawal tax rate
     */
    public double getWithdrawalTaxRate() {
        return WITHDRAWAL_TAX_RATE;
    }
}