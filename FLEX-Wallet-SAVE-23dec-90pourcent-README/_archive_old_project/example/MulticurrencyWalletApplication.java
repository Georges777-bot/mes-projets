package com.example.multicurrencywallet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Application Class for Multi-Currency Digital Wallet System
 * 
 * Features:
 * - Multi-currency wallet management (USD, EUR, CFA, etc.)
 * - Foreign exchange conversion with dynamic rates
 * - Transaction processing (deposits, withdrawals, conversions)
 * - Fee and tax calculation
 * - Reporting and analytics
 */
@SpringBootApplication
public class MulticurrencyWalletApplication {

    public static void main(String[] args) {
        SpringApplication.run(MulticurrencyWalletApplication.class, args);
    }
}