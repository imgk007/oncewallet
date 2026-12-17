package com.github.gk.oncewallet.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LedgerEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long ledgerId;
    @Column(nullable = false)
    private Long walletId;
    @Column(nullable = false, precision = 19, scale=2)
    private BigDecimal amount;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EntryType type;
    private Instant createdAt;

    public LedgerEntry(Long walletId, BigDecimal amount, EntryType type) {
        this.walletId = walletId;
        this.amount = amount;
        this.type = type;
        this.createdAt = Instant.now();
    }
}
