package com.payment.stub.controller;

import com.payment.stub.dto.ErrorResponse;
import com.payment.stub.dto.InquiryResponse;
import com.payment.stub.service.PaymentInquiryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for payment inquiry operations.
 *
 * <p>Exposes a GET endpoint for querying NEFT/RTGS transaction status.
 * IFT inquiry is not supported and returns a 400 with a descriptive message.</p>
 *
 * <p>Transaction status is derived from the first character of the transactionId:
 * S=SUCCESS, P=PENDING, F=FAILED.</p>
 */
@RestController
@RequestMapping("/api/payments/inquiry")
@Tag(name = "Payment Inquiry", description = "APIs for querying NEFT and RTGS transaction status")
public class PaymentInquiryController {

    private static final Logger log = LoggerFactory.getLogger(PaymentInquiryController.class);

    private final PaymentInquiryService paymentInquiryService;

    // ─── Constructor Injection ─────────────────────────────────────────────────

    public PaymentInquiryController(PaymentInquiryService paymentInquiryService) {
        this.paymentInquiryService = paymentInquiryService;
    }

    // ─── Endpoints ─────────────────────────────────────────────────────────────

    /**
     * Inquire the status of a NEFT or RTGS transaction.
     *
     * @param transactionId the transaction ID to look up
     * @param paymentType   NEFT or RTGS (IFT will return 400)
     * @return InquiryResponse with current transaction status
     */
    @Operation(
        summary     = "Inquire payment status",
        description = """
            Query the current status of a NEFT or RTGS transaction by its ID.

            **IFT does not support inquiry** — passing paymentType=IFT returns HTTP 400.

            Transaction ID prefix determines stub response:
            - Starts with **S** → SUCCESS
            - Starts with **P** → PENDING
            - Starts with **F** → FAILED
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Inquiry successful",
            content = @Content(schema = @Schema(implementation = InquiryResponse.class),
                examples = {
                    @ExampleObject(name = "SUCCESS", value = """
                        {
                          "transactionId": "S12345",
                          "paymentType": "NEFT",
                          "status": "SUCCESS",
                          "responseCode": "00",
                          "message": "NEFT transaction completed successfully",
                          "timestamp": "2024-01-15T10:30:00"
                        }"""),
                    @ExampleObject(name = "PENDING", value = """
                        {
                          "transactionId": "P12345",
                          "paymentType": "RTGS",
                          "status": "PENDING",
                          "responseCode": "01",
                          "message": "RTGS transaction is in progress",
                          "timestamp": "2024-01-15T10:30:00"
                        }""")
                })),
        @ApiResponse(responseCode = "400", description = "IFT inquiry not supported / invalid payment type",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Transaction not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{transactionId}")
    public ResponseEntity<InquiryResponse> inquirePayment(
            @Parameter(description = "Transaction ID to query", example = "S12345", required = true)
            @PathVariable String transactionId,

            @Parameter(description = "Payment type: NEFT or RTGS (IFT not supported)", example = "NEFT", required = true)
            @RequestParam String paymentType) {

        log.info("GET /api/payments/inquiry/{} paymentType={}", transactionId, paymentType);

        InquiryResponse response = paymentInquiryService.inquirePayment(transactionId, paymentType);

        log.info("GET /api/payments/inquiry returning: transactionId={}, status={}",
                 response.getTransactionId(), response.getStatus());

        return ResponseEntity.ok(response);
    }
}
