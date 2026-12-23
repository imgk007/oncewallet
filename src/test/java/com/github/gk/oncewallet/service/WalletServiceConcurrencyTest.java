package com.github.gk.oncewallet.service;

import com.github.gk.oncewallet.dto.AddMoneyRequest;
import com.github.gk.oncewallet.dto.PayMoneyRequest;
import com.github.gk.oncewallet.exception.InsufficientFundException;
import com.github.gk.oncewallet.model.Wallet;
import com.github.gk.oncewallet.repository.LedgerEntryRepository;
import com.github.gk.oncewallet.repository.WalletRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
public class WalletServiceConcurrencyTest {
    @Autowired
    private WalletService service;
    @Autowired
    private WalletRepository walletRepository;
    @Autowired
    private LedgerEntryRepository ledgerEntryRepository;

    @Test
    public void twoPaymentsAtSameTime_onlyOneSucceeds() throws Exception {
        Wallet wallet = walletRepository.save(new Wallet("Concurrency Test User", "INR"));
        Long walletId = wallet.getWalletId();
        service.addMoney(new AddMoneyRequest(new BigDecimal("500.00")), walletId);

        CountDownLatch startSignal = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        Callable<String> payment = () -> {
            startSignal.await();
            service.payMoney(new PayMoneyRequest(new BigDecimal("300.00")), walletId);
            return "SUCCESS";
        };

        Future<String> first = executor.submit(payment);
        Future<String> second = executor.submit(payment);

        startSignal.countDown();

        int successes = 0;
        int rejections = 0;
        for (Future<String> result : List.of(first, second)) {
            try {
                result.get();
                successes++;
            } catch (ExecutionException e) {
                if (e.getCause() instanceof InsufficientFundException) {
                    rejections++;
                } else {
                    throw e;
                }
            }
        }
        executor.shutdown();

        assertEquals(1, successes);
        assertEquals(1, rejections);
        BigDecimal balance = ledgerEntryRepository.calculateBalance(walletId);
        assertEquals(0, new BigDecimal("200.00").compareTo(balance));
    }
}
