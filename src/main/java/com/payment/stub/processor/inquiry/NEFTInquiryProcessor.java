package com.payment.stub.processor.inquiry;

import com.payment.stub.dto.InquiryResponse;
import com.payment.stub.enums.PaymentStatus;
import com.payment.stub.enums.PaymentType;
import com.payment.stub.exception.PaymentNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Inquiry processor for NEFT transactions.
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
public class NEFTInquiryProcessor implements InquiryProcessor {

    private static final Logger log = LoggerFactory.getLogger(NEFTInquiryProcessor.class);

    @Override
    public InquiryResponse inquire(String transactionId) {
        log.info("Processing NEFT inquiry: transactionId={}", transactionId);

        validateTransactionId(transactionId);

        char prefix = Character.toUpperCase(transactionId.charAt(0));

        return switch (prefix) {
            case 'S' -> {
                log.info("NEFT inquiry SUCCESS: transactionId={}", transactionId);
                yield new InquiryResponse(
                        transactionId, PaymentType.NEFT,
                        PaymentStatus.SUCCESS, "NEFT transaction completed successfully");
            }
            case 'P' -> {
                log.info("NEFT inquiry PENDING: transactionId={}", transactionId);
                yield new InquiryResponse(
                        transactionId, PaymentType.NEFT,
                        PaymentStatus.PENDING, "NEFT transaction is in progress");
            }
            case 'F' -> {
                log.info("NEFT inquiry FAILED: transactionId={}", transactionId);
                yield new InquiryResponse(
                        transactionId, PaymentType.NEFT,
                        PaymentStatus.FAILED, "NEFT transaction failed");
            }
            default -> {
                log.warn("NEFT inquiry: unrecognised prefix '{}' for transactionId={}", prefix, transactionId);
                // Unrecognised prefix treated as not found
                throw new PaymentNotFoundException(transactionId,
                        "No NEFT transaction found for ID: " + transactionId);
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
