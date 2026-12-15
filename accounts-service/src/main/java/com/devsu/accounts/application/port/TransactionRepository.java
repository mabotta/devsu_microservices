package com.devsu.accounts.application.port;

import com.devsu.accounts.domain.model.FinancialTransaction;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TransactionRepository {
    FinancialTransaction save(FinancialTransaction transaction);
    Optional<FinancialTransaction> findById(UUID transactionId);
    Optional<FinancialTransaction> findByIdempotencyKey(UUID idempotencyKey);
    Page<FinancialTransaction> findPageByAccountsAndDateRange(
            List<UUID> accountIds, Instant start, Instant end, Pageable pageable);
    Page<FinancialTransaction> findAll(Pageable pageable);
    Page<FinancialTransaction> findByAccountIds(List<UUID> accountIds, Pageable pageable);
    Page<FinancialTransaction> findByAccountIdsAndDateRange(
            List<UUID> accountIds, Instant start, Instant end, Pageable pageable);
    Page<FinancialTransaction> findByDateRange(Instant start, Instant end, Pageable pageable);
}
