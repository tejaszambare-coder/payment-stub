package com.payment.stub.exception;

/**
 * Thrown when an unrecognized or unsupported payment type is provided.
 *
 * <p>Maps to HTTP 400 BAD_REQUEST via GlobalExceptionHandler.</p>
 */
public class InvalidPaymentTypeException extends RuntimeException {

    private final String paymentType;

    public InvalidPaymentTypeException(String paymentType) {
        super("Invalid or unsupported payment type: " + paymentType);
        this.paymentType = paymentType;
    }

    public InvalidPaymentTypeException(String paymentType, String message) {
        super(message);
        this.paymentType = paymentType;
    }

    public String getPaymentType() {
        return paymentType;
    }
}
