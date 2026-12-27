package com.example.multicurrencywallet.dto;

import java.math.BigDecimal;

/**
 * DTO for FX conversion operations
 */
public class CurrencyConversionDTO {

    private BigDecimal amountFromCurrency;
    private String fromCurrency;
    private String toCurrency;
    private BigDecimal exchangeRate;
    private BigDecimal convertedAmount;
    private BigDecimal fee;
    private BigDecimal tax;
    private BigDecimal totalDeduction;
    private boolean success;
    private String errorMessage;

    // Constructors
    public CurrencyConversionDTO() {}

    public CurrencyConversionDTO(BigDecimal amountFromCurrency, String fromCurrency, String toCurrency) {
        this.amountFromCurrency = amountFromCurrency;
        this.fromCurrency = fromCurrency;
        this.toCurrency = toCurrency;
    }

    // Getters and Setters
    public BigDecimal getAmountFromCurrency() { return amountFromCurrency; }
    
    public void setAmountFromCurrency(BigDecimal amountFromCurrency) { 
        this.amountFromCurrency = amountFromCurrency; 
    }
    
    public String getFromCurrency() { return fromCurrency; }
    
    public void setFromCurrency(String fromCurrency) { this.fromCurrency = fromCurrency; }
    
    public String getToCurrency() { return toCurrency; }
    
    public void setToCurrency(String toCurrency) { this.toCurrency = toCurrency; }
    
    public BigDecimal getExchangeRate() { return exchangeRate; }
    
    public void setExchangeRate(BigDecimal exchangeRate) { 
        this.exchangeRate = exchangeRate; 
    }
    
    public BigDecimal getConvertedAmount() { return convertedAmount; }
    
    public void setConvertedAmount(BigDecimal convertedAmount) { 
        this.convertedAmount = convertedAmount; 
    }
    
    public BigDecimal getFee() { return fee; }
    
    public void setFee(BigDecimal fee) { this.fee = fee; }
    
    public BigDecimal getTax() { return tax; }
    
    public void setTax(BigDecimal tax) { this.tax = tax; }
    
    public BigDecimal getTotalDeduction() { return totalDeduction; }
    
    public void setTotalDeduction(BigDecimal totalDeduction) { 
        this.totalDeduction = totalDeduction; 
    }
    
    public boolean isSuccess() { return success; }
    
    public void setSuccess(boolean success) { this.success = success; }
    
    public String getErrorMessage() { return errorMessage; }
    
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    @Override
    public String toString() {
        return "CurrencyConversionDTO{" +
                "amountFromCurrency=" + amountFromCurrency +
                ", fromCurrency='" + fromCurrency + '\'' +
                ", toCurrency='" + toCurrency + '\'' +
                ", exchangeRate=" + exchangeRate +
                ", convertedAmount=" + convertedAmount +
                '}';
    }
}
