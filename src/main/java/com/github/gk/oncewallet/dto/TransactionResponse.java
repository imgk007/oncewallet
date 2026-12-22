package com.github.gk.oncewallet.dto;

import com.github.gk.oncewallet.model.EntryType;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(Long ledgerId, BigDecimal amount, EntryType type, Instant createdAt) {}
