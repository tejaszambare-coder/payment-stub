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
 * Processor for Real Time Gross Settlement (RTGS) payments.
 *
 * <p><b>Business Rule:</b> Amount must be >= ₹2,00,000 for SUCCESS.
 * Amounts below ₹2,00,000 are rejected — RTGS is reserved for high-value transfers.</p>
 *
 * <p>RTGS supports payment inquiry.</p>
 */
@Component
public class RTGSProcessor implements PaymentProcessor {

    private static final Logger log = LoggerFactory.getLogger(RTGSProcessor.class);

    @Value("${payment.rtgs.min-amount:200000}")
    private BigDecimal minAmount;

    @Override
    public PaymentResponse process(PaymentRequest request) {
        log.info("Processing RTGS payment: transactionId={}, amount={}",
                 request.getTransactionId(), request.getAmount());

        if (request.getAmount().compareTo(minAmount) >= 0) {
            log.info("RTGS SUCCESS: transactionId={}", request.getTransactionId());
            return new PaymentResponse(
                    request.getTransactionId(),
                    PaymentType.RTGS,
                    PaymentStatus.SUCCESS,
                    "RTGS transaction completed successfully"
            );
        } else {
            log.warn("RTGS FAILED: amount {} below minimum {} for transactionId={}",
                     request.getAmount(), minAmount, request.getTransactionId());
            return new PaymentResponse(
                    request.getTransactionId(),
                    PaymentType.RTGS,
                    PaymentStatus.FAILED,
                    "RTGS transaction failed: amount must be at least INR " + minAmount
            );
        }
    }
}
