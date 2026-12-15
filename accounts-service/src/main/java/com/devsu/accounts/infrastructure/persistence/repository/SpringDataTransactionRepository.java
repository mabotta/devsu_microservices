package com.devsu.accounts.infrastructure.persistence.repository;

import com.devsu.accounts.infrastructure.persistence.entity.FinancialTransactionEntity;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataTransactionRepository extends JpaRepository<FinancialTransactionEntity, UUID> {
    Optional<FinancialTransactionEntity> findByIdempotencyKey(UUID idempotencyKey);
    boolean existsByIdempotencyKey(UUID idempotencyKey);
    Page<FinancialTransactionEntity> findByAccountIdInAndTransactionDateBetweenOrderByTransactionDateAscIdAsc(
            List<UUID> accountIds, Instant start, Instant end, Pageable pageable);
    Page<FinancialTransactionEntity> findByAccountIdInOrderByTransactionDateDescIdDesc(
            List<UUID> accountIds, Pageable pageable);
    Page<FinancialTransactionEntity> findByAccountIdInAndTransactionDateBetweenOrderByTransactionDateDescIdDesc(
            List<UUID> accountIds, Instant start, Instant end, Pageable pageable);
    Page<FinancialTransactionEntity> findByTransactionDateBetweenOrderByTransactionDateDescIdDesc(
            Instant start, Instant end, Pageable pageable);
}
