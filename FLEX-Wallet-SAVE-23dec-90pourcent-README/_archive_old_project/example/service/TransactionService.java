package com.example.multicurrencywallet.service;

import com.example.multicurrencywallet.dto.TransactionDTO;
import com.example.multicurrencywallet.model.Transaction;
import com.example.multicurrencywallet.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service for handling wallet transactions (deposits, withdrawals, conversions)
 */
@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final ExchangeRateService exchangeRateService;
    private final FeeTaxService feeTaxService;

    @Autowired
    public TransactionService(TransactionRepository transactionRepository, 
                              ExchangeRateService exchangeRateService,
                              FeeTaxService feeTaxService) {
        this.transactionRepository = transactionRepository;
        this.exchangeRateService = exchangeRateService;
        this.feeTaxService = feeTaxService;
    }

    /**
     * Process a deposit transaction
     */
    public Transaction processDeposit(Long walletId, BigDecimal amountInCurrency, String currency) {
        if (amountInCurrency == null || amountInCurrency.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invalid deposit amount");
        }

        // Check if wallet exists using TransactionRepository.findById(walletId)
        Optional<Transaction> transactionOpt = transactionRepository.findById(walletId);
        
        if (!transactionOpt.isPresent()) {
            throw new IllegalArgumentException("Wallet not found: " + walletId);
        }

        Transaction transaction = new Transaction();
        transaction.setWalletId(walletId);
        transaction.setType(Transaction.Type.DEPOSIT.toString());
        transaction.setAmount(amountInCurrency);
        transaction.setCurrency(currency);
        transaction.setCreatedAt(LocalDateTime.now());

        return transactionRepository.save(transaction);
    }

    /**
     * Process a withdrawal transaction
     */
    public Transaction processWithdrawal(Long walletId, BigDecimal amountInBaseCurrency) {
        if (amountInBaseCurrency == null || amountInBaseCurrency.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invalid withdrawal amount");
        }

        // Check if wallet exists using TransactionRepository.findById(walletId)
        Optional<Transaction> transactionOpt = transactionRepository.findById(walletId);
        
        if (!transactionOpt.isPresent()) {
            throw new IllegalArgumentException("Wallet not found: " + walletId);
        }

        Transaction transaction = new Transaction();
        transaction.setWalletId(walletId);
        transaction.setType(Transaction.Type.WITHDRAWAL.toString());
        transaction.setAmount(amountInBaseCurrency);
        transaction.setCreatedAt(LocalDateTime.now());

        return transactionRepository.save(transaction);
    }

    /**
     * Process a currency conversion transaction
     */
    public Transaction processConversion(Long walletId, BigDecimal amountFromCurrency, 
                                        String fromCurrency, String toCurrency) {
        if (amountFromCurrency == null || amountFromCurrency.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invalid conversion amount");
        }

        // Check if wallet exists using TransactionRepository.findById(walletId)
        Optional<Transaction> transactionOpt = transactionRepository.findById(walletId);
        
        if (!transactionOpt.isPresent()) {
            throw new IllegalArgumentException("Wallet not found: " + walletId);
        }

        // Get exchange rate from ExchangeRateService
        BigDecimal amountInToCurrency = exchangeRateService.convert(amountFromCurrency, fromCurrency, toCurrency);

        Transaction transaction = new Transaction();
        transaction.setWalletId(walletId);
        transaction.setType(Transaction.Type.CONVERSION.toString());
        transaction.setAmount(amountFromCurrency);
        transaction.setFromCurrency(fromCurrency);
        transaction.setToCurrency(toCurrency);
        transaction.setConvertedAmount(amountInToCurrency);
        transaction.setCreatedAt(LocalDateTime.now());

        return transactionRepository.save(transaction);
    }

    /**
     * Get all transactions for a specific wallet
     */
    public List<Transaction> getTransactionsByWalletId(Long walletId) {
        // Check if wallet exists using TransactionRepository.findById(walletId)
        Optional<Transaction> transactionOpt = transactionRepository.findById(walletId);
        
        if (!transactionOpt.isPresent()) {
            throw new IllegalArgumentException("Wallet not found: " + walletId);
        }

        return transactionRepository.findByWalletIdOrderByCreatedAtDesc();
    }

    /**
     * Get a single transaction by ID
     */
    public Transaction getTransactionById(Long transactionId) {
        // Check if transaction exists using TransactionRepository.findById(transactionId)
        Optional<Transaction> transactionOpt = transactionRepository.findById(transactionId);
        
        if (!transactionOpt.isPresent()) {
            throw new IllegalArgumentException("Transaction not found: " + transactionId);
        }

        return transactionOpt.get();
    }

    /**
     * Convert Transaction entity to DTO
     */
    private TransactionDTO convertToTransactionDTO(Transaction transaction) {
        if (transaction == null) {
            return null;
        }
        
        TransactionDTO dto = new TransactionDTO();
        dto.setId(transaction.getId());
        dto.setWalletId(transaction.getWalletId());
        dto.setType(transaction.getType());
        dto.setAmount(transaction.getAmount());
        dto.setCurrency(transaction.getCurrency());
        dto.setFromCurrency(transaction.getFromCurrency());
        dto.setToCurrency(transaction.getToCurrency());
        dto.setConvertedAmount(transaction.getConvertedAmount());
        dto.setCreatedAt(transaction.getCreatedAt());

        return dto;
    }
}