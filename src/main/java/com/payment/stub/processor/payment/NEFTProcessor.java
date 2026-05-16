package com.payment.stub.processor.payment;

import com.payment.stub.dto.PaymentRequest;
import com.payment.stub.dto.PaymentResponse;
import com.payment.stub.enums.PaymentStatus;
import com.payment.stub.enums.PaymentType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Processor for National Electronic Funds Transfer (NEFT) payments.
 *
 * <p><b>Business Rule:</b> Amount must be <= ₹10,00,000 for SUCCESS.
 * Amounts > ₹10,00,000 are rejected with FAILED status.</p>
 *
 * <p>NEFT supports payment inquiry.</p>
 */
@Component
public class NEFTProcessor implements PaymentProcessor {

    private static final Logger log = LoggerFactory.getLogger(NEFTProcessor.class);

    @Value("${payment.neft.max-amount:1000000}")
    private BigDecimal maxAmount;

    @Override
    public PaymentResponse process(PaymentRequest request) {
        log.info("Processing NEFT payment: transactionId={}, amount={}",
                 request.getTransactionId(), request.getAmount());

        if (request.getAmount().compareTo(maxAmount) <= 0) {
            log.info("NEFT SUCCESS: transactionId={}", request.getTransactionId());
            return new PaymentResponse(
                    request.getTransactionId(),
                    PaymentType.NEFT,
                    PaymentStatus.SUCCESS,
                    "NEFT transaction completed successfully"
            );
        } else {
            log.warn("NEFT FAILED: amount {} exceeds limit {} for transactionId={}",
                     request.getAmount(), maxAmount, request.getTransactionId());
            return new PaymentResponse(
                    request.getTransactionId(),
                    PaymentType.NEFT,
                    PaymentStatus.FAILED,
                    "NEFT transaction failed: amount exceeds maximum limit of INR " + maxAmount
            );
        }
    }
}
