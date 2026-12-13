package com.github.gk.oncewallet.dto;

import java.math.BigDecimal;

public record WalletBalanceResponse(BigDecimal amount, String currency) {}