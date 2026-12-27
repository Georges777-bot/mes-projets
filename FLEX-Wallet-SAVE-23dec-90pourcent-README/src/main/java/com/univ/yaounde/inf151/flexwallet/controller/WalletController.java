package com.univ.yaounde.inf151.flexwallet.controller;

import com.univ.yaounde.inf151.flexwallet.entity.Wallet;
import com.univ.yaounde.inf151.flexwallet.service.WalletService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/wallets")
@CrossOrigin
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    /**
     * Récupère la liste de tous les portefeuilles d'un utilisateur.
     */
    @GetMapping("/{userId}")
    public List<Wallet> getWalletsByUser(@PathVariable Long userId) {
        return walletService.getWalletsByUser(userId);
    }

    /**
     * Crée un nouveau portefeuille pour un utilisateur avec une devise donnée.
     */
    @PostMapping
    public Wallet createWallet(
            @RequestParam Long userId,
            @RequestParam String currency) {
        return walletService.createWallet(userId, currency);
    }

    /**
     * Récupère le solde d'un portefeuille pour un utilisateur et une devise donnée.
     */
    @GetMapping("/{userId}/balance")
    public BigDecimal getBalance(
            @PathVariable Long userId,
            @RequestParam String currency) {
        return walletService.getBalance(userId, currency);
    }
}