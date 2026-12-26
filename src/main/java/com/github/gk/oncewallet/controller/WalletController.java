package com.github.gk.oncewallet.controller;

import com.github.gk.oncewallet.dto.*;
import com.github.gk.oncewallet.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
            summary = "Pay money using the wallet",
            description = "Debits the wallet. The wallet row is locked while the balance is checked."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Amount debited"),
            @ApiResponse(responseCode = "400", description = "Amount is missing, zero or negative"),
            @ApiResponse(responseCode = "404", description = "Wallet not found"),
            @ApiResponse(responseCode = "422", description = "Insufficient funds")
    })
    public String payMoney(@RequestBody PayMoneyRequest request, @PathVariable Long walletId) {
        return service.payMoney(request,walletId);
    }

    @GetMapping("/{walletId}/transactions")
    @Operation(
            summary = "Get a page of recent transactions",
            description = "Returns 25 transactions per page, newest first, from the last 2 years"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Page of transactions (empty list if the page is past the end)"),
            @ApiResponse(responseCode = "400", description = "Page number is negative"),
            @ApiResponse(responseCode = "404", description = "Wallet not found")
    })
    public List<TransactionResponse> getWalletTransactions(
            @PathVariable Long walletId,
            @Parameter(description = "Page number, starting at 0. A negative value returns 400.")
            @RequestParam(defaultValue = "0") int page) {
        return service.getRecentTransactions(walletId, page);
    }

}
