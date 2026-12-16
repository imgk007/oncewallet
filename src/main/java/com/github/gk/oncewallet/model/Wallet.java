package com.github.gk.oncewallet.model;

import jakarta.persistence.*;

@Entity
public class Wallet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long walletId;

    @Column(nullable = false)
    private String holderName;

    @Column(nullable = false)
    private String currency;

    public Long getWalletId() {
        return walletId;
    }

    public String getHolderName() {
        return holderName;
    }

    public String getCurrency() {
        return currency;
    }
}
