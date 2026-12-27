package com.univ.yaounde.inf151.flexwallet.controller;

import java.util.List;
import java.util.Map;
import java.math.BigDecimal;
import com.univ.yaounde.inf151.flexwallet.entity.Transaction;
import com.univ.yaounde.inf151.flexwallet.service.TransactionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/transfer")
    public Transaction transfer(@RequestBody Map<String, String> body) {
        return transactionService.transfer(Long.parseLong(body.get("senderUserId")), Long.parseLong(body.get("receiverUserId")), body.get("sourceCurrency"), body.get("targetCurrency"), new BigDecimal(body.get("sourceAmount")));
    }

    @GetMapping("/user/{userId}")
    public List<Transaction> getByUser(@PathVariable Long userId) {
        return transactionService.getTransactionsByUser(userId);
    }
}