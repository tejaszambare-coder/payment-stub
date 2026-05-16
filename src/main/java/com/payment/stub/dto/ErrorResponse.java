package com.payment.stub.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * Standard error response DTO returned by GlobalExceptionHandler.
 *
 * <p>All API errors are wrapped in this format for consistency.</p>
 */
@Schema(description = "Standard error response payload")
public class ErrorResponse {

    @Schema(description = "Application-specific error code", example = "PAYMENT_NOT_FOUND")
    private String errorCode;

    @Schema(description = "Human-readable error description", example = "Transaction TXN123 not found")
    private String errorMessage;

    @Schema(description = "Timestamp when the error occurred")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;

    @Schema(description = "Request path that triggered the error", example = "/api/payments/inquiry/TXN123")
    private String path;

    // ─── Constructors ──────────────────────────────────────────────────────────

    public ErrorResponse() {}

    public ErrorResponse(String errorCode, String errorMessage, String path) {
        this.errorCode    = errorCode;
        this.errorMessage = errorMessage;
        this.path         = path;
        this.timestamp    = LocalDateTime.now();
    }

    // ─── Getters & Setters ─────────────────────────────────────────────────────

    public String getErrorCode() { return errorCode; }
    public void setErrorCode(String errorCode) { this.errorCode = errorCode; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
}
