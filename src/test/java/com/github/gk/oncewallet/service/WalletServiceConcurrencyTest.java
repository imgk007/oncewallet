package com.github.gk.oncewallet.service;

import com.github.gk.oncewallet.dto.AddMoneyRequest;
import com.github.gk.oncewallet.model.Wallet;
import com.github.gk.oncewallet.repository.LedgerEntryRepository;
import com.github.gk.oncewallet.repository.WalletRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
public class WalletServiceConcurrencyTest {
    @Autowired
    private WalletService service;
    @Autowired
    private WalletRepository walletRepository;
    @Autowired
    private LedgerEntryRepository ledgerEntryRepository;

    @Test
    public void payMoney() {
        Wallet testWallet= walletRepository.save(new Wallet("App Test User", "INR"));
        Long testWalletId=testWallet.getWalletId();
        service.addMoney(new AddMoneyRequest(new BigDecimal("400.00")),testWalletId);
        BigDecimal balance=ledgerEntryRepository.calculateBalance(testWalletId);
        assertEquals(0, new BigDecimal("400.00").compareTo(balance));
    }

}
