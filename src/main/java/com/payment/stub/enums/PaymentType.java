package com.payment.stub.enums;

/**
 * Enum representing supported payment types in the system.
 *
 * <p>Current supported types: IFT, NEFT, RTGS</p>
 * <p>Future extensible for: IMPS, UPI</p>
 */
public enum PaymentType {

    /**
     * Internal Fund Transfer — within the same bank.
     * Max amount: ₹5,00,000. Does NOT support inquiry.
     */
    IFT,

    /**
     * National Electronic Funds Transfer — inter-bank, batch processing.
     * Max amount: ₹10,00,000. Supports inquiry.
     */
    NEFT,

    /**
     * Real Time Gross Settlement — high-value inter-bank transfers.
     * Minimum amount: ₹2,00,000. Supports inquiry.
     */
    RTGS;

    // -------------------------------------------------------
    // Future Extension Points — add without breaking existing
    // -------------------------------------------------------
    // IMPS,   // Immediate Payment Service — 24x7, up to ₹5L
    // UPI;    // Unified Payments Interface — real-time, ₹1L limit

    /**
     * Case-insensitive lookup by name. Returns null if not found.
     *
     * @param value the string to match
     * @return matching PaymentType or null
     */
    public static PaymentType fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return PaymentType.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Checks if the given string is a valid PaymentType.
     *
     * @param value the string to check
     * @return true if valid
     */
    public static boolean isValid(String value) {
        return fromString(value) != null;
    }
}
