package com.devsu.accounts.presentation;

import com.devsu.accounts.application.service.StatementApplicationService;
import com.devsu.accounts.presentation.dto.StatementResponse;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/api/v1/statements")
public class StatementController {
    private final StatementApplicationService statementService;

    public StatementController(StatementApplicationService statementService) {
        this.statementService = statementService;
    }

    @GetMapping
    public StatementResponse generate(
            @RequestParam @NotNull UUID customerId,
            @RequestParam @NotNull LocalDate startDate,
            @RequestParam @NotNull LocalDate endDate,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "100") @Min(1) @Max(100) int size) {
        return StatementResponse.from(statementService.generate(
                customerId, startDate, endDate, PageRequest.of(page, size)));
    }
}
