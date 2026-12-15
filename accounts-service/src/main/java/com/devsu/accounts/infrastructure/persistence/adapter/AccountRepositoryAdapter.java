package com.devsu.accounts.infrastructure.persistence.adapter;

import com.devsu.accounts.application.port.AccountRepository;
import com.devsu.accounts.domain.model.BankAccount;
import com.devsu.accounts.infrastructure.persistence.entity.AccountEntity;
import com.devsu.accounts.infrastructure.persistence.repository.SpringDataAccountRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class AccountRepositoryAdapter implements AccountRepository {
    private final SpringDataAccountRepository repository;

    public AccountRepositoryAdapter(SpringDataAccountRepository repository) {
        this.repository = repository;
    }

    @Override
    public BankAccount save(BankAccount account) {
        Optional<AccountEntity> existing = repository.findById(account.getId());
        if (existing.isPresent()) {
            existing.get().updateFrom(account);
            return repository.save(existing.get()).toDomain();
        }
        return repository.save(AccountEntity.from(account)).toDomain();
    }

    @Override
    public Optional<BankAccount> findById(UUID accountId) {
        return repository.findById(accountId).map(AccountEntity::toDomain);
    }

    @Override
    public Optional<BankAccount> findByIdForUpdate(UUID accountId) {
        return repository.findWithLockById(accountId).map(AccountEntity::toDomain);
    }

    @Override
    public Optional<BankAccount> findByAccountNumber(String accountNumber) {
        return repository.findByAccountNumber(accountNumber).map(AccountEntity::toDomain);
    }

    @Override
    public Page<BankAccount> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(AccountEntity::toDomain);
    }

    @Override
    public List<BankAccount> findByCustomerId(UUID customerId) {
        return repository.findAllByCustomerIdOrderByAccountNumber(customerId)
                .stream().map(AccountEntity::toDomain).toList();
    }

    @Override
    public Page<BankAccount> findByCustomerId(UUID customerId, Pageable pageable) {
        return repository.findByCustomerId(customerId, pageable).map(AccountEntity::toDomain);
    }
}
