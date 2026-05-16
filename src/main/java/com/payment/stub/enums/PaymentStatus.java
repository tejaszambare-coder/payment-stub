package com.payment.stub.enums;

/**
 * Enum representing all possible payment transaction statuses.
 */
public enum PaymentStatus {

    /**
     * Transaction completed successfully.
     * Response code: 00
     */
    SUCCESS("00", "Transaction completed successfully"),

    /**
     * Transaction is pending/in-progress.
     * Response code: 01
     */
    PENDING("01", "Transaction is in progress"),

    /**
     * Transaction failed due to business rule or system error.
     * Response code: 99
     */
    FAILED("99", "Transaction failed");

    private final String responseCode;
    private final String defaultMessage;

    PaymentStatus(String responseCode, String defaultMessage) {
        this.responseCode = responseCode;
        this.defaultMessage = defaultMessage;
    }

    public String getResponseCode() {
        return responseCode;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}
