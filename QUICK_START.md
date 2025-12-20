# Quick Start Guide - Invoicing API (Kotlin)

## ✅ Your Invoicing API is Running!

The server is currently running at **http://localhost:8080**

## 🚀 How to Run in VSCode

### Option 1: Using the Batch File
Double-click `START.bat` in the `server/invoicing-kotlin` folder

### Option 2: Using VSCode Terminal
```bash
cd server/invoicing-kotlin
gradlew.bat run
```

### Option 3: Using VSCode Tasks
1. Press `Ctrl+Shift+P`
2. Type "Tasks: Run Task"
3. Select "Run"

## 📝 API Examples

### 1. Check Server Health
```bash
curl http://localhost:8080/health
```

### 2. Create a Purchase Invoice
```bash
curl -X POST http://localhost:8080/api/purchase-invoices \
  -H "Content-Type: application/json" \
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

### 3. Get All Purchase Invoices
```bash
curl http://localhost:8080/api/purchase-invoices
```

### 4. Get a Specific Invoice
```bash
curl http://localhost:8080/api/purchase-invoices/1
```

### 5. Update Invoice Status (Type-Safe!)
```bash
# Valid transition: RECEIVED → UNFINISHED
curl -X PATCH http://localhost:8080/api/purchase-invoices/1/status \
  -H "Content-Type: application/json" \
  -d '{"newStatus":"UNFINISHED"}'

# Response: {"success":true,"message":"Purchase invoice processing started"}
```

### 6. Try an Invalid Transition (Will Be Rejected!)
```bash
# Invalid: RECEIVED → APPROVED (skips UNFINISHED and IN_APPROVAL)
curl -X PATCH http://localhost:8080/api/purchase-invoices/1/status \
  -H "Content-Type: application/json" \
  -d '{"newStatus":"APPROVED"}'

# Response: {"success":false,"error":"Invalid purchase invoice status transition"}
```

## 🔐 Valid Status Transitions

### Purchase Invoice Flow
```
RECEIVED → UNFINISHED → IN_APPROVAL → APPROVED → PAID
   ↓           ↓            ↓            ↓
REJECTED   REJECTED     REJECTED     REJECTED
```

### Sales Invoice Flow
```
DRAFT → SENT → OPEN → PAID
  ↓       ↓      ↓       ↓
CANCELLED CANCELLED CANCELLED CANCELLED (refund)
```

## 🧪 Running Tests
```bash
cd server/invoicing-kotlin
gradlew.bat test
```

## 🛑 Stopping the Server
Press `Ctrl+C` in the terminal where the server is running

## 📚 Full Documentation
See `README.md` for complete API documentation and architecture details

## 🎯 What's Different from the Haskell Version?

This is a **direct port** of the Haskell invoicing API to Kotlin:
- ✅ Same type-safe status transitions
- ✅ Same authorization roles
- ✅ Same audit logging
- ✅ Same business logic

Just implemented in Kotlin instead of Haskell!

## 🔧 Troubleshooting

**Port 8080 already in use?**
```bash
# Windows: Find and kill the process
netstat -ano | findstr :8080
taskkill /F /PID <PID>
```

**Build errors?**
```bash
gradlew.bat clean build
```
