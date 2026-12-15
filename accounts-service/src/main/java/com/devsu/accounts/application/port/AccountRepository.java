package com.devsu.accounts.application.port;

import com.devsu.accounts.domain.model.BankAccount;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AccountRepository {
    BankAccount save(BankAccount account);
    Optional<BankAccount> findById(UUID accountId);
    Optional<BankAccount> findByIdForUpdate(UUID accountId);
    Optional<BankAccount> findByAccountNumber(String accountNumber);
    Page<BankAccount> findAll(Pageable pageable);
    List<BankAccount> findByCustomerId(UUID customerId);
    Page<BankAccount> findByCustomerId(UUID customerId, Pageable pageable);
}
