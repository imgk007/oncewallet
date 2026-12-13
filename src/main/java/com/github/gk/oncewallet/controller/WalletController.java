package com.github.gk.oncewallet.controller;

import com.github.gk.oncewallet.dto.WalletBalanceResponse;
import com.github.gk.oncewallet.service.WalletService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/wallets")
public class WalletController {

    private final WalletService service;

    public WalletController(WalletService service) {
        this.service = service;
    }

    @GetMapping("/check")
    public String output() {
        return "Hi, it works!";
    }

    @GetMapping("/{walletId}/balance")
    public WalletBalanceResponse viewBalance(@PathVariable Long walletId) {
        BigDecimal amount= service.viewBalance(walletId);
        return new WalletBalanceResponse(amount,"INR");
    }
}
