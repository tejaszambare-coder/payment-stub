package com.payment.stub.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI / Swagger 3 configuration for the Payment Stub application.
 *
 * <p>Swagger UI is accessible at: <a href="http://localhost:8080/swagger-ui.html">
 * http://localhost:8080/swagger-ui.html</a></p>
 *
     * <p>API JSON spec: <a href="http://localhost:8080/v3/api-docs">
 * http://localhost:8080/v3/api-docs</a></p>
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI paymentStubOpenAPI() {
        return new OpenAPI()
                .info(apiInfo())
                .servers(List.of(localServer()))
                .components(new Components());
    }

    // ─── Metadata ──────────────────────────────────────────────────────────────

    private Info apiInfo() {
        return new Info()
                .title("Payment Stub API")
                .description("""
                    ## Enterprise Banking Payment Simulator

                    Supports **IFT**, **NEFT**, and **RTGS** payment processing and inquiry.

                    ### Payment Processing Rules
                    | Type | Rule                            | Max/Min        |
                    |------|---------------------------------|----------------|
                    | IFT  | Amount < ₹5,00,000              | Max ₹4,99,999  |
                    | NEFT | Amount ≤ ₹10,00,000             | Max ₹10,00,000 |
                    | RTGS | Amount ≥ ₹2,00,000              | Min ₹2,00,000  |

                    ### Inquiry Rules
                    | Type | Inquiry Support |
                    |------|-----------------|
                    | IFT  | ❌ Not supported |
                    | NEFT | ✅ Supported     |
                    | RTGS | ✅ Supported     |

                    ### Transaction ID Prefix → Inquiry Status
                    | Prefix | Status  | Code |
                    |--------|---------|------|
                    | S      | SUCCESS | 00   |
                    | P      | PENDING | 01   |
                    | F      | FAILED  | 99   |
                    """)
                .version("1.0.0")
                .contact(new Contact()
                        .name("Payment Stub Engineering Team")
                        .email("payments-dev@bank.com"))
                .license(new License()
                        .name("Internal Use Only")
                        .url("https://internal.bank.com/license"));
    }

    private Server localServer() {
        return new Server()
                .url("http://localhost:8080")
                .description("Local Development Server");
    }
}
