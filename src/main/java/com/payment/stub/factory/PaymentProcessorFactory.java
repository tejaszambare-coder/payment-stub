package com.payment.stub.factory;

import com.payment.stub.enums.PaymentType;
import com.payment.stub.exception.InvalidPaymentTypeException;
import com.payment.stub.processor.payment.IFTProcessor;
import com.payment.stub.processor.payment.NEFTProcessor;
import com.payment.stub.processor.payment.PaymentProcessor;
import com.payment.stub.processor.payment.RTGSProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Factory for resolving the correct {@link PaymentProcessor} based on payment type.
 *
 * <p>Implements the Factory Pattern — callers ask for a processor by {@link PaymentType}
 * and this class owns the mapping logic. Processors are injected via constructor,
 * making this fully testable and Spring-managed.</p>
 *
 * <p><b>Extension:</b> To add IMPS or UPI, inject the new processor and add
 * a case to the switch expression — zero changes to existing processors.</p>
 */
@Component
public class PaymentProcessorFactory {

    private static final Logger log = LoggerFactory.getLogger(PaymentProcessorFactory.class);

    private final IFTProcessor  iftProcessor;
    private final NEFTProcessor neftProcessor;
    private final RTGSProcessor rtgsProcessor;

    // ─── Constructor Injection (SOLID: D - Dependency Inversion) ──────────────

    public PaymentProcessorFactory(IFTProcessor iftProcessor,
                                   NEFTProcessor neftProcessor,
                                   RTGSProcessor rtgsProcessor) {
        this.iftProcessor  = iftProcessor;
        this.neftProcessor = neftProcessor;
        this.rtgsProcessor = rtgsProcessor;
    }

    /**
     * Resolves the processor for the given {@link PaymentType}.
     *
     * @param paymentType the resolved enum payment type
     * @return corresponding PaymentProcessor implementation
     * @throws InvalidPaymentTypeException if the type has no registered processor
     */
    public PaymentProcessor getProcessor(PaymentType paymentType) {
        log.debug("Resolving PaymentProcessor for type: {}", paymentType);

        return switch (paymentType) {
            case IFT  -> iftProcessor;
            case NEFT -> neftProcessor;
            case RTGS -> rtgsProcessor;
            // Future: case IMPS -> impsProcessor;
            // Future: case UPI  -> upiProcessor;
        };
    }
}
