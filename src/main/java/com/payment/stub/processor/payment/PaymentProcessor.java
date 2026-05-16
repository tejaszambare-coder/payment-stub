package com.payment.stub.processor.payment;

import com.payment.stub.dto.PaymentRequest;
import com.payment.stub.dto.PaymentResponse;

/**
 * Strategy interface for payment processing.
 *
 * <p>Each payment type (IFT, NEFT, RTGS) provides its own implementation,
 * encapsulating type-specific business rules (amount limits, routing, etc.).</p>
 *
 * <p>To add IMPS or UPI in the future, simply implement this interface and
 * register the new processor in {@code PaymentProcessorFactory}.</p>
 */
public interface PaymentProcessor {

    /**
     * Process the payment according to the rules of the specific payment type.
     *
     * @param request validated payment request
     * @return PaymentResponse with status, response code, and message
     */
    PaymentResponse process(PaymentRequest request);
}
