package com.github.gk.oncewallet.repository;

import com.github.gk.oncewallet.dto.TransactionResponse;
import com.github.gk.oncewallet.model.LedgerEntry;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry,Long> {
    @Query(value = "SELECT COALESCE(SUM(CASE WHEN type = 'CREDIT' THEN amount ELSE -amount END), 0) AS balance\n" +
            "FROM ledger_entry\n" +
            "WHERE wallet_id = :walletId;", nativeQuery = true)
    BigDecimal calculateBalance(@Param("walletId") Long walletId);
    List<TransactionResponse> findByWalletIdAndCreatedAtGreaterThanEqualOrderByCreatedAtDescLedgerIdDesc(Long walletId, Instant from, Pageable pageable);
}
