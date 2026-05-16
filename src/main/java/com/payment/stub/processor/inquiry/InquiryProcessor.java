package com.payment.stub.processor.inquiry;

import com.payment.stub.dto.InquiryResponse;

/**
 * Strategy interface for payment inquiry processing.
 *
 * <p>Each inquiry-capable payment type (NEFT, RTGS) implements this interface.
 * IFT intentionally does NOT implement this — inquiry is unsupported for IFT.</p>
 *
 * <p>To add IMPS or UPI inquiry in the future, implement this interface
 * and register in {@code InquiryProcessorFactory}.</p>
 */
public interface InquiryProcessor {

    /**
     * Process the payment inquiry for a given transaction ID.
     *
     * <p>Status derivation rules (stub logic):
     * <ul>
     *   <li>Starts with 'S' → SUCCESS</li>
     *   <li>Starts with 'P' → PENDING</li>
     *   <li>Starts with 'F' → FAILED</li>
     *   <li>Empty / null → PaymentNotFoundException</li>
     * </ul>
     * </p>
     *
     * @param transactionId the transaction ID to look up
     * @return InquiryResponse with status, response code, and message
     */
    InquiryResponse inquire(String transactionId);
}
