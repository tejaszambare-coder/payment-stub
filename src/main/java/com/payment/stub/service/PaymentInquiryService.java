package com.payment.stub.service;

import com.payment.stub.dto.InquiryResponse;
import com.payment.stub.enums.PaymentType;
import com.payment.stub.exception.InvalidPaymentTypeException;
import com.payment.stub.exception.PaymentNotFoundException;
import com.payment.stub.factory.InquiryProcessorFactory;
import com.payment.stub.processor.inquiry.InquiryProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Service layer for payment inquiry operations.
 *
 * <p>Responsibilities:
 * <ol>
 *   <li>Validates the transaction ID and payment type.</li>
 *   <li>Enforces the IFT inquiry restriction (via factory).</li>
 *   <li>Delegates to the appropriate {@link InquiryProcessor} strategy.</li>
 * </ol>
 * </p>
 */
@Service
public class PaymentInquiryService {

    private static final Logger log = LoggerFactory.getLogger(PaymentInquiryService.class);

    private final InquiryProcessorFactory inquiryProcessorFactory;

    // ─── Constructor Injection ─────────────────────────────────────────────────

    public PaymentInquiryService(InquiryProcessorFactory inquiryProcessorFactory) {
        this.inquiryProcessorFactory = inquiryProcessorFactory;
    }

    /**
     * Executes a payment inquiry for the given transaction ID and payment type.
     *
     * @param transactionId the transaction to look up
     * @param paymentTypeStr the payment type as a raw string
     * @return InquiryResponse with status, code, and message
     * @throws InvalidPaymentTypeException if the payment type is invalid or IFT
     * @throws PaymentNotFoundException    if the transaction ID is empty / unrecognised
     */
    public InquiryResponse inquirePayment(String transactionId, String paymentTypeStr) {
        log.info("PaymentInquiryService: inquiry request. transactionId={}, paymentType={}",
                 transactionId, paymentTypeStr);

        // Guard: empty transaction ID
        if (transactionId == null || transactionId.isBlank()) {
            throw new PaymentNotFoundException("UNKNOWN", "Transaction ID must not be blank");
        }

        // Resolve and validate the payment type
        PaymentType paymentType = resolvePaymentType(paymentTypeStr);

        // Factory will throw InvalidPaymentTypeException if IFT is requested
        InquiryProcessor processor = inquiryProcessorFactory.getProcessor(paymentType);

        // Delegate to the type-specific inquiry strategy
        InquiryResponse response = processor.inquire(transactionId);

        log.info("PaymentInquiryService: inquiry complete. transactionId={}, status={}, code={}",
                 response.getTransactionId(), response.getStatus(), response.getResponseCode());

        return response;
    }

    // ─── Private Helpers ───────────────────────────────────────────────────────

    private PaymentType resolvePaymentType(String rawType) {
        PaymentType paymentType = PaymentType.fromString(rawType);
        if (paymentType == null) {
            log.warn("PaymentInquiryService: unrecognised paymentType='{}'", rawType);
            throw new InvalidPaymentTypeException(rawType,
                    "Invalid payment type: '" + rawType + "'. Supported inquiry types: NEFT, RTGS");
        }
        return paymentType;
    }
}
