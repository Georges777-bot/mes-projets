package com.univ.yaounde.inf151.flexwallet.service;

import com.univ.yaounde.inf151.flexwallet.entity.Transaction;
import com.univ.yaounde.inf151.flexwallet.entity.User;
import com.univ.yaounde.inf151.flexwallet.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final WalletService walletService;
    private final ExchangeRateService exchangeRateService;
    private final UserService userService;

    @Autowired
    public TransactionService(TransactionRepository transactionRepository,
                              WalletService walletService,
                              ExchangeRateService exchangeRateService,
                              UserService userService) {
        this.transactionRepository = transactionRepository;
        this.walletService = walletService;
        this.exchangeRateService = exchangeRateService;
        this.userService = userService;
    }

 @Transactional
public Transaction transfer(Long senderUserId, Long receiverUserId, String sourceCurrency, String targetCurrency, BigDecimal sourceAmount) {
    var sender = userService.findById(senderUserId).orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé"));
    var receiver = userService.findById(receiverUserId).orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé"));

    // 1. Compte gelé - FR-12
    if (String.valueOf(sender.getStatus()).equalsIgnoreCase("FROZEN") || String.valueOf(receiver.getStatus()).equalsIgnoreCase("FROZEN")) {
        throw new IllegalArgumentException("Compte gelé, transfert refusé");
    }

    // 2. TAUX - RG-01
    BigDecimal rate = exchangeRateService.getRate(sourceCurrency, targetCurrency);
    BigDecimal targetAmount = sourceAmount.multiply(rate);

    // 3. FRAIS - RG-02 : 2,5% + 100 XAF
    BigDecimal percentageFee = sourceAmount.multiply(new BigDecimal("0.025"));
    BigDecimal fixedFee = new BigDecimal("100");
    BigDecimal totalFee = percentageFee.add(fixedFee);

    // 4. TAXE - RG-03 : 19,25% des frais
    BigDecimal taxRate = new BigDecimal("0.1925");
    BigDecimal taxAmount = totalFee.multiply(taxRate);

    // 5. DÉBIT TOTAL - RG-04
    BigDecimal senderDebit = sourceAmount.add(totalFee).add(taxAmount);
    BigDecimal receiverCredit = targetAmount;

    // 6. DÉBIT + CRÉDIT - atomique grâce à @Transactional
    // On débite le TOTAL, pas juste le montant
    walletService.debitWallet(senderUserId, sourceCurrency, senderDebit);
    walletService.creditWallet(receiverUserId, targetCurrency, targetAmount);

    Transaction transaction = new Transaction();
    transaction.setSenderUser(sender);
    transaction.setReceiverUser(receiver);
    transaction.setTransactionType("TRANSFER");
    transaction.setStatus("COMPLETED");
    transaction.setCreatedAt(LocalDateTime.now());
    transaction.setSourceCurrency(sourceCurrency);
    transaction.setTargetCurrency(targetCurrency);
    transaction.setSourceAmount(sourceAmount);
    transaction.setTargetAmount(targetAmount);

    // 7. ON ENREGISTRE TOUT - FR-09
    // Si une de ces lignes devient rouge, mets-la en commentaire, c'est que le nom du setter est différent chez toi
    try {
        if (!sourceCurrency.equals(targetCurrency)) { exchangeRateService.findEntity(sourceCurrency, targetCurrency).ifPresent(transaction::setExchangeRateUsed); }
        transaction.setPercentageFee(new BigDecimal("2.5"));
        transaction.setFixedFee(fixedFee);
        transaction.setTotalFee(totalFee);
        transaction.setTaxRate(taxRate);
        transaction.setTaxAmount(taxAmount);
        transaction.setSenderDebit(senderDebit);
        transaction.setReceiverCredit(receiverCredit);
    } catch (Exception e) {
        // On ne bloque pas le transfert si un setter n'existe pas
    }

    return transactionRepository.save(transaction);
}

    // FR-08 - Commission marchand 1%
    @Transactional
    public Transaction merchantPayment(Long senderUserId, Long merchantUserId, String sourceCurrency, String targetCurrency, BigDecimal sourceAmount) {
        var sender = userService.findById(senderUserId).orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé"));
        var merchant = userService.findById(merchantUserId).orElseThrow(() -> new IllegalArgumentException("Marchand non trouvé"));
        if (String.valueOf(sender.getStatus()).equalsIgnoreCase("FROZEN") || String.valueOf(merchant.getStatus()).equalsIgnoreCase("FROZEN")) {
            throw new IllegalArgumentException("Compte gelé, paiement refusé");
        }
        BigDecimal rate = exchangeRateService.getRate(sourceCurrency, targetCurrency);
        BigDecimal targetAmount = sourceAmount.multiply(rate);
        BigDecimal percentageFee = sourceAmount.multiply(new BigDecimal("0.025"));
        BigDecimal fixedFee = new BigDecimal("100");
        BigDecimal totalFee = percentageFee.add(fixedFee);
        BigDecimal taxRate = new BigDecimal("0.1925");
        BigDecimal taxAmount = totalFee.multiply(taxRate);
        BigDecimal senderDebit = sourceAmount.add(totalFee).add(taxAmount);
        BigDecimal commissionRate = new BigDecimal("0.01");
        BigDecimal commissionAmount = targetAmount.multiply(commissionRate);
        BigDecimal receiverCredit = targetAmount.subtract(commissionAmount);
        walletService.debitWallet(senderUserId, sourceCurrency, senderDebit);
        walletService.creditWallet(merchantUserId, targetCurrency, receiverCredit);
        Transaction transaction = new Transaction();
        transaction.setSenderUser(sender);
        transaction.setReceiverUser(merchant);
        transaction.setTransactionType("MERCHANT_PAYMENT");
        transaction.setStatus("COMPLETED");
        transaction.setCreatedAt(LocalDateTime.now());
        transaction.setSourceCurrency(sourceCurrency);
        transaction.setTargetCurrency(targetCurrency);
        transaction.setSourceAmount(sourceAmount);
        transaction.setTargetAmount(targetAmount);
        if (!sourceCurrency.equals(targetCurrency)) { exchangeRateService.findEntity(sourceCurrency, targetCurrency).ifPresent(transaction::setExchangeRateUsed); }
        transaction.setPercentageFee(new BigDecimal("2.5"));
        transaction.setFixedFee(fixedFee);
        transaction.setTotalFee(totalFee);
        transaction.setTaxRate(taxRate);
        transaction.setTaxAmount(taxAmount);
        transaction.setCommissionRate(commissionRate);
        transaction.setCommissionAmount(commissionAmount);
        transaction.setSenderDebit(senderDebit);
        transaction.setReceiverCredit(receiverCredit);
        return transactionRepository.save(transaction);
    }

    @Transactional
    public Transaction deposit(Long userId, String currency, BigDecimal amount) {
        User user = userService.findById(userId).orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé"));

        // On crédite le wallet de l'utilisateur (simulation d'un dépôt externe)
        walletService.creditWallet(userId, currency, amount);

        Transaction transaction = new Transaction();
        transaction.setSenderUser(user);
        transaction.setReceiverUser(user);
        transaction.setTransactionType("DEPOSIT");
        transaction.setStatus("COMPLETED");
        transaction.setCreatedAt(LocalDateTime.now());
        transaction.setSourceCurrency(currency);
        transaction.setTargetCurrency(currency);
        transaction.setSourceAmount(amount);
        transaction.setTargetAmount(amount);
        transaction.setTargetAmount(amount);

        return transactionRepository.save(transaction);
    }

    @Transactional
    public Transaction withdraw(Long userId, String currency, BigDecimal amount) {
        User user = userService.findById(userId).orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé"));

        // On débite le wallet de l'utilisateur (simulation d'un retrait externe)
        walletService.debitWallet(userId, currency, amount);

        Transaction transaction = new Transaction();
        transaction.setSenderUser(user);
        transaction.setReceiverUser(user);
        transaction.setTransactionType("WITHDRAW");
        transaction.setStatus("COMPLETED");
        transaction.setCreatedAt(LocalDateTime.now());
        transaction.setSourceCurrency(currency);
        transaction.setTargetCurrency(currency);
        transaction.setSourceAmount(amount);
        transaction.setTargetAmount(amount);

        return transactionRepository.save(transaction);
    }

    @Transactional(readOnly = true)
    public List<Transaction> getTransactionsByUser(Long userId) {
        return transactionRepository.findBySenderUserIdOrReceiverUserId(userId);
    }
}