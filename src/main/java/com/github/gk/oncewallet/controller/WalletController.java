package com.github.gk.oncewallet.controller;

import com.github.gk.oncewallet.dto.AddMoneyRequest;
import com.github.gk.oncewallet.dto.PayMoneyRequest;
import com.github.gk.oncewallet.dto.TransactionResponse;
import com.github.gk.oncewallet.dto.WalletBalanceResponse;
import com.github.gk.oncewallet.model.LedgerEntry;
import com.github.gk.oncewallet.service.WalletService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
        return service.getWalletBalance(walletId);
    }

    @PostMapping("/{walletId}/credit")
    public String addMoney(@RequestBody AddMoneyRequest request, @PathVariable Long walletId ) {
        return service.addMoney(request,walletId);
    }

    @PostMapping("/{walletId}/debit")
    public String payMoney(@RequestBody PayMoneyRequest request, @PathVariable Long walletId) {
        return service.payMoney(request,walletId);
    }

    @GetMapping("/{walletId}/transactions")
    public List<TransactionResponse> getWalletTransactions(@PathVariable Long walletId, @RequestParam(defaultValue = "0") int page) {
        return service.getRecentTransactions(walletId, page);
    }

}
