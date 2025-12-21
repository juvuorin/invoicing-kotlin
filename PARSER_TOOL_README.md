# Finvoice XML Parser Tool

A command-line tool for parsing Finvoice 3.0 XML files and displaying the resulting Kotlin objects in a readable tree format.

## Usage

### Method 1: Using Gradle directly

```bash
# Windows
gradlew.bat parseFinvoice --args="samples/consulting_invoice.xml"

# Linux/Mac
./gradlew parseFinvoice --args="samples/consulting_invoice.xml"
```

### Method 2: Using the batch script (Windows)

```bash
parse-invoice.bat samples/consulting_invoice.xml
```

### Method 3: Without arguments (shows available samples)

```bash
gradlew.bat parseFinvoice
```

## Output Format

The tool displays a tree-structured view of the parsed Finvoice object:

```
================================================================================
Parsing Finvoice XML: C:\...\samples\consulting_invoice.xml
================================================================================

┌─ Finvoice Object
│
├─ Version: 3.0
│
├─ Message Transmission Details
│  ├─ Sender: 003712345678 (DABAFIHH)
│  ├─ Receiver: 003798765432 (DABAFIHH)
│  └─ Message: MSG-2024-001 @ 2024-03-15T10:30
│
├─ Seller Party Details
│  ├─ ID: 003712345678
│  ├─ Name: Consulting Services Oy
│  ├─ Email: billing@consulting.fi
│  └─ VAT: FI12345678
│
├─ Invoice Rows (1)
│  └─ Row 1
│      ├─ Article Name: Consulting services
│      ├─ Description: Software architecture consulting
│      └─ Row Amount: 1240.00
│
└─ EPI Details
   ├─ IBAN: FI2112345600000785
   └─ Amount: 1240.00

================================================================================
✓ Parsing completed successfully
================================================================================
```

## Use Cases

1. **Debugging Parser Issues** - Quickly verify what the parser extracts from XML files
2. **Validating Sample Files** - Ensure sample XMLs are parsed correctly
3. **Understanding Data Structure** - See the object hierarchy created from XML
4. **Testing Round-trip** - Parse XML → inspect objects → generate XML again
5. **Learning** - Understand the Finvoice 3.0 data model

## Available Sample Files

- `samples/consulting_invoice.xml` - Simple consulting invoice
- `samples/product_invoice.xml` - Multi-row product invoice
- `samples/discount_invoice.xml` - Invoice with discounts
- `samples/delivery_invoice.xml` - Invoice with delivery details

## Error Handling

If parsing fails, the tool will display:
- The error message
- Stack trace for debugging
- Exit code 1

Example:
```
================================================================================
✗ Parsing failed: Required element 'ArticleName' not found
================================================================================
```

## Implementation

The tool is implemented in [FinvoiceParserTool.kt](src/main/kotlin/com/invoicing/finvoice/FinvoiceParserTool.kt) and uses:
- `FinvoiceXmlParser` - Parses XML to Kotlin objects
- Tree-style formatting for readable output
- Color-coded symbols (✓ ✗ ├ └ │)

## Adding Custom Fields

To display additional fields from the Finvoice object:

1. Edit `FinvoiceParserTool.kt`
2. Add print statements in the `printFinvoice()` function
3. Rebuild with `gradlew compileKotlin`

Example:
```kotlin
// Add to printFinvoice function
finvoice.invoiceDetails.invoicingPeriodStartDate?.let {
    println("│  ├─ Period Start: $it")
}
```
