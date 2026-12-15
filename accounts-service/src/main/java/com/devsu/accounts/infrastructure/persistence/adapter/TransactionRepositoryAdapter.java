package com.devsu.accounts.infrastructure.persistence.adapter;

import com.devsu.accounts.application.port.TransactionRepository;
import com.devsu.accounts.domain.model.FinancialTransaction;
import com.devsu.accounts.infrastructure.persistence.entity.FinancialTransactionEntity;
import com.devsu.accounts.infrastructure.persistence.repository.SpringDataTransactionRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class TransactionRepositoryAdapter implements TransactionRepository {
    private final SpringDataTransactionRepository repository;

    public TransactionRepositoryAdapter(SpringDataTransactionRepository repository) {
        this.repository = repository;
    }

    @Override
    public FinancialTransaction save(FinancialTransaction transaction) {
        return repository.save(FinancialTransactionEntity.from(transaction)).toDomain();
    }

    @Override
    public Optional<FinancialTransaction> findById(UUID transactionId) {
        return repository.findById(transactionId).map(FinancialTransactionEntity::toDomain);
    }

    @Override
    public Optional<FinancialTransaction> findByIdempotencyKey(UUID idempotencyKey) {
        return repository.findByIdempotencyKey(idempotencyKey).map(FinancialTransactionEntity::toDomain);
    }

    @Override
    public Page<FinancialTransaction> findPageByAccountsAndDateRange(
            List<UUID> accountIds, Instant start, Instant end, Pageable pageable) {
        return repository.findByAccountIdInAndTransactionDateBetweenOrderByTransactionDateAscIdAsc(
                        accountIds, start, end, pageable)
                .map(FinancialTransactionEntity::toDomain);
    }

    @Override
    public Page<FinancialTransaction> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(FinancialTransactionEntity::toDomain);
    }

    @Override
    public Page<FinancialTransaction> findByAccountIds(List<UUID> accountIds, Pageable pageable) {
        return repository.findByAccountIdInOrderByTransactionDateDescIdDesc(accountIds, pageable)
                .map(FinancialTransactionEntity::toDomain);
    }

    @Override
    public Page<FinancialTransaction> findByAccountIdsAndDateRange(
            List<UUID> accountIds, Instant start, Instant end, Pageable pageable) {
        return repository.findByAccountIdInAndTransactionDateBetweenOrderByTransactionDateDescIdDesc(
                        accountIds, start, end, pageable)
                .map(FinancialTransactionEntity::toDomain);
    }

    @Override
    public Page<FinancialTransaction> findByDateRange(Instant start, Instant end, Pageable pageable) {
        return repository.findByTransactionDateBetweenOrderByTransactionDateDescIdDesc(start, end, pageable)
                .map(FinancialTransactionEntity::toDomain);
    }
}
