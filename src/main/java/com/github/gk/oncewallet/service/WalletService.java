package com.github.gk.oncewallet.service;

import com.github.gk.oncewallet.dto.*;
import com.github.gk.oncewallet.exception.*;
import com.github.gk.oncewallet.model.EntryType;
import com.github.gk.oncewallet.model.LedgerEntry;
import com.github.gk.oncewallet.model.Wallet;
import com.github.gk.oncewallet.repository.LedgerEntryRepository;
import com.github.gk.oncewallet.repository.WalletRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.List;

@Service
public class WalletService {
    private static final int PAGE_SIZE = 25;
    private static final int HISTORY_YEARS = 2;

    private final WalletRepository walletRepository;
    private final LedgerEntryRepository ledgerEntryRepository;

    public WalletService(WalletRepository walletRepository, LedgerEntryRepository ledgerEntryRepository) {
        this.walletRepository = walletRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
    }

    public CreateWalletResponse createWallet(CreateWalletRequest request) {
        if(request.holderName()==null || request.holderName().isBlank())
            throw new InvalidHolderNameException();

        Wallet newWallet= new Wallet(request.holderName(), "INR");
        Wallet saved= walletRepository.save(newWallet);
        return new CreateWalletResponse(saved.getWalletId(), saved.getHolderName(), saved.getCurrency());
    }

    public WalletBalanceResponse getWalletBalance(Long walletId) {
        Wallet wallet= walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException(walletId));

        BigDecimal balance= ledgerEntryRepository.calculateBalance(walletId);
        return new WalletBalanceResponse(wallet.getHolderName(),balance,wallet.getCurrency());
    }

    public String addMoney(AddMoneyRequest request,Long walletId) {
        if (request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0)
            throw new InvalidAmountException(request.amount());
        if(walletRepository.findById(walletId).isEmpty())
            throw new WalletNotFoundException(walletId);

        LedgerEntry entry = new LedgerEntry(walletId, request.amount(), EntryType.CREDIT);
        ledgerEntryRepository.save(entry);

        return "Amount credited: " + request.amount();
    }
    @Transactional
    public String payMoney(PayMoneyRequest request, Long walletId) {
        if (request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0)
            throw new InvalidAmountException(request.amount());
        if(walletRepository.findWithLockByWalletId(walletId).isEmpty())
            throw new WalletNotFoundException(walletId);
        BigDecimal balance= ledgerEntryRepository.calculateBalance(walletId);
        if(balance.compareTo(request.amount()) < 0)
            throw new InsufficientFundException();

        LedgerEntry entry = new LedgerEntry(walletId, request.amount(), EntryType.DEBIT);
        ledgerEntryRepository.save(entry);

        return "Amount debited: " + request.amount();
    }

    public List<TransactionResponse> getRecentTransactions(Long walletId, int page) {
        if (page < 0)
            throw new InvalidPageException(page);

        if (!walletRepository.existsById(walletId))
            throw new WalletNotFoundException(walletId);

        Instant from = ZonedDateTime.now(ZoneOffset.UTC)
                .minusYears(HISTORY_YEARS)
                .toInstant();

        return ledgerEntryRepository
                .findByWalletIdAndCreatedAtGreaterThanEqualOrderByCreatedAtDescLedgerIdDesc(
                        walletId, from, PageRequest.of(page, PAGE_SIZE));
    }
}
