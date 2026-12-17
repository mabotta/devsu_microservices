package com.devsu.accounts.presentation;

import com.devsu.accounts.domain.model.AccountExceptions.AccountConflictException;
import com.devsu.accounts.domain.model.AccountExceptions.AccountNotFoundException;
import com.devsu.accounts.domain.model.AccountExceptions.CustomerReferenceNotAvailableException;
import com.devsu.accounts.domain.model.AccountExceptions.TransactionNotFoundException;
import com.devsu.accounts.domain.model.InsufficientFundsException;
import java.net.URI;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;

@RestControllerAdvice
public class ApiExceptionHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler({AccountNotFoundException.class, TransactionNotFoundException.class})
    public ResponseEntity<ProblemDetail> handleNotFound(RuntimeException exception) {
        return problem(HttpStatus.NOT_FOUND, "Recurso no encontrado", exception.getMessage(), "RESOURCE_NOT_FOUND");
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public ResponseEntity<ProblemDetail> handleInsufficientFunds(InsufficientFundsException exception) {
        return problem(HttpStatus.CONFLICT, "Fondos insuficientes", exception.getMessage(), "INSUFFICIENT_FUNDS");
    }

    @ExceptionHandler({AccountConflictException.class, CustomerReferenceNotAvailableException.class,
            DataIntegrityViolationException.class})
    public ResponseEntity<ProblemDetail> handleConflict(Exception exception) {
        String detail = exception instanceof DataIntegrityViolationException
                ? "La solicitud entra en conflicto con un recurso existente."
                : exception.getMessage();
        String code = exception instanceof CustomerReferenceNotAvailableException
                ? "CUSTOMER_NOT_AVAILABLE"
                : "RESOURCE_CONFLICT";
        return problem(HttpStatus.CONFLICT, "Conflicto de recursos", detail, code);
    }

    @ExceptionHandler({IllegalArgumentException.class, MethodArgumentNotValidException.class,
            HandlerMethodValidationException.class, MethodArgumentTypeMismatchException.class,
            HttpMessageNotReadableException.class})
    public ResponseEntity<ProblemDetail> handleBadRequest(Exception exception) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (exception instanceof MethodArgumentNotValidException validationException) {
            validationException.getBindingResult().getFieldErrors()
                    .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        } else if (exception instanceof IllegalArgumentException) {
            errors.put("request", exception.getMessage());
        }
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "La solicitud no es válida.");
        detail.setType(URI.create("about:blank"));
        detail.setTitle("Solicitud incorrecta");
        detail.setProperty("code", "VALIDATION_ERROR");
        detail.setProperty("timestamp", Instant.now());
        if (!errors.isEmpty()) {
            detail.setProperty("errors", errors);
        }
        return ResponseEntity.badRequest().body(detail);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpected(Exception exception) {
        LOGGER.error("Unexpected error while processing account request", exception);
        return problem(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Error interno del servidor",
                "Ocurrió un error inesperado.",
                "INTERNAL_ERROR");
    }

    private ResponseEntity<ProblemDetail> problem(HttpStatus status, String title, String detail, String code) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(URI.create("about:blank"));
        problem.setTitle(title);
        problem.setProperty("code", code);
        problem.setProperty("timestamp", Instant.now());
        return ResponseEntity.status(status).body(problem);
    }
}
