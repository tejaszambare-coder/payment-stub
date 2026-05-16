package com.payment.stub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * Inbound DTO for payment processing requests.
 *
 * <p>All fields are validated using Bean Validation (JSR-380).
 * Business-level rules (amount limits per payment type) are
 * enforced at the service/processor layer.</p>
 */
@Schema(description = "Payment processing request payload")
public class PaymentRequest {

    @Schema(description = "Unique transaction identifier", example = "TXN12345", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "transactionId is mandatory")
    @Size(min = 3, max = 50, message = "transactionId must be between 3 and 50 characters")
    private String transactionId;

    @Schema(description = "Sender's bank account number", example = "SBIN000123", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "senderAccount is mandatory")
    @Size(min = 5, max = 20, message = "senderAccount must be between 5 and 20 characters")
    private String senderAccount;

    @Schema(description = "Receiver's bank account number", example = "HDFC000456", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "receiverAccount is mandatory")
    @Size(min = 5, max = 20, message = "receiverAccount must be between 5 and 20 characters")
    private String receiverAccount;

    @Schema(description = "Transfer amount in INR", example = "250000.00", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "amount is mandatory")
    @DecimalMin(value = "0.01", message = "amount must be greater than zero")
    @Digits(integer = 12, fraction = 2, message = "amount must have at most 12 integer digits and 2 decimal places")
    private BigDecimal amount;

    @Schema(description = "Payment type: IFT, NEFT, or RTGS", example = "RTGS", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "paymentType is mandatory")
    private String paymentType;

    @Schema(description = "Optional remarks or narration", example = "Vendor Payment")
    @Size(max = 200, message = "remarks must not exceed 200 characters")
    private String remarks;

    // ─── Constructors ──────────────────────────────────────────────────────────

    public PaymentRequest() {}

    public PaymentRequest(String transactionId, String senderAccount, String receiverAccount,
                          BigDecimal amount, String paymentType, String remarks) {
        this.transactionId = transactionId;
        this.senderAccount = senderAccount;
        this.receiverAccount = receiverAccount;
        this.amount = amount;
        this.paymentType = paymentType;
        this.remarks = remarks;
    }

    // ─── Getters & Setters ─────────────────────────────────────────────────────

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getSenderAccount() { return senderAccount; }
    public void setSenderAccount(String senderAccount) { this.senderAccount = senderAccount; }

    public String getReceiverAccount() { return receiverAccount; }
    public void setReceiverAccount(String receiverAccount) { this.receiverAccount = receiverAccount; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getPaymentType() { return paymentType; }
    public void setPaymentType(String paymentType) { this.paymentType = paymentType; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    @Override
    public String toString() {
        return "PaymentRequest{" +
                "transactionId='" + transactionId + '\'' +
                ", senderAccount='" + senderAccount + '\'' +
                ", receiverAccount='" + receiverAccount + '\'' +
                ", amount=" + amount +
                ", paymentType='" + paymentType + '\'' +
                ", remarks='" + remarks + '\'' +
                '}';
    }
}
