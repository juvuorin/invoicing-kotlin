# Invoicing API - Kotlin Edition

A type-safe invoicing REST API ported from Haskell to Kotlin, featuring:

- **Type-safe status transitions** using sealed classes
- **Role-based authorization** (Admin, Approver, Accounting Clerk, Sales Manager, Viewer)
- **Double-entry bookkeeping** accounting module with automatic transaction recording
- **Audit logging** for all status changes
- **RESTful API** using Ktor framework
- **SQLite database** with Exposed ORM
- **Comprehensive test suite** using Kotest

## Architecture

This is a direct port of the Haskell invoicing application, maintaining the same business logic and type safety guarantees:

- **Domain Types**: Immutable data classes for invoices and line items
- **Status Transitions**: Compile-time safe state machines for purchase and sales invoices
- **Authorization**: Role-based access control with fine-grained permissions
- **Accounting**: Complete double-entry bookkeeping system with journal entries, general ledger, and trial balance
- **Persistence**: Exposed ORM for type-safe database operations

## Running in VSCode

### Prerequisites

- Java 17 or higher
- Kotlin extension for VSCode (recommended)

### Build and Run

1. **Build the project:**
   ```bash
   ./gradlew build
   ```

2. **Run the server:**
   ```bash
   ./gradlew run
   ```

   The server will start on `http://localhost:8080`

3. **Run tests:**
   ```bash
   ./gradlew test
   ```

### VSCode Tasks

Use the built-in tasks (Ctrl+Shift+P → "Tasks: Run Task"):
- **Build**: Compile the project
- **Run**: Start the server
- **Test**: Run the test suite

## API Endpoints

### Purchase Invoices

- `GET /api/purchase-invoices` - List all purchase invoices
- `GET /api/purchase-invoices/{id}` - Get purchase invoice by ID
- `POST /api/purchase-invoices` - Create a new purchase invoice
- `PATCH /api/purchase-invoices/{id}/status` - Update invoice status

### Sales Invoices

- `GET /api/sales-invoices` - List all sales invoices
- `POST /api/sales-invoices` - Create a new sales invoice

### Health Check

- `GET /health` - Health check endpoint

## Status Transitions

### Purchase Invoice States

```
Received → Unfinished → InApproval → Approved → Paid
           ↓                ↓           ↓
        Rejected        Rejected    Rejected
```

### Sales Invoice States

```
Draft → Sent → Open → Paid
  ↓      ↓      ↓       ↓
Cancelled  Cancelled  Cancelled  Cancelled (refund)
```

## Authorization Roles

- **Admin**: Full access to all operations
- **Approver**: Can approve/reject purchase invoices in approval status
- **Accounting Clerk**: Can process invoices but not approve them
- **Sales Manager**: Full control over sales invoices only
- **Viewer**: Read-only access

## Example Usage

### Create a Purchase Invoice

```bash
curl -X POST http://localhost:8080/api/purchase-invoices \\
  -H "Content-Type: application/json" \\
  -d '{
    "supplierName": "ACME Corp",
    "date": "2024-01-15",
    "dueDate": "2024-02-15",
    "lineItems": [{
      "description": "Consulting services",
      "quantity": 10,
      "unitPrice": 100.0,
      "vatRate": 0.24,
      "totalExclVat": 1000.0,
      "vatAmount": 240.0,
      "totalInclVat": 1240.0
    }],
    "totalExclVat": 1000.0,
    "totalVat": 240.0,
    "totalInclVat": 1240.0,
    "status": "RECEIVED"
  }'
```

### Update Invoice Status

```bash
curl -X PATCH http://localhost:8080/api/purchase-invoices/1/status \\
  -H "Content-Type: application/json" \\
  -d '{
    "newStatus": "UNFINISHED"
  }'
```

## Project Structure

```
src/
├── main/kotlin/com/invoicing/
│   ├── Application.kt           # Main entry point and REST API
│   ├── domain/
│   │   ├── Types.kt             # Domain models
│   │   ├── Serializers.kt       # JSON serialization
│   │   ├── StatusTransitions.kt # State machine logic
│   │   └── Authorization.kt     # Role-based access control
│   └── persistence/
│       └── Database.kt          # Database schema and queries
└── test/kotlin/com/invoicing/
    └── StatusTransitionsTest.kt # Test suite
```

## Comparison with Haskell Version

| Feature | Haskell | Kotlin |
|---------|---------|--------|
| **Type Safety** | GADTs with singleton types | Sealed classes with enums |
| **Database** | Persistent ORM | Exposed ORM |
| **Web Framework** | Servant | Ktor |
| **Testing** | HSpec + QuickCheck | Kotest |
| **Concurrency** | STM | Coroutines (not used yet) |
| **Pattern Matching** | Native | When expressions |

Both versions maintain the same business logic and type safety guarantees, just expressed in different type systems.
