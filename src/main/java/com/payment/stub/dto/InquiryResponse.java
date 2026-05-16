package com.payment.stub.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.payment.stub.enums.PaymentStatus;
import com.payment.stub.enums.PaymentType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * Outbound DTO for payment inquiry responses.
 */
@Schema(description = "Payment inquiry response payload")
public class InquiryResponse {

    @Schema(description = "Transaction ID queried", example = "S12345")
    private String transactionId;

    @Schema(description = "Payment type of the inquiry", example = "NEFT")
    private PaymentType paymentType;

    @Schema(description = "Inquiry-resolved transaction status", example = "SUCCESS")
    private PaymentStatus status;

    @Schema(description = "Numeric response code", example = "00")
    private String responseCode;

    @Schema(description = "Human-readable inquiry result message", example = "Transaction completed successfully")
    private String message;

    @Schema(description = "Inquiry processing timestamp")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;

    // ─── Constructors ──────────────────────────────────────────────────────────

    public InquiryResponse() {}

    public InquiryResponse(String transactionId, PaymentType paymentType,
                           PaymentStatus status, String message) {
        this.transactionId = transactionId;
        this.paymentType   = paymentType;
        this.status        = status;
        this.responseCode  = status.getResponseCode();
        this.message       = message;
        this.timestamp     = LocalDateTime.now();
    }

    // ─── Getters & Setters ─────────────────────────────────────────────────────

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public PaymentType getPaymentType() { return paymentType; }
    public void setPaymentType(PaymentType paymentType) { this.paymentType = paymentType; }

    public PaymentStatus getStatus() { return status; }
    public void setStatus(PaymentStatus status) { this.status = status; }

    public String getResponseCode() { return responseCode; }
    public void setResponseCode(String responseCode) { this.responseCode = responseCode; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
