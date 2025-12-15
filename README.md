# Shopping Cart API

A Spring Boot application for calculating shopping cart totals with dynamic pricing based on client types.

## Features

*   **Logic**: Calculates cart totals ensuring correct pricing rules.
*   **Polymorphism**: Handles different `Client` types (`Individual`, `Professional`) using Jackson and Java Records.
*   **Java 21 Features**: Uses "Pattern Matching for Switch" and Sealed Classes.
*   **Global Exception Handling**: Centralized error management with structured JSON responses.
*   **Testing**: Includes Unit and Integration tests.

## Tech Stack

*   **Java**: 21 (Compatible with JDK 21+)
*   **Framework**: Spring Boot 3.3.0
*   **Build Tool**: Maven

## Requirements

*   JDK 21 or higher (Tested with JDK 25)
*   Maven 3.x

## How to Run

1.  **Clone the repository**.
2.  **Build the project**:
    ```bash
    mvn clean install
    ```
3.  **Run the application**:
    ```bash
    mvn spring-boot:run
    ```

## API Usage

### Endpoint: Calculate Total
`POST /api/v1/cart/calculate`

### Request Body Examples

#### 1. Individual Client
```json
{
    "client": {
        "type": "INDIVIDUAL",
        "clientId": "IND-001",
        "firstName": "John",
        "lastName": "Doe"
    },
    "items": [
        { "product": "HIGH_END_PHONE", "quantity": 1 }
    ]
}
```

#### 2. Professional Client (High Revenue)
```json
{
    "client": {
        "type": "PROFESSIONAL",
        "clientId": "PROF-001",
        "companyName": "Tech Corp",
        "registrationNumber": "HRB98765",
        "annualRevenue": 15000000
    },
    "items": [
        { "product": "HIGH_END_PHONE", "quantity": 10 }
    ]
}
```

### Postman Collection
A ready-to-use Postman collection is included in the root directory: `ShoppingCart_Postman_Collection.json`. Import this file into Postman to test all scenarios.

## API Documentation (Swagger/OpenAPI)

The application includes `springdoc-openapi` for automatic API documentation generation.

### Swagger UI
Run the application and visit:
[http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

### OpenAPI Spec
The OpenAPI JSON specification is available at:
[http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

### Generating Spec File
You can regenerate the `openapi.json` file by running the dedicated test:
```bash
mvn test -Dtest=OpenApiGeneratorTest
```

## Testing

Run the automated tests using:
```bash
mvn test
```
This runs validation for:
*   JSON Deserialization (Polymorphic types)
*   Business Logic (Pricing rules)
*   Exception Handling (Bad Requests, Server Errors)
