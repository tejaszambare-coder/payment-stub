package com.payment.stub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Payment Stub Application.
 *
 * <p>This application simulates a banking payment processing system
 * supporting IFT, NEFT, and RTGS payment types with full inquiry support.</p>
 *
 * <p>Swagger UI: http://localhost:8080/swagger-ui.html</p>
 *
 * @author Payment Stub Team
 * @version 1.0.0
 */
@SpringBootApplication
public class PaymentStubApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentStubApplication.class, args);
    }
}
