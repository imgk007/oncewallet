package com.github.gk.oncewallet.service;

import com.github.gk.oncewallet.dto.AddMoneyRequest;
import com.github.gk.oncewallet.dto.PayMoneyRequest;
import com.github.gk.oncewallet.dto.WalletBalanceResponse;
import com.github.gk.oncewallet.exception.InsufficientFundException;
import com.github.gk.oncewallet.exception.InvalidAmountException;
import com.github.gk.oncewallet.exception.WalletNotFoundException;
import com.github.gk.oncewallet.model.EntryType;
import com.github.gk.oncewallet.model.LedgerEntry;
import com.github.gk.oncewallet.model.Wallet;
import com.github.gk.oncewallet.repository.LedgerEntryRepository;
import com.github.gk.oncewallet.repository.WalletRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class WalletService {
    private final WalletRepository walletRepository;
    private final LedgerEntryRepository ledgerEntryRepository;

    public WalletService(WalletRepository walletRepository, LedgerEntryRepository ledgerEntryRepository) {
        this.walletRepository = walletRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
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

    public List<LedgerEntry> getRecentTransactions(Long walletId, int limit) {
        boolean walletStatus=walletRepository.findById(walletId).isEmpty();
        if(walletStatus)
            throw new WalletNotFoundException(walletId);
        return ledgerEntryRepository.findByWalletIdOrderByCreatedAtDesc(walletId,PageRequest.of(0,limit));
    }
}
