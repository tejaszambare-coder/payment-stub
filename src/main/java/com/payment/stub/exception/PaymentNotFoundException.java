package com.payment.stub.exception;

/**
 * Thrown when a transaction ID cannot be found during payment inquiry.
 *
 * <p>Maps to HTTP 404 NOT_FOUND via GlobalExceptionHandler.</p>
 */
public class PaymentNotFoundException extends RuntimeException {

    private final String transactionId;

    public PaymentNotFoundException(String transactionId) {
        super("Transaction not found for ID: " + transactionId);
        this.transactionId = transactionId;
    }

    public PaymentNotFoundException(String transactionId, String message) {
        super(message);
        this.transactionId = transactionId;
    }

    public String getTransactionId() {
        return transactionId;
    }
}
