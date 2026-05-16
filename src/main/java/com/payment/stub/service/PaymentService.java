package com.payment.stub.service;

import com.payment.stub.dto.PaymentRequest;
import com.payment.stub.dto.PaymentResponse;
import com.payment.stub.enums.PaymentType;
import com.payment.stub.exception.InvalidPaymentTypeException;
import com.payment.stub.factory.PaymentProcessorFactory;
import com.payment.stub.processor.payment.PaymentProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Service layer for payment processing.
 *
 * <p>Responsibilities:
 * <ol>
 *   <li>Validates and resolves the payment type from the raw request string.</li>
 *   <li>Delegates to {@link PaymentProcessorFactory} to obtain the correct strategy.</li>
 *   <li>Invokes the processor and returns the result.</li>
 * </ol>
 * </p>
 *
 * <p>This layer is the single orchestration point — controllers and processors
 * are kept thin and focused on their respective concerns.</p>
 */
@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentProcessorFactory processorFactory;

    // ─── Constructor Injection ─────────────────────────────────────────────────

    public PaymentService(PaymentProcessorFactory processorFactory) {
        this.processorFactory = processorFactory;
    }

    /**
     * Processes a payment request end-to-end.
     *
     * @param request validated payment request from controller
     * @return PaymentResponse containing status, code, and message
     * @throws InvalidPaymentTypeException if the paymentType string is not recognised
     */
    public PaymentResponse processPayment(PaymentRequest request) {
        log.info("PaymentService: initiating payment processing. transactionId={}, type={}, amount={}",
                 request.getTransactionId(), request.getPaymentType(), request.getAmount());

        // Resolve and validate payment type
        PaymentType paymentType = resolvePaymentType(request.getPaymentType());

        // Obtain the appropriate processor from the factory
        PaymentProcessor processor = processorFactory.getProcessor(paymentType);

        // Execute the payment strategy
        PaymentResponse response = processor.process(request);

        log.info("PaymentService: processing complete. transactionId={}, status={}, code={}",
                 response.getTransactionId(), response.getStatus(), response.getResponseCode());

        return response;
    }

    // ─── Private Helpers ───────────────────────────────────────────────────────

    /**
     * Converts the raw payment type string to a validated {@link PaymentType} enum.
     * Throws {@link InvalidPaymentTypeException} for unrecognised values.
     */
    private PaymentType resolvePaymentType(String rawType) {
        PaymentType paymentType = PaymentType.fromString(rawType);
        if (paymentType == null) {
            log.warn("PaymentService: unrecognised paymentType='{}'", rawType);
            throw new InvalidPaymentTypeException(rawType,
                    "Invalid payment type: '" + rawType + "'. Supported types: IFT, NEFT, RTGS");
        }
        return paymentType;
    }
}
