package com.example.multicurrencywallet.service;

import com.example.multicurrencywallet.dto.WalletDTO;
import com.example.multicurrencywallet.model.Wallet;
import com.example.multicurrencywallet.repository.WalletRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing wallet operations (create, update balance, etc.)
 */
@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final ExchangeRateService exchangeRateService;
    private final FeeTaxService feeTaxService;

    @Autowired
    public WalletService(WalletRepository walletRepository, 
                         ExchangeRateService exchangeRateService,
                         FeeTaxService feeTaxService) {
        this.walletRepository = walletRepository;
        this.exchangeRateService = exchangeRateService;
        this.feeTaxService = feeTaxService;
    }

    /**
     * Create a new wallet for a user using WalletRepository.existsByUserIdAndCurrency
     */
    public Wallet createWallet(String userId, String walletName, String baseCurrency) {
        if (userId == null || walletName == null || baseCurrency == null) {
            throw new IllegalArgumentException("Invalid parameters for wallet creation");
        }

        // Check if wallet already exists for this user using WalletRepository.existsByUserIdAndCurrency
        boolean exists = walletRepository.existsByUserIdAndCurrency(userId, baseCurrency);
        
        if (exists) {
            throw new IllegalArgumentException("Wallet already exists for this user with the same currency");
        }

        Wallet wallet = new Wallet();
        wallet.setUserId(userId);
        wallet.setWalletName(walletName);
        wallet.setBaseCurrency(baseCurrency);
        wallet.setTotalBalance(BigDecimal.ZERO);
        wallet.setLastUpdated(LocalDateTime.now());

        return walletRepository.save(wallet);
    }

    /**
     * Get all wallets for a specific user using WalletRepository.findByUserId
     */
    public List<Wallet> getWalletsByUserId(String userId) {
        // Check if user exists first using WalletRepository.existsByUserId
        boolean userExists = walletRepository.existsByUserId(userId);
        
        if (!userExists) {
            throw new IllegalArgumentException("User not found");
        }

        return walletRepository.findAllOrderByLastUpdatedDesc();
    }

    /**
     * Update the total balance of a wallet (used after deposits/withdrawals/conversions)
     */
    public Wallet updateBalance(Long walletId, BigDecimal amountInBaseCurrency, String operationType) {
        // Check if wallet exists using WalletRepository.findById(walletId)
        Optional<Wallet> walletOpt = walletRepository.findById(walletId);
        
        if (!walletOpt.isPresent()) {
            throw new IllegalArgumentException("Wallet not found");
        }

        Wallet wallet = walletOpt.get();
        BigDecimal currentBalance = wallet.getTotalBalance();
        BigDecimal newBalance;

        // Update balance based on operation type
        switch (operationType) {
            case "DEPOSIT":
                newBalance = currentBalance.add(amountInBaseCurrency);
                break;
            case "WITHDRAWAL":
                if (amountInBaseCurrency.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new IllegalArgumentException("Invalid withdrawal amount");
                }
                newBalance = currentBalance.subtract(amountInBaseCurrency);
                break;
            default:
                throw new IllegalArgumentException("Unknown operation type: " + operationType);
        }

        // Ensure balance doesn't go negative
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Insufficient funds");
        }

        wallet.setTotalBalance(newBalance);
        wallet.setLastUpdated(LocalDateTime.now());

        return walletRepository.save(wallet);
    }

    /**
     * Get the wallet with the highest balance for a user using WalletRepository.findHighestBalanceWalletByUserId
     */
    public Optional<Wallet> getHighestBalanceWallet(String userId) {
        // Check if user exists first using WalletRepository.existsByUserId
        boolean userExists = walletRepository.existsByUserId(userId);
        
        if (!userExists) {
            throw new IllegalArgumentException("User not found");
        }

        return walletRepository.findHighestBalanceWalletByUserId(userId);
    }

    /**
     * Get all wallets ordered by last updated date descending using WalletRepository.findAllOrderByLastUpdatedDesc
     */
    public List<Wallet> getAllWallets() {
        return walletRepository.findAllOrderByLastUpdatedDesc();
    }

    /**
     * Check if a wallet exists for a specific user and currency using WalletRepository.existsByUserIdAndCurrency
     */
    public boolean hasWallet(String userId) {
        // Check if user exists first using WalletRepository.existsByUserId
        boolean userExists = walletRepository.existsByUserId(userId);
        
        if (!userExists) {
            throw new IllegalArgumentException("User not found");
        }

        return walletRepository.existsByUserIdAndCurrency(userId, null);
    }

    /**
     * Get the most recent transaction for a wallet using WalletRepository.findById(walletId)
     */
    public Optional<Wallet> getMostRecentTransaction(Long walletId) {
        // Check if wallet exists using WalletRepository.findById(walletId)
        Optional<Wallet> walletOpt = walletRepository.findById(walletId);
        
        if (!walletOpt.isPresent()) {
            throw new IllegalArgumentException("Wallet not found");
        }

        return walletOpt;
    }

    /**
     * Convert Wallet entity to DTO
     */
    private WalletDTO convertToWalletDTO(Wallet wallet) {
        if (wallet == null) {
            return null;
        }
        
        WalletDTO dto = new WalletDTO();
        dto.setId(wallet.getId());
        dto.setUserId(wallet.getUserId());
        dto.setWalletName(wallet.getWalletName());
        dto.setBaseCurrency(wallet.getBaseCurrency());
        dto.setTotalBalance(wallet.getTotalBalance());
        dto.setLastUpdated(wallet.getLastUpdated());
        
        return dto;
    }
}