package com.github.gk.oncewallet.dto;

import java.math.BigDecimal;

public record WalletBalanceResponse(String holderName, BigDecimal amount, String currency) {}