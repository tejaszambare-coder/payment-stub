package com.payment.stub;

import com.payment.stub.dto.InquiryResponse;
import com.payment.stub.enums.PaymentStatus;
import com.payment.stub.exception.InvalidPaymentTypeException;
import com.payment.stub.exception.PaymentNotFoundException;
import com.payment.stub.factory.InquiryProcessorFactory;
import com.payment.stub.processor.inquiry.NEFTInquiryProcessor;
import com.payment.stub.processor.inquiry.RTGSInquiryProcessor;
import com.payment.stub.service.PaymentInquiryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for PaymentInquiryService.
 */
class PaymentInquiryServiceTest {

    private PaymentInquiryService inquiryService;

    @BeforeEach
    void setUp() {
        NEFTInquiryProcessor neftInquiry = new NEFTInquiryProcessor();
        RTGSInquiryProcessor rtgsInquiry = new RTGSInquiryProcessor();
        InquiryProcessorFactory factory = new InquiryProcessorFactory(neftInquiry, rtgsInquiry);
        inquiryService = new PaymentInquiryService(factory);
    }

    // ─── NEFT Inquiry ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("NEFT inquiry: S-prefix → SUCCESS")
    void neftInquiry_sPrefix_returnsSuccess() {
        InquiryResponse response = inquiryService.inquirePayment("S12345", "NEFT");
        assertEquals(PaymentStatus.SUCCESS, response.getStatus());
        assertEquals("00", response.getResponseCode());
    }

    @Test
    @DisplayName("NEFT inquiry: P-prefix → PENDING")
    void neftInquiry_pPrefix_returnsPending() {
        InquiryResponse response = inquiryService.inquirePayment("P12345", "NEFT");
        assertEquals(PaymentStatus.PENDING, response.getStatus());
        assertEquals("01", response.getResponseCode());
    }

    @Test
    @DisplayName("NEFT inquiry: F-prefix → FAILED")
    void neftInquiry_fPrefix_returnsFailed() {
        InquiryResponse response = inquiryService.inquirePayment("F12345", "NEFT");
        assertEquals(PaymentStatus.FAILED, response.getStatus());
        assertEquals("99", response.getResponseCode());
    }

    // ─── RTGS Inquiry ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("RTGS inquiry: S-prefix → SUCCESS")
    void rtgsInquiry_sPrefix_returnsSuccess() {
        InquiryResponse response = inquiryService.inquirePayment("S99999", "RTGS");
        assertEquals(PaymentStatus.SUCCESS, response.getStatus());
    }

    @Test
    @DisplayName("RTGS inquiry: P-prefix → PENDING")
    void rtgsInquiry_pPrefix_returnsPending() {
        InquiryResponse response = inquiryService.inquirePayment("P99999", "RTGS");
        assertEquals(PaymentStatus.PENDING, response.getStatus());
        assertEquals("01", response.getResponseCode());
    }

    // ─── IFT Inquiry Restriction ───────────────────────────────────────────────

    @Test
    @DisplayName("IFT inquiry → InvalidPaymentTypeException with proper message")
    void iftInquiry_throwsInvalidPaymentTypeException() {
        InvalidPaymentTypeException ex = assertThrows(
                InvalidPaymentTypeException.class,
                () -> inquiryService.inquirePayment("S12345", "IFT"));

        assertTrue(ex.getMessage().contains("IFT does not support payment inquiry"));
    }

    // ─── Invalid / Empty Inputs ────────────────────────────────────────────────

    @Test
    @DisplayName("Blank transactionId → PaymentNotFoundException")
    void blankTransactionId_throwsPaymentNotFoundException() {
        assertThrows(PaymentNotFoundException.class,
                () -> inquiryService.inquirePayment("  ", "NEFT"));
    }

    @Test
    @DisplayName("Invalid paymentType → InvalidPaymentTypeException")
    void invalidPaymentType_throwsException() {
        assertThrows(InvalidPaymentTypeException.class,
                () -> inquiryService.inquirePayment("S12345", "SWIFT"));
    }

    @Test
    @DisplayName("Unrecognised txn prefix → PaymentNotFoundException")
    void unknownPrefix_throwsPaymentNotFoundException() {
        assertThrows(PaymentNotFoundException.class,
                () -> inquiryService.inquirePayment("X99999", "NEFT"));
    }
}
