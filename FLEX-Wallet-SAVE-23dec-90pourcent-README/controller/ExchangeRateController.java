package com.univ.yaounde.inf151.flexwallet.controller;

import java.util.Map;
import java.math.BigDecimal;
import com.univ.yaounde.inf151.flexwallet.entity.ExchangeRate;
import com.univ.yaounde.inf151.flexwallet.service.ExchangeRateService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/api/rates")
@CrossOrigin(origins = "*")
public class ExchangeRateController {

    private final ExchangeRateService exchangeRateService;

    public ExchangeRateController(ExchangeRateService exchangeRateService) {
        this.exchangeRateService = exchangeRateService;
    }

    @GetMapping("/{from}/{to}")
    public BigDecimal getRate(@PathVariable String from, @PathVariable String to) {
        return exchangeRateService.getRate(from, to);
    }

    @PostMapping("/update")
    public ExchangeRate updateRate(@RequestBody Map<String, String> body) {
        return exchangeRateService.updateRate(body.get("fromCurrency"), body.get("toCurrency"), new BigDecimal(body.get("rate")), body.get("updatedBy"));
    }
}