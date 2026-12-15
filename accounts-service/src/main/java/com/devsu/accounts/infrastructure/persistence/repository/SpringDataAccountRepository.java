package com.devsu.accounts.infrastructure.persistence.repository;

import com.devsu.accounts.infrastructure.persistence.entity.AccountEntity;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface SpringDataAccountRepository extends JpaRepository<AccountEntity, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AccountEntity> findWithLockById(UUID id);
    Optional<AccountEntity> findByAccountNumber(String accountNumber);
    Page<AccountEntity> findByCustomerId(UUID customerId, Pageable pageable);
    List<AccountEntity> findAllByCustomerIdOrderByAccountNumber(UUID customerId);
}
