package com.github.gk.oncewallet.repository;

import com.github.gk.oncewallet.model.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WalletRepository extends JpaRepository<Wallet, Long> {
}
