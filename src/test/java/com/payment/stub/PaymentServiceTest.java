package com.payment.stub;

import com.payment.stub.dto.PaymentRequest;
import com.payment.stub.dto.PaymentResponse;
import com.payment.stub.enums.PaymentStatus;
import com.payment.stub.exception.InvalidPaymentTypeException;
import com.payment.stub.factory.PaymentProcessorFactory;
import com.payment.stub.processor.payment.IFTProcessor;
import com.payment.stub.processor.payment.NEFTProcessor;
import com.payment.stub.processor.payment.RTGSProcessor;
import com.payment.stub.service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for PaymentService.
 *
 * <p>Tests are structured in the Arrange-Act-Assert (AAA) pattern.
 * No mocking framework required — real processors are used for correctness.</p>
 */
class PaymentServiceTest {

    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        IFTProcessor  iftProcessor  = new IFTProcessor();
        NEFTProcessor neftProcessor = new NEFTProcessor();
        RTGSProcessor rtgsProcessor = new RTGSProcessor();
        PaymentProcessorFactory factory = new PaymentProcessorFactory(iftProcessor, neftProcessor, rtgsProcessor);
        paymentService = new PaymentService(factory);
    }

    // ─── IFT Tests ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("IFT: amount < 500000 → SUCCESS")
    void iftPayment_belowLimit_returnsSuccess() {
        PaymentRequest request = buildRequest("TXN001", "IFT", new BigDecimal("100000"));
        PaymentResponse response = paymentService.processPayment(request);

        assertEquals(PaymentStatus.SUCCESS, response.getStatus());
        assertEquals("00", response.getResponseCode());
    }

    @Test
    @DisplayName("IFT: amount == 500000 → FAILED (must be strictly less than)")
    void iftPayment_atLimit_returnsFailed() {
        PaymentRequest request = buildRequest("TXN002", "IFT", new BigDecimal("500000"));
        PaymentResponse response = paymentService.processPayment(request);

        assertEquals(PaymentStatus.FAILED, response.getStatus());
        assertEquals("99", response.getResponseCode());
    }

    @Test
    @DisplayName("IFT: amount > 500000 → FAILED")
    void iftPayment_aboveLimit_returnsFailed() {
        PaymentRequest request = buildRequest("TXN003", "IFT", new BigDecimal("600000"));
        PaymentResponse response = paymentService.processPayment(request);

        assertEquals(PaymentStatus.FAILED, response.getStatus());
    }

    // ─── NEFT Tests ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("NEFT: amount <= 1000000 → SUCCESS")
    void neftPayment_withinLimit_returnsSuccess() {
        PaymentRequest request = buildRequest("TXN004", "NEFT", new BigDecimal("1000000"));
        PaymentResponse response = paymentService.processPayment(request);

        assertEquals(PaymentStatus.SUCCESS, response.getStatus());
        assertEquals("00", response.getResponseCode());
    }

    @Test
    @DisplayName("NEFT: amount > 1000000 → FAILED")
    void neftPayment_aboveLimit_returnsFailed() {
        PaymentRequest request = buildRequest("TXN005", "NEFT", new BigDecimal("1500000"));
        PaymentResponse response = paymentService.processPayment(request);

        assertEquals(PaymentStatus.FAILED, response.getStatus());
        assertEquals("99", response.getResponseCode());
    }

    // ─── RTGS Tests ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("RTGS: amount >= 200000 → SUCCESS")
    void rtgsPayment_aboveMinimum_returnsSuccess() {
        PaymentRequest request = buildRequest("TXN006", "RTGS", new BigDecimal("250000"));
        PaymentResponse response = paymentService.processPayment(request);

        assertEquals(PaymentStatus.SUCCESS, response.getStatus());
        assertEquals("00", response.getResponseCode());
    }

    @Test
    @DisplayName("RTGS: amount == 200000 → SUCCESS (boundary)")
    void rtgsPayment_atMinimum_returnsSuccess() {
        PaymentRequest request = buildRequest("TXN007", "RTGS", new BigDecimal("200000"));
        PaymentResponse response = paymentService.processPayment(request);

        assertEquals(PaymentStatus.SUCCESS, response.getStatus());
    }

    @Test
    @DisplayName("RTGS: amount < 200000 → FAILED")
    void rtgsPayment_belowMinimum_returnsFailed() {
        PaymentRequest request = buildRequest("TXN008", "RTGS", new BigDecimal("100000"));
        PaymentResponse response = paymentService.processPayment(request);

        assertEquals(PaymentStatus.FAILED, response.getStatus());
        assertEquals("99", response.getResponseCode());
    }

    // ─── Invalid Type Tests ────────────────────────────────────────────────────

    @Test
    @DisplayName("Invalid paymentType → InvalidPaymentTypeException")
    void invalidPaymentType_throwsException() {
        PaymentRequest request = buildRequest("TXN009", "WIRE", new BigDecimal("100000"));

        assertThrows(InvalidPaymentTypeException.class,
                () -> paymentService.processPayment(request));
    }

    @Test
    @DisplayName("Case-insensitive paymentType 'neft' → SUCCESS")
    void lowercasePaymentType_isAccepted() {
        PaymentRequest request = buildRequest("TXN010", "neft", new BigDecimal("500000"));
        PaymentResponse response = paymentService.processPayment(request);

        assertEquals(PaymentStatus.SUCCESS, response.getStatus());
    }

    // ─── Helper ────────────────────────────────────────────────────────────────

    private PaymentRequest buildRequest(String txnId, String type, BigDecimal amount) {
        return new PaymentRequest(txnId, "SBIN000123", "HDFC000456", amount, type, "Test payment");
    }
}
