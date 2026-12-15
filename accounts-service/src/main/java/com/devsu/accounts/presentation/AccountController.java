package com.devsu.accounts.presentation;

import com.devsu.accounts.application.service.AccountApplicationService;
import com.devsu.accounts.application.service.AccountApplicationService.CreateAccountCommand;
import com.devsu.accounts.domain.model.BankAccount;
import com.devsu.accounts.presentation.dto.AccountResponse;
import com.devsu.accounts.presentation.dto.ChangeAccountStatusRequest;
import com.devsu.accounts.presentation.dto.CreateAccountRequest;
import com.devsu.accounts.presentation.dto.UpdateAccountRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/api/v1/accounts")
public class AccountController {
    private final AccountApplicationService accountService;

    public AccountController(AccountApplicationService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> create(@Valid @RequestBody CreateAccountRequest request) {
        BankAccount account = accountService.create(new CreateAccountCommand(
                request.accountNumber(), request.accountType(), request.initialBalance(), request.customerId()));
        return ResponseEntity.created(URI.create("/api/v1/accounts/" + account.getId()))
                .body(AccountResponse.from(account));
    }

    @GetMapping
    public Page<AccountResponse> findAll(
            @RequestParam(required = false) UUID customerId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return accountService.findAll(customerId, PageRequest.of(page, size)).map(AccountResponse::from);
    }

    @GetMapping("/{accountId}")
    public AccountResponse findById(@PathVariable UUID accountId) {
        return AccountResponse.from(accountService.findById(accountId));
    }

    @PutMapping("/{accountId}")
    public AccountResponse update(
            @PathVariable UUID accountId,
            @Valid @RequestBody UpdateAccountRequest request) {
        return AccountResponse.from(accountService.updateType(accountId, request.accountType()));
    }

    @PatchMapping("/{accountId}/status")
    public AccountResponse changeStatus(
            @PathVariable UUID accountId,
            @Valid @RequestBody ChangeAccountStatusRequest request) {
        return AccountResponse.from(accountService.changeStatus(accountId, request.status()));
    }

}
