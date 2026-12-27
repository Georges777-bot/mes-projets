package com.univ.yaounde.inf151.flexwallet.service;

import com.univ.yaounde.inf151.flexwallet.entity.User;
import com.univ.yaounde.inf151.flexwallet.entity.Wallet;
import com.univ.yaounde.inf151.flexwallet.repository.UserRepository;
import com.univ.yaounde.inf151.flexwallet.repository.WalletRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class WalletService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;

    public WalletService(UserRepository userRepository, WalletRepository walletRepository) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
    }

    /**
     * Crée un portefeuille pour un utilisateur avec une devise donnée.
     * Si le portefeuille n'existe pas déjà pour cette devise, il est créé avec balance = 0.
     * @param userId L'ID de l'utilisateur
     * @param currency Code de la devise (ex: "XAF", "USD")
     * @return Le Wallet créé ou existant
     */
    public Wallet createWallet(Long userId, String currency) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé"));

        Optional<Wallet> existingWalletOptional = walletRepository.findByUserIdAndCurrencyCode(userId, currency);
        
        if (existingWalletOptional.isPresent()) {
            Wallet wallet = existingWalletOptional.get();
            return wallet; // Retourne le portefeuille existant sans modifier le solde
        }

        Wallet wallet = new Wallet();
        wallet.setUser(user);
        wallet.setCurrencyCode(currency);
        wallet.setBalance(BigDecimal.ZERO); // Solde initial à 0
        
        return walletRepository.save(wallet);
    }

    /**
     * Récupère tous les portefeuilles d'un utilisateur.
     * @param userId L'ID de l'utilisateur
     * @return Liste des Wallets de l'utilisateur
     */
    public List<Wallet> getWalletsByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé"));

        return walletRepository.findByUserId(userId);
    }

    /**
     * Récupère le solde d'un portefeuille pour un utilisateur et une devise donnée.
     * @param userId L'ID de l'utilisateur
     * @param currency Code de la devise (ex: "XAF", "USD")
     * @return Le solde du portefeuille
     */
    /**
     * Débite un portefeuille.
     * @param userId L'ID de l'utilisateur
     * @param currency Code de la devise
     * @param amount Montant à déduire
     */
    public void debitWallet(Long userId, String currency, BigDecimal amount) {
        Wallet wallet = createWallet(userId, currency);
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Solde insuffisant. Solde: " + wallet.getBalance() + " " + currency + ", demande: " + amount + " " + currency);
        }
        wallet.setBalance(wallet.getBalance().subtract(amount));
        walletRepository.save(wallet);
    }

    /**
     * Crédite un portefeuille.
     * @param userId L'ID de l'utilisateur
     * @param currency Code de la devise
     * @param amount Montant à ajouter
     */
    public void creditWallet(Long userId, String currency, BigDecimal amount) {
        Wallet wallet = createWallet(userId, currency);
        wallet.setBalance(wallet.getBalance().add(amount));
        walletRepository.save(wallet);
    }

    public BigDecimal getBalance(Long userId, String currency) {
        Wallet wallet = createWallet(userId, currency); // Cela crée le wallet si n'existe pas
        return wallet.getBalance();
    }
}