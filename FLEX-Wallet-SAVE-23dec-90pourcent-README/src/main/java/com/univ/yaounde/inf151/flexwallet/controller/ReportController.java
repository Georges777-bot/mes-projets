package com.univ.yaounde.inf151.flexwallet.controller;

import com.univ.yaounde.inf151.flexwallet.entity.Transaction;
import com.univ.yaounde.inf151.flexwallet.repository.TransactionRepository;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// FR-10 - Rapports quotidiens et mensuels
@RestController
@RequestMapping("/api/reports")
@CrossOrigin
public class ReportController {

    private final TransactionRepository transactionRepository;

    public ReportController(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @GetMapping("/daily")
    public Map<String, Object> daily() {
        LocalDate today = LocalDate.now();
        List<Transaction> list = transactionRepository.findAll().stream()
                .filter(t -> t.getCreatedAt() != null && t.getCreatedAt().toLocalDate().equals(today))
                .toList();
        return buildReport("daily", today.toString(), list);
    }

    @GetMapping("/monthly")
    public Map<String, Object> monthly() {
        YearMonth month = YearMonth.now();
        List<Transaction> list = transactionRepository.findAll().stream()
                .filter(t -> t.getCreatedAt() != null && YearMonth.from(t.getCreatedAt()).equals(month))
                .toList();
        return buildReport("monthly", month.toString(), list);
    }

    private Map<String, Object> buildReport(String type, String period, List<Transaction> list) {
        Map<String, BigDecimal> sourceByCurrency = new HashMap<>();
        BigDecimal totalFees = BigDecimal.ZERO;
        BigDecimal totalTaxes = BigDecimal.ZERO;
        BigDecimal totalCommissions = BigDecimal.ZERO;
        for (Transaction t : list) {
            if (t.getSourceAmount() != null && t.getSourceCurrency() != null) {
                sourceByCurrency.merge(t.getSourceCurrency(), t.getSourceAmount(), BigDecimal::add);
            }
            if (t.getTotalFee() != null) totalFees = totalFees.add(t.getTotalFee());
            if (t.getTaxAmount() != null) totalTaxes = totalTaxes.add(t.getTaxAmount());
            if (t.getCommissionAmount() != null) totalCommissions = totalCommissions.add(t.getCommissionAmount());
        }
        Map<String, Object> report = new HashMap<>();
        report.put("type", type);
        report.put("period", period);
        report.put("transactionCount", list.size());
        report.put("sourceAmountsByCurrency", sourceByCurrency);
        report.put("totalFees", totalFees);
        report.put("totalTaxes", totalTaxes);
        report.put("totalCommissions", totalCommissions);
        return report;
    }
}
