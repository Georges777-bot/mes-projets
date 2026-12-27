package com.example.multicurrencywallet.controller;

import com.example.multicurrencywallet.dto.TransactionDTO;
import com.example.multicurrencywallet.model.Transaction;
import com.example.multicurrencywallet.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * REST Controller for transaction operations (deposits, withdrawals, conversions)
 */
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    @Autowired
    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    /**
     * Process a deposit transaction
     */
    @PostMapping("/{walletId}/deposit")
    public ResponseEntity<TransactionDTO> processDeposit(
            @PathVariable Long walletId, 
            @RequestBody TransactionDTO depositDTO) {
        
        try {
            Transaction transaction = transactionService.processDeposit(
                    walletId, 
                    depositDTO.getAmount(), 
                    depositDTO.getCurrency());
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(convertToTransactionDTO(transaction));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Process a withdrawal transaction
     */
    @PostMapping("/{walletId}/withdrawal")
    public ResponseEntity<TransactionDTO> processWithdrawal(
            @PathVariable Long walletId, 
            @RequestBody TransactionDTO withdrawalDTO) {
        
        try {
            Transaction transaction = transactionService.processWithdrawal(
                    walletId, 
                    withdrawalDTO.getAmount(), 
                    withdrawalDTO.getCurrency());
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(convertToTransactionDTO(transaction));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Process a currency conversion transaction
     */
    @PostMapping("/{walletId}/conversion")
    public ResponseEntity<TransactionDTO> processConversion(
            @PathVariable Long walletId, 
            @RequestBody TransactionDTO conversionDTO) {
        
        try {
            Transaction transaction = transactionService.processConversion(
                    walletId, 
                    conversionDTO.getAmount(), 
                    conversionDTO.getFromCurrency(), 
                    conversionDTO.getToCurrency());
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(convertToTransactionDTO(transaction));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get all transactions for a specific wallet
     */
    @GetMapping("/{walletId}")
    public ResponseEntity<List<TransactionDTO>> getTransactionsByWalletId(@PathVariable Long walletId) {
        try {
            List<Transaction> transactions = transactionService.getTransactionsByWalletId(walletId);
            return ResponseEntity.ok(convertToTransactionDTOS(transactions));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get all transactions ordered by date descending
     */
    @GetMapping("/all")
    public ResponseEntity<List<TransactionDTO>> getAllTransactions() {
        try {
            List<Transaction> transactions = transactionService.getAllTransactions();
            return ResponseEntity.ok(convertToTransactionDTOS(transactions));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Count transactions by type for a wallet
     */
    @GetMapping("/{walletId}/count/{type}")
    public ResponseEntity<Long> countTransactionsByType(
            @PathVariable Long walletId, 
            @PathVariable String type) {
        
        try {
            long count = transactionService.countTransactionsByType(walletId, type);
            return ResponseEntity.ok(count);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get total number of transactions for a wallet
     */
    @GetMapping("/{walletId}/total")
    public ResponseEntity<Long> getTotalTransactionCount(@PathVariable Long walletId) {
        try {
            long count = transactionService.getTotalTransactionCount(walletId);
            return ResponseEntity.ok(count);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Find the most recent transaction for a wallet
     */
    @GetMapping("/{walletId}/recent")
    public ResponseEntity<TransactionDTO> getMostRecentTransaction(@PathVariable Long walletId) {
        try {
            Optional<Transaction> transactionOpt = transactionService.getMostRecentTransaction(walletId);
            
            if (transactionOpt.isPresent()) {
                return ResponseEntity.ok(convertToTransactionDTO(transactionOpt.get()));
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get all transactions by status (e.g., COMPLETED, FAILED)
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<TransactionDTO>> getTransactionsByStatus(@PathVariable String status) {
        try {
            List<Transaction> transactions = transactionService.getTransactionsByStatus(status);
            return ResponseEntity.ok(convertToTransactionDTOS(transactions));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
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
        dto.setStatus(transaction.getStatus());
        dto.setTransactionDate(transaction.getTransactionDate());
        
        return dto;
    }

    /**
     * Convert list of Transaction entities to DTOs
     */
    private List<TransactionDTO> convertToTransactionDTOS(List<Transaction> transactions) {
        if (transactions == null || transactions.isEmpty()) {
            return List.of();
        }
        
        return transactions.stream()
                .map(this::convertToTransactionDTO)
                .toList();
    }
}