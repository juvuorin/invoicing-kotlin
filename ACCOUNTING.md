# Accounting Module

The invoicing application now includes a complete double-entry bookkeeping accounting module that automatically records all financial transactions related to invoices.

## Features

### 1. Chart of Accounts

The system uses a standard chart of accounts with the following account types:
- **Assets**: Cash, Bank Account, Accounts Receivable, VAT Receivable
- **Liabilities**: Accounts Payable, VAT Payable
- **Equity**: Retained Earnings
- **Revenue**: Sales Revenue
- **Expenses**: Purchases, Cost of Goods Sold

### 2. Automatic Transaction Recording

#### Purchase Invoices

**When a purchase invoice is created:**
```
DR Purchases (expense)           1,000.00
DR VAT Receivable (asset)          240.00
   CR Accounts Payable (liability)         1,240.00
```

**When a purchase invoice is marked as PAID:**
```
DR Accounts Payable (liability)  1,240.00
   CR Bank Account (asset)                 1,240.00
```

#### Sales Invoices

**When a sales invoice is created:**
```
DR Accounts Receivable (asset)   1,240.00
   CR Sales Revenue (revenue)              1,000.00
   CR VAT Payable (liability)                240.00
```

**When a sales invoice is marked as PAID:**
```
DR Bank Account (asset)          1,240.00
   CR Accounts Receivable (asset)          1,240.00
```

### 3. Journal Entries

All transactions are recorded as journal entries with:
- Transaction type (PURCHASE_INVOICE_CREATED, PURCHASE_INVOICE_PAID, etc.)
- Date
- Description
- Reference to the source invoice
- Multiple lines (debits and credits)
- Automatic balance validation (total debits must equal total credits)

### 4. General Ledger

All journal entry lines are posted to the general ledger, creating a complete audit trail of all financial transactions.

### 5. Trial Balance

The system can generate a trial balance showing:
- All accounts with activity
- Debit and credit totals for each account
- Current balance for each account
- Verification that total debits equal total credits

## API Endpoints

### Chart of Accounts
```bash
# Get all accounts
GET /api/accounting/accounts
```

### Journal Entries
```bash
# Get all journal entries
GET /api/accounting/journal-entries

# Get journal entries for a specific invoice
GET /api/accounting/journal-entries/{referenceType}/{referenceId}
# Example: GET /api/accounting/journal-entries/PurchaseInvoice/1
```

### Trial Balance
```bash
# Get trial balance (defaults to current date)
GET /api/accounting/trial-balance

# Get trial balance as of a specific date
GET /api/accounting/trial-balance?asOfDate=2025-12-31
```

### Account Balance
```bash
# Get balance for a specific account
GET /api/accounting/accounts/{accountId}/balance
```

## Example Usage

### 1. Create a Purchase Invoice

```bash
curl -X POST http://localhost:8080/api/purchase-invoices \
  -H "Content-Type: application/json" \
  -d '{
    "supplierName": "Office Supplies Inc",
    "date": "2025-12-20",
    "dueDate": "2026-01-20",
    "lineItems": [{
      "description": "Office supplies",
      "quantity": 10,
      "unitPrice": 100,
      "vatRate": 0.24,
      "totalExclVat": 1000,
      "vatAmount": 240,
      "totalInclVat": 1240
    }],
    "totalExclVat": 1000,
    "totalVat": 240,
    "totalInclVat": 1240,
    "status": "RECEIVED"
  }'
```

This automatically creates a journal entry:
- DR Purchases: 1,000.00
- DR VAT Receivable: 240.00
- CR Accounts Payable: 1,240.00

### 2. Mark Invoice as Paid

```bash
# First transition through required states
curl -X PATCH http://localhost:8080/api/purchase-invoices/1/status \
  -H "Content-Type: application/json" \
  -d '{"newStatus": "UNFINISHED"}'

curl -X PATCH http://localhost:8080/api/purchase-invoices/1/status \
  -H "Content-Type: application/json" \
  -d '{"newStatus": "IN_APPROVAL"}'

curl -X PATCH http://localhost:8080/api/purchase-invoices/1/status \
  -H "Content-Type: application/json" \
  -d '{"newStatus": "APPROVED"}'

curl -X PATCH http://localhost:8080/api/purchase-invoices/1/status \
  -H "Content-Type: application/json" \
  -d '{"newStatus": "PAID"}'
```

The final status change automatically creates a payment journal entry:
- DR Accounts Payable: 1,240.00
- CR Bank Account: 1,240.00

### 3. View Journal Entries

```bash
curl http://localhost:8080/api/accounting/journal-entries/PurchaseInvoice/1
```

### 4. Check Trial Balance

```bash
curl http://localhost:8080/api/accounting/trial-balance
```

## Database Schema

### Accounts Table
- id, code, name, type, description, is_active, created_at

### Journal Entries Table
- id, transaction_type, date, description, reference_type, reference_id
- total_debits, total_credits, is_balanced, created_by, created_at

### Journal Entry Lines Table
- id, journal_entry_id, account_id, entry_type (DEBIT/CREDIT), amount, description

### General Ledger Table
- id, account_id, journal_entry_id, date, entry_type, amount
- description, reference_type, reference_id, created_at

## Accounting Principles

The system follows standard double-entry bookkeeping principles:

1. **Every transaction affects at least two accounts**
2. **Total debits always equal total credits**
3. **Assets and Expenses increase with debits, decrease with credits**
4. **Liabilities, Equity, and Revenue increase with credits, decrease with debits**
5. **All transactions are immutable once posted** (no deletion, only reversal entries)

## Future Enhancements

Potential additions to the accounting module:
- Profit & Loss statement
- Balance Sheet
- Cash Flow statement
- Manual journal entries
- Account reconciliation
- Multi-currency support
- Budget tracking
- Financial reporting
