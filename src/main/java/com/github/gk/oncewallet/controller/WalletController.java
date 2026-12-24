package com.github.gk.oncewallet.controller;

import com.github.gk.oncewallet.dto.*;
import com.github.gk.oncewallet.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/wallets")
@Tag(name="Wallet Endpoints", description = "Operations related to wallet")
public class WalletController {

    private final WalletService service;

    public WalletController(WalletService service) {
        this.service = service;
    }

    @GetMapping("/check")
    public String output() {
        return "Hi, it works!";
    }

    @PostMapping()
    @Operation(
            summary = "Create a new wallet",
            description = "Register a new wallet with zero balance"
    )
    @ResponseStatus(HttpStatus.CREATED)
    public CreateWalletResponse createWallet(@RequestBody CreateWalletRequest request) {
        return service.createWallet(request);
    }

    @GetMapping("/{walletId}/balance")
    @Operation(
            summary = "Get balance of wallet",
            description = "Wallet balance calculated by aggregating ledger entries"
    )
    public WalletBalanceResponse viewBalance(@PathVariable Long walletId) {
        return service.getWalletBalance(walletId);
    }

    @PostMapping("/{walletId}/credit")
    @Operation(
            summary = "Add money to wallet",
            description = "Adding money to the respective wallet based on their unique walletID"
    )
    public String addMoney(@RequestBody AddMoneyRequest request, @PathVariable Long walletId ) {
        return service.addMoney(request,walletId);
    }

    @PostMapping("/{walletId}/debit")
    @Operation(
            summary = "Paying money using wallet",
            description = "Paying money from the respective wallet based on their unique walletID"
    )
    public String payMoney(@RequestBody PayMoneyRequest request, @PathVariable Long walletId) {
        return service.payMoney(request,walletId);
    }

    @GetMapping("/{walletId}/transactions")
    @Operation(
            summary = "Get all transactions of wallet",
            description = "With wallet ID, we can call the service to get all the transactions"
    )
    public List<TransactionResponse> getWalletTransactions(@PathVariable Long walletId, @RequestParam(defaultValue = "0") int page) {
        return service.getRecentTransactions(walletId, page);
    }

}
