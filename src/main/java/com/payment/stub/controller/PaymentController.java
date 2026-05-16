package com.payment.stub.controller;

import com.payment.stub.dto.ErrorResponse;
import com.payment.stub.dto.PaymentRequest;
import com.payment.stub.dto.PaymentResponse;
import com.payment.stub.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for payment processing operations.
 *
 * <p>Exposes a single POST endpoint for IFT, NEFT, and RTGS payments.
 * Validation is handled by Bean Validation; business logic is fully delegated
 * to {@link PaymentService}.</p>
 *
 * <p>Swagger UI: <a href="http://localhost:8080/swagger-ui.html">http://localhost:8080/swagger-ui.html</a></p>
 */
@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payment Processing", description = "APIs for processing IFT, NEFT and RTGS payments")
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

    private final PaymentService paymentService;

    // ─── Constructor Injection ─────────────────────────────────────────────────

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // ─── Endpoints ─────────────────────────────────────────────────────────────

    /**
     * Process a payment transaction.
     *
     * @param request validated payment request body
     * @return PaymentResponse with transaction status
     */
    @Operation(
        summary     = "Process a payment",
        description = "Processes IFT, NEFT, or RTGS payments. Business rules are applied per type."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Payment processed (check status field for SUCCESS/FAILED)",
            content = @Content(schema = @Schema(implementation = PaymentResponse.class),
                examples = @ExampleObject(value = """
                    {
                      "transactionId": "TXN12345",
                      "paymentType": "RTGS",
                      "status": "SUCCESS",
                      "responseCode": "00",
                      "message": "RTGS transaction completed successfully",
                      "timestamp": "2024-01-15T10:30:00"
                    }"""))),
        @ApiResponse(responseCode = "400", description = "Validation failure or invalid payment type",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<PaymentResponse> processPayment(
            @Valid @RequestBody PaymentRequest request) {

        log.info("POST /api/payments received: transactionId={}, type={}, amount={}",
                 request.getTransactionId(), request.getPaymentType(), request.getAmount());

        PaymentResponse response = paymentService.processPayment(request);

        log.info("POST /api/payments returning: transactionId={}, status={}",
                 response.getTransactionId(), response.getStatus());

        // HTTP 200 for both SUCCESS and FAILED — status is in the response body
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
