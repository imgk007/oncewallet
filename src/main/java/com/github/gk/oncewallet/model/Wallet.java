package com.github.gk.oncewallet.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Wallet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long walletId;
    @Column(nullable = false)
    private String holderName;
    @Column(nullable = false)
    private String currency;
}
