package com.payment.stub.factory;

import com.payment.stub.enums.PaymentType;
import com.payment.stub.exception.InvalidPaymentTypeException;
import com.payment.stub.processor.inquiry.InquiryProcessor;
import com.payment.stub.processor.inquiry.NEFTInquiryProcessor;
import com.payment.stub.processor.inquiry.RTGSInquiryProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Factory for resolving the correct {@link InquiryProcessor} based on payment type.
 *
 * <p>IFT is explicitly excluded from inquiry support — any request for an IFT
 * inquiry processor throws an {@link InvalidPaymentTypeException} with a
 * clear business message.</p>
 *
 * <p><b>Extension:</b> To add IMPS or UPI inquiry, inject the new processor
 * and add a case to the switch — existing processors remain unchanged.</p>
 */
@Component
public class InquiryProcessorFactory {

    private static final Logger log = LoggerFactory.getLogger(InquiryProcessorFactory.class);

    private final NEFTInquiryProcessor neftInquiryProcessor;
    private final RTGSInquiryProcessor rtgsInquiryProcessor;

    // ─── Constructor Injection ─────────────────────────────────────────────────

    public InquiryProcessorFactory(NEFTInquiryProcessor neftInquiryProcessor,
                                   RTGSInquiryProcessor rtgsInquiryProcessor) {
        this.neftInquiryProcessor = neftInquiryProcessor;
        this.rtgsInquiryProcessor = rtgsInquiryProcessor;
    }

    /**
     * Resolves the inquiry processor for the given {@link PaymentType}.
     *
     * @param paymentType the resolved enum payment type
     * @return corresponding InquiryProcessor implementation
     * @throws InvalidPaymentTypeException for IFT or any unsupported type
     */
    public InquiryProcessor getProcessor(PaymentType paymentType) {
        log.debug("Resolving InquiryProcessor for type: {}", paymentType);

        return switch (paymentType) {
            case IFT  -> throw new InvalidPaymentTypeException("IFT",
                             "IFT does not support payment inquiry");
            case NEFT -> neftInquiryProcessor;
            case RTGS -> rtgsInquiryProcessor;
            // Future: case IMPS -> impsInquiryProcessor;
            // Future: case UPI  -> upiInquiryProcessor;
        };
    }
}
