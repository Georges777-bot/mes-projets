package com.univ.yaounde.inf151.flexwallet.controller;

import com.univ.yaounde.inf151.flexwallet.entity.Transaction;
import com.univ.yaounde.inf151.flexwallet.service.TransactionService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/{userId}")
    public List<Transaction> getTransactionsByUser(@PathVariable Long userId) {
        return transactionService.getTransactionsByUser(userId);
    }

    @PostMapping("/transfer")
    public Transaction transfer(@RequestBody Map<String, Object> body) {
        Long senderUserId = ((Number) body.get("senderUserId")).longValue();
        Long receiverUserId = ((Number) body.get("receiverUserId")).longValue();
        String sourceCurrency = (String) body.get("sourceCurrency");
        String targetCurrency = (String) body.get("targetCurrency");
        BigDecimal sourceAmount = new BigDecimal(body.get("sourceAmount").toString());
        return transactionService.transfer(senderUserId, receiverUserId, sourceCurrency, targetCurrency, sourceAmount);
    }


    // FR-08
    @PostMapping("/merchant-payment")
    public Transaction merchantPayment(@RequestBody Map<String, Object> body) {
        Long senderUserId = ((Number) body.get("senderUserId")).longValue();
        Long merchantUserId = ((Number) body.get("merchantUserId")).longValue();
        String sourceCurrency = (String) body.get("sourceCurrency");
        String targetCurrency = (String) body.get("targetCurrency");
        BigDecimal sourceAmount = new BigDecimal(body.get("sourceAmount").toString());
        return transactionService.merchantPayment(senderUserId, merchantUserId, sourceCurrency, targetCurrency, sourceAmount);
    }

    @PostMapping("/deposit")
    public Transaction deposit(@RequestBody Map<String, Object> body) {
        Long userId = ((Number) body.get("userId")).longValue();
        String currency = (String) body.get("currency");
        BigDecimal amount = new BigDecimal(body.get("amount").toString());
        return transactionService.deposit(userId, currency, amount);
    }

    @PostMapping("/withdraw")
    public Transaction withdraw(@RequestBody Map<String, Object> body) {
        Long userId = ((Number) body.get("userId")).longValue();
        String currency = (String) body.get("currency");
        BigDecimal amount = new BigDecimal(body.get("amount").toString());
        return transactionService.withdraw(userId, currency, amount);
    }
}
