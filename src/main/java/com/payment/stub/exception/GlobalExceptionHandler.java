package com.payment.stub.exception;

import com.payment.stub.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * Centralized exception handler for all REST API controllers.
 *
 * <p>Implements the "Exception Shield" pattern — every checked and runtime
 * exception is caught here and transformed into a uniform ErrorResponse,
 * ensuring no raw stack traces are leaked to API consumers.</p>
 *
 * <p>HTTP status mapping:</p>
 * <ul>
 *   <li>400 – Validation failures, illegal arguments, invalid payment type</li>
 *   <li>404 – Payment / transaction not found</li>
 *   <li>500 – Any unexpected / unhandled exception</li>
 * </ul>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ─── Bean Validation (@Valid) ──────────────────────────────────────────────

    /**
     * Handles JSR-380 validation failures on request bodies annotated with @Valid.
     * Collects all field-level errors into a comma-separated message.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        String errors = ex.getBindingResult().getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));

        log.warn("Validation failed for request [{}]: {}", request.getRequestURI(), errors);

        ErrorResponse response = new ErrorResponse("VALIDATION_ERROR", errors, request.getRequestURI());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    // ─── Business / Domain Exceptions ─────────────────────────────────────────

    /**
     * Handles cases where the requested transaction ID cannot be located.
     * Returns HTTP 404.
     */
    @ExceptionHandler(PaymentNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlePaymentNotFoundException(
            PaymentNotFoundException ex, HttpServletRequest request) {

        log.warn("Payment not found: transactionId={}, path={}", ex.getTransactionId(), request.getRequestURI());

        ErrorResponse response = new ErrorResponse(
                "PAYMENT_NOT_FOUND", ex.getMessage(), request.getRequestURI());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    /**
     * Handles unrecognized or unsupported payment types.
     * Returns HTTP 400.
     */
    @ExceptionHandler(InvalidPaymentTypeException.class)
    public ResponseEntity<ErrorResponse> handleInvalidPaymentTypeException(
            InvalidPaymentTypeException ex, HttpServletRequest request) {

        log.warn("Invalid payment type: type={}, path={}", ex.getPaymentType(), request.getRequestURI());

        ErrorResponse response = new ErrorResponse(
                "INVALID_PAYMENT_TYPE", ex.getMessage(), request.getRequestURI());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Handles programmatic illegal argument errors.
     * Returns HTTP 400.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(
            IllegalArgumentException ex, HttpServletRequest request) {

        log.warn("Illegal argument on path [{}]: {}", request.getRequestURI(), ex.getMessage());

        ErrorResponse response = new ErrorResponse(
                "BAD_REQUEST", ex.getMessage(), request.getRequestURI());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    // ─── Catch-All ─────────────────────────────────────────────────────────────

    /**
     * Safety net for any unhandled exception.
     * Returns HTTP 500 — intentionally generic to avoid leaking internals.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, HttpServletRequest request) {

        log.error("Unexpected error on path [{}]", request.getRequestURI(), ex);

        ErrorResponse response = new ErrorResponse(
                "INTERNAL_SERVER_ERROR",
                "An unexpected error occurred. Please contact support.",
                request.getRequestURI());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
