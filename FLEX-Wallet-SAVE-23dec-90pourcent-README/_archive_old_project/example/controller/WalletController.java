package com.example.multicurrencywallet.controller;

import com.example.multicurrencywallet.dto.WalletDTO;
import com.example.multicurrencywallet.model.Wallet;
import com.example.multicurrencywallet.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * REST Controller for wallet operations
 */
@RestController
@RequestMapping("/api/wallets")
public class WalletController {

    private final WalletService walletService;

    @Autowired
    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    /**
     * Create a new wallet for a user
     */
    @PostMapping
    public ResponseEntity<WalletDTO> createWallet(
            @RequestBody @Valid WalletDTO walletDTO) {
        
        try {
            Wallet wallet = walletService.createWallet(
                    walletDTO.getUserId(), 
                    walletDTO.getWalletName(), 
                    walletDTO.getBaseCurrency());
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(convertToWalletDTO(wallet));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get all wallets for a specific user
     */
    @GetMapping("/{userId}")
    public ResponseEntity<List<WalletDTO>> getWalletsByUserId(@PathVariable String userId) {
        try {
            List<Wallet> wallets = walletService.getWalletsByUserId(userId);
            return ResponseEntity.ok(wallets.stream()
                    .map(this::convertToWalletDTO)
                    .toList());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get a specific wallet by ID
     */
    @GetMapping("/{walletId}")
    public ResponseEntity<WalletDTO> getWalletById(@PathVariable Long walletId) {
        try {
            Optional<Wallet> walletOpt = walletService.getHighestBalanceWallet(String.valueOf(walletId));
            
            if (!walletOpt.isPresent()) {
                return ResponseEntity.notFound().build();
            }
            
            Wallet wallet = walletOpt.get();
            return ResponseEntity.ok(convertToWalletDTO(wallet));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get all wallets ordered by last updated date descending
     */
    @GetMapping
    public ResponseEntity<List<WalletDTO>> getAllWallets() {
        try {
            List<Wallet> wallets = walletService.getAllWallets();
            return ResponseEntity.ok(wallets.stream()
                    .map(this::convertToWalletDTO)
                    .toList());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get the wallet with the highest balance for a user
     */
    @GetMapping("/{userId}/highest-balance")
    public ResponseEntity<WalletDTO> getHighestBalanceWallet(@PathVariable String userId) {
        try {
            Optional<Wallet> walletOpt = walletService.getHighestBalanceWallet(userId);
            
            if (!walletOpt.isPresent()) {
                return ResponseEntity.notFound().build();
            }
            
            Wallet wallet = walletOpt.get();
            return ResponseEntity.ok(convertToWalletDTO(wallet));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get the most recent transaction for a wallet
     */
    @GetMapping("/{walletId}/transactions")
    public ResponseEntity<WalletDTO> getMostRecentTransaction(@PathVariable Long walletId) {
        try {
            Optional<Wallet> walletOpt = walletService.getMostRecentTransaction(walletId);
            
            if (!walletOpt.isPresent()) {
                return ResponseEntity.notFound().build();
            }
            
            Wallet wallet = walletOpt.get();
            return ResponseEntity.ok(convertToWalletDTO(wallet));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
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