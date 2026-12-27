package com.univ.yaounde.inf151.flexwallet.controller;

import com.univ.yaounde.inf151.flexwallet.entity.ExchangeRate;
import com.univ.yaounde.inf151.flexwallet.service.ExchangeRateService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.Map;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/exchange-rates")
@CrossOrigin
public class ExchangeRateController {

    private final ExchangeRateService exchangeRateService;

    public ExchangeRateController(ExchangeRateService exchangeRateService) {
        this.exchangeRateService = exchangeRateService;
    }

    /**
     * Récupère le taux de change entre deux devises.
     */
    @GetMapping
    public BigDecimal getRate(
            @RequestParam String from,
            @RequestParam String to) {
        return exchangeRateService.getRate(from, to);
    }

    @PostMapping
    public ExchangeRate updateRate(@RequestBody Map<String, Object> body) {
        String from = (String) body.get("from");
        String to = (String) body.get("to");
        BigDecimal rate = new BigDecimal(body.get("rate").toString());
        String updatedBy = body.getOrDefault("updatedBy", "admin").toString();
        return exchangeRateService.updateRate(from, to, rate, updatedBy);
    }

    /**
     * Convertit un montant d'une devise à une autre.
     */
    @GetMapping("/convert")
    public BigDecimal convert(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam BigDecimal amount) {
        return exchangeRateService.convert(amount, from, to);
    }
}