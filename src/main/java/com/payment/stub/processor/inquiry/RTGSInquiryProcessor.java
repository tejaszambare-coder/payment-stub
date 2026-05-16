package com.payment.stub.processor.inquiry;

import com.payment.stub.dto.InquiryResponse;
import com.payment.stub.enums.PaymentStatus;
import com.payment.stub.enums.PaymentType;
import com.payment.stub.exception.PaymentNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Inquiry processor for RTGS transactions.
 *
 * <p>Derives status from the first character of the transaction ID (stub logic):
 * <ul>
 *   <li>'S' prefix → SUCCESS (response code 00)</li>
 *   <li>'P' prefix → PENDING (response code 01)</li>
 *   <li>'F' prefix → FAILED  (response code 99)</li>
 *   <li>blank / null → PaymentNotFoundException (HTTP 404)</li>
 * </ul>
 * </p>
 */
@Component
public class RTGSInquiryProcessor implements InquiryProcessor {

    private static final Logger log = LoggerFactory.getLogger(RTGSInquiryProcessor.class);

    @Override
    public InquiryResponse inquire(String transactionId) {
        log.info("Processing RTGS inquiry: transactionId={}", transactionId);

        validateTransactionId(transactionId);

        char prefix = Character.toUpperCase(transactionId.charAt(0));

        return switch (prefix) {
            case 'S' -> {
                log.info("RTGS inquiry SUCCESS: transactionId={}", transactionId);
                yield new InquiryResponse(
                        transactionId, PaymentType.RTGS,
                        PaymentStatus.SUCCESS, "RTGS transaction completed successfully");
            }
            case 'P' -> {
                log.info("RTGS inquiry PENDING: transactionId={}", transactionId);
                yield new InquiryResponse(
                        transactionId, PaymentType.RTGS,
                        PaymentStatus.PENDING, "RTGS transaction is in progress");
            }
            case 'F' -> {
                log.info("RTGS inquiry FAILED: transactionId={}", transactionId);
                yield new InquiryResponse(
                        transactionId, PaymentType.RTGS,
                        PaymentStatus.FAILED, "RTGS transaction failed");
            }
            default -> {
                log.warn("RTGS inquiry: unrecognised prefix '{}' for transactionId={}", prefix, transactionId);
                throw new PaymentNotFoundException(transactionId,
                        "No RTGS transaction found for ID: " + transactionId);
            }
        };
    }

    // ─── Private Helpers ───────────────────────────────────────────────────────

    private void validateTransactionId(String transactionId) {
        if (transactionId == null || transactionId.isBlank()) {
            throw new PaymentNotFoundException("UNKNOWN",
                    "Transaction ID must not be blank");
        }
    }
}
