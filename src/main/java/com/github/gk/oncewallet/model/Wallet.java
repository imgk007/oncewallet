package com.github.gk.oncewallet.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Wallet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long walletId;
    @Column(nullable = false)
    private String holderName;
    @Column(nullable = false)
    private String currency;

    public Wallet(String holderName, String currency) {
        this.holderName = holderName;
        this.currency = currency;
    }
}
