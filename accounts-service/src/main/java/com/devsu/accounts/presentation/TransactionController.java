package com.devsu.accounts.presentation;

import com.devsu.accounts.application.service.TransactionApplicationService;
import com.devsu.accounts.application.service.TransactionApplicationService.RegisterTransactionCommand;
import com.devsu.accounts.presentation.dto.RegisterTransactionRequest;
import com.devsu.accounts.presentation.dto.TransactionResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/api/v1/transactions")
public class TransactionController {
    private final TransactionApplicationService transactionService;

    public TransactionController(TransactionApplicationService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    public ResponseEntity<TransactionResponse> register(@Valid @RequestBody RegisterTransactionRequest request) {
        var transaction = transactionService.register(new RegisterTransactionCommand(
                request.accountId(), request.amount(), request.idempotencyKey()));
        return ResponseEntity.created(URI.create("/api/v1/transactions/" + transaction.id()))
                .body(TransactionResponse.from(transaction));
    }

    @GetMapping
    public Page<TransactionResponse> find(
            @RequestParam(required = false) UUID accountId,
            @RequestParam(required = false) UUID customerId,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return transactionService.find(
                accountId, customerId, startDate, endDate, PageRequest.of(page, size))
                .map(TransactionResponse::from);
    }

    @GetMapping("/{transactionId}")
    public TransactionResponse findById(@PathVariable UUID transactionId) {
        return TransactionResponse.from(transactionService.findById(transactionId));
    }
}
