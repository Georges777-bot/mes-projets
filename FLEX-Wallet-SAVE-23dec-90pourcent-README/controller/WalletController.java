package com.univ.yaounde.inf151.flexwallet.controller;

import java.util.List;
import java.util.Map;
import java.math.BigDecimal;
import com.univ.yaounde.inf151.flexwallet.entity.Wallet;
import com.univ.yaounde.inf151.flexwallet.service.WalletService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/api/wallets")
@CrossOrigin(origins = "*")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping("/user/{userId}")
    public List<Wallet> getWallets(@PathVariable Long userId) {
        return walletService.getWalletsByUser(userId);
    }

    @PostMapping("/credit")
    public Wallet credit(@RequestBody Map<String, String> body) {
        return walletService.creditWallet(Long.parseLong(body.get("userId")), body.get("currencyCode"), new BigDecimal(body.get("amount")));
    }

    @PostMapping("/debit")
    public Wallet debit(@RequestBody Map<String, String> body) {
        return walletService.debitWallet(Long.parseLong(body.get("userId")), body.get("currencyCode"), new BigDecimal(body.get("amount")));
    }
}