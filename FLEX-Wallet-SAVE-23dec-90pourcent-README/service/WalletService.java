package com.univ.yaounde.inf151.flexwallet.service;

import com.univ.yaounde.inf151.flexwallet.entity.User;
import com.univ.yaounde.inf151.flexwallet.entity.Wallet;
import com.univ.yaounde.inf151.flexwallet.repository.UserRepository;
import com.univ.yaounde.inf151.flexwallet.repository.WalletRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final UserService userService;

    @Autowired
    public WalletService(WalletRepository walletRepository, UserService userService) {
        this.walletRepository = walletRepository;
        this.userService = userService;
    }

    public Wallet getOrCreateWallet(Long userId, String currencyCode) {
        Optional<Wallet> optionalWallet = walletRepository.findByUserIdAndCurrencyCode(userId, currencyCode);
        
        if (optionalWallet.isPresent()) {
            return optionalWallet.get();
        }

        User user = userService.findById(userId);
        Wallet wallet = new Wallet();
        wallet.setUser(user);
        wallet.setCurrencyCode(currencyCode);
        wallet.setBalance(BigDecimal.ZERO);

        return walletRepository.save(wallet);
    }

    public List<Wallet> getWalletsByUser(Long userId) {
        User user = userService.findById(userId);
        return walletRepository.findByUser(user);
    }

    @Transactional
    public Wallet creditWallet(Long userId, String currencyCode, BigDecimal amount) {
        Wallet wallet = getOrCreateWallet(userId, currencyCode);
        wallet.setBalance(wallet.getBalance().add(amount));
        return walletRepository.save(wallet);
    }

    @Transactional
    public Wallet debitWallet(Long userId, String currencyCode, BigDecimal amount) {
        Wallet wallet = getOrCreateWallet(userId, currencyCode);
        
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Solde insuffisant");
        }

        wallet.setBalance(wallet.getBalance().subtract(amount));
        return walletRepository.save(wallet);
    }
}