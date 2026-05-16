# Payment Stub — Enterprise Payment Processing Simulator

> Java 17 · Spring Boot 3.2 · Maven · OpenAPI 3 (Swagger)

---

## 🏗️ Architecture Overview

```
com.payment.stub
├── controller/          → REST layer (thin, no business logic)
│   ├── PaymentController
│   └── PaymentInquiryController
├── service/             → Orchestration / business flow
│   ├── PaymentService
│   └── PaymentInquiryService
├── processor/
│   ├── payment/         → Strategy: payment type processors
│   │   ├── PaymentProcessor (interface)
│   │   ├── IFTProcessor
│   │   ├── NEFTProcessor
│   │   └── RTGSProcessor
│   └── inquiry/         → Strategy: inquiry processors
│       ├── InquiryProcessor (interface)
│       ├── NEFTInquiryProcessor
│       └── RTGSInquiryProcessor
├── factory/             → Factory: processor resolution
│   ├── PaymentProcessorFactory
│   └── InquiryProcessorFactory
├── dto/                 → Data Transfer Objects
│   ├── PaymentRequest
│   ├── PaymentResponse
│   ├── InquiryResponse
│   └── ErrorResponse
├── enums/
│   ├── PaymentType
│   └── PaymentStatus
├── exception/           → Domain exceptions + global handler
│   ├── PaymentNotFoundException
│   ├── InvalidPaymentTypeException
│   └── GlobalExceptionHandler
└── config/
    └── SwaggerConfig
```

---

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Maven 3.8+

### Build & Run

```bash
cd payment-stub
mvn clean install
mvn spring-boot:run
```

### Access Swagger UI
```
http://localhost:8080/swagger-ui.html
```

### OpenAPI JSON
```
http://localhost:8080/v3/api-docs
```

---

## 📐 Design Patterns Used

| Pattern   | Where Used                                      |
|-----------|-------------------------------------------------|
| Strategy  | `PaymentProcessor`, `InquiryProcessor` — each payment type has its own impl |
| Factory   | `PaymentProcessorFactory`, `InquiryProcessorFactory` — resolves strategy by type |
| Template  | `GlobalExceptionHandler` — uniform error shape  |

---

## 📋 Business Rules

### Payment Processing

| Type | Rule                       | SUCCESS Condition      |
|------|----------------------------|------------------------|
| IFT  | Internal Fund Transfer     | amount < 500,000       |
| NEFT | National Electronic Funds  | amount ≤ 1,000,000     |
| RTGS | Real Time Gross Settlement | amount ≥ 200,000       |

### Payment Inquiry

| Type | Inquiry Support | Notes               |
|------|-----------------|---------------------|
| IFT  | ❌ NO           | Returns 400         |
| NEFT | ✅ YES          |                     |
| RTGS | ✅ YES          |                     |

### Inquiry Status (Stub Logic)

| TransactionId Prefix | Status  | Response Code |
|----------------------|---------|---------------|
| S                    | SUCCESS | 00            |
| P                    | PENDING | 01            |
| F                    | FAILED  | 99            |
| Other/Unknown        | 404     | –             |

---

## 🧪 cURL Examples

### Payment Processing

#### RTGS — SUCCESS
```bash
curl -X POST http://localhost:8080/api/payments \
  -H "Content-Type: application/json" \
  -d '{
    "transactionId": "TXN12345",
    "senderAccount": "SBIN000123",
    "receiverAccount": "HDFC000456",
    "amount": 250000,
    "paymentType": "RTGS",
    "remarks": "Vendor Payment"
  }'
```
**Expected:**
```json
{
  "transactionId": "TXN12345",
  "paymentType": "RTGS",
  "status": "SUCCESS",
  "responseCode": "00",
  "message": "RTGS transaction completed successfully",
  "timestamp": "2024-01-15T10:30:00"
}
```

---

#### RTGS — FAILED (below minimum)
```bash
curl -X POST http://localhost:8080/api/payments \
  -H "Content-Type: application/json" \
  -d '{
    "transactionId": "TXN00001",
    "senderAccount": "SBIN000123",
    "receiverAccount": "HDFC000456",
    "amount": 100000,
    "paymentType": "RTGS",
    "remarks": "Below RTGS minimum"
  }'
```
**Expected:**
```json
{
  "transactionId": "TXN00001",
  "paymentType": "RTGS",
  "status": "FAILED",
  "responseCode": "99",
  "message": "RTGS transaction failed: amount must be at least INR 200000"
}
```

---

#### NEFT — SUCCESS
```bash
curl -X POST http://localhost:8080/api/payments \
  -H "Content-Type: application/json" \
  -d '{
    "transactionId": "TXN00002",
    "senderAccount": "AXIS000789",
    "receiverAccount": "ICIC000321",
    "amount": 500000,
    "paymentType": "NEFT",
    "remarks": "Salary Transfer"
  }'
```

---

#### IFT — SUCCESS
```bash
curl -X POST http://localhost:8080/api/payments \
  -H "Content-Type: application/json" \
  -d '{
    "transactionId": "TXN00003",
    "senderAccount": "SBIN000111",
    "receiverAccount": "SBIN000222",
    "amount": 100000,
    "paymentType": "IFT",
    "remarks": "Internal transfer"
  }'
```

---

#### Validation Error — Missing Fields
```bash
curl -X POST http://localhost:8080/api/payments \
  -H "Content-Type: application/json" \
  -d '{"amount": 100000, "paymentType": "NEFT"}'
```
**Expected HTTP 400:**
```json
{
  "errorCode": "VALIDATION_ERROR",
  "errorMessage": "transactionId is mandatory; senderAccount is mandatory; receiverAccount is mandatory",
  "timestamp": "2024-01-15T10:30:00",
  "path": "/api/payments"
}
```

---

### Payment Inquiry

#### NEFT — SUCCESS
```bash
curl "http://localhost:8080/api/payments/inquiry/S12345?paymentType=NEFT"
```
**Expected:**
```json
{
  "transactionId": "S12345",
  "paymentType": "NEFT",
  "status": "SUCCESS",
  "responseCode": "00",
  "message": "NEFT transaction completed successfully",
  "timestamp": "2024-01-15T10:30:00"
}
```

---

#### RTGS — PENDING
```bash
curl "http://localhost:8080/api/payments/inquiry/P12345?paymentType=RTGS"
```
**Expected:**
```json
{
  "transactionId": "P12345",
  "paymentType": "RTGS",
  "status": "PENDING",
  "responseCode": "01",
  "message": "RTGS transaction is in progress"
}
```

---

#### NEFT — FAILED
```bash
curl "http://localhost:8080/api/payments/inquiry/F12345?paymentType=NEFT"
```

---

#### IFT Inquiry — NOT SUPPORTED
```bash
curl "http://localhost:8080/api/payments/inquiry/S12345?paymentType=IFT"
```
**Expected HTTP 400:**
```json
{
  "errorCode": "INVALID_PAYMENT_TYPE",
  "errorMessage": "IFT does not support payment inquiry",
  "timestamp": "2024-01-15T10:30:00",
  "path": "/api/payments/inquiry/S12345"
}
```

---

#### Transaction Not Found
```bash
curl "http://localhost:8080/api/payments/inquiry/X99999?paymentType=NEFT"
```
**Expected HTTP 404:**
```json
{
  "errorCode": "PAYMENT_NOT_FOUND",
  "errorMessage": "No NEFT transaction found for ID: X99999",
  "timestamp": "2024-01-15T10:30:00",
  "path": "/api/payments/inquiry/X99999"
}
```

---

## 🔮 Future Extension — IMPS & UPI

The system is architected for zero-breaking-change extension:

### Step 1: Add to PaymentType enum
```java
// enums/PaymentType.java
IMPS,   // Immediate Payment Service
UPI;    // Unified Payments Interface
```

### Step 2: Implement PaymentProcessor
```java
// processor/payment/IMPSProcessor.java
@Component
public class IMPSProcessor implements PaymentProcessor {
    // IMPS: max ₹5,00,000; 24x7
    @Override
    public PaymentResponse process(PaymentRequest request) { ... }
}
```

### Step 3: Implement InquiryProcessor (if needed)
```java
// processor/inquiry/IMPSInquiryProcessor.java
@Component
public class IMPSInquiryProcessor implements InquiryProcessor {
    @Override
    public InquiryResponse inquire(String transactionId) { ... }
}
```

### Step 4: Register in factories
```java
// PaymentProcessorFactory
case IMPS -> impsProcessor;
case UPI  -> upiProcessor;

// InquiryProcessorFactory
case IMPS -> impsInquiryProcessor;
case UPI  -> upiInquiryProcessor;
```

> No existing code changes. No regressions. Open/Closed Principle in action.

---

## 📦 Running Tests

```bash
mvn test
```

---

## 🔧 IntelliJ Import

1. File → Open → select `payment-stub/` folder
2. Choose "Open as Maven Project"
3. Wait for Maven sync
4. Run `PaymentStubApplication.main()`
5. Open: http://localhost:8080/swagger-ui.html
