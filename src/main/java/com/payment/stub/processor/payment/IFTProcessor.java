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
 * Processor for Internal Fund Transfer (IFT) payments.
 *
 * <p><b>Business Rule:</b> Amount must be less than ₹5,00,000 for SUCCESS.
 * Amounts >= ₹5,00,000 are rejected with FAILED status.</p>
 *
 * <p>IFT does NOT support payment inquiry.</p>
 */
@Component
public class IFTProcessor implements PaymentProcessor {

    private static final Logger log = LoggerFactory.getLogger(IFTProcessor.class);

    @Value("${payment.ift.max-amount:500000}")
    private BigDecimal maxAmount;

    @Override
    public PaymentResponse process(PaymentRequest request) {
        log.info("Processing IFT payment: transactionId={}, amount={}", 
                 request.getTransactionId(), request.getAmount());

        if (request.getAmount().compareTo(maxAmount) < 0) {
            log.info("IFT SUCCESS: transactionId={}", request.getTransactionId());
            return new PaymentResponse(
                    request.getTransactionId(),
                    PaymentType.IFT,
                    PaymentStatus.SUCCESS,
                    "IFT transaction completed successfully"
            );
        } else {
            log.warn("IFT FAILED: amount {} exceeds limit {} for transactionId={}",
                     request.getAmount(), maxAmount, request.getTransactionId());
            return new PaymentResponse(
                    request.getTransactionId(),
                    PaymentType.IFT,
                    PaymentStatus.FAILED,
                    "IFT transaction failed: amount exceeds maximum limit of INR " + maxAmount
            );
        }
    }
}
