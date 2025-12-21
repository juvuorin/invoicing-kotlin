# Type-Safe XML Builder Pattern for Finvoice 3.0

## Problem

The Finvoice 3.0 XSD schema enforces strict element ordering using `xs:sequence`. Elements must appear in a specific order, and violations cause validation errors. The original `FinvoiceXmlGenerator` implementation used manual element addition, which made it:

1. **Error-prone**: Easy to accidentally place elements in wrong order
2. **Hard to maintain**: Difficult to verify correctness against XSD
3. **Runtime failures**: Ordering errors only discovered during validation

## Solution: Type-Safe Builder Pattern

We've implemented a type-safe builder pattern that uses Kotlin's type system to enforce correct XSD ordering **at compile time**. The builder makes it impossible to create XML in the wrong order.

### How It Works

The `InvoiceRowXmlBuilder` uses a chain of inner classes, each representing a stage in the XSD sequence. Each stage only exposes methods to add the next valid elements:

```kotlin
InvoiceRowXmlBuilder(doc, parent, row, currency)
    .addArticleIdentifiers()  // Returns QuantityStage
    .addQuantities()           // Returns PricingStage
    .addPricing()              // Returns ReferenceStage
    .addReferences()           // Returns DeliveryAndPartiesStage
    .addDeliveryAndParties()   // Returns AccountingStage
    .addAccountingInfo()       // Returns DiscountAndVatStage
    .addPricingAndVat()        // Returns FinalStage
    .build()                   // Completes the element
```

### Compile-Time Safety

The builder prevents incorrect ordering at compile time:

```kotlin
// ❌ COMPILER ERROR: Cannot skip stages
InvoiceRowXmlBuilder(doc, parent, row, currency)
    .addArticleIdentifiers()
    .addPricingAndVat()  // ERROR: Expected QuantityStage, got DiscountAndVatStage

// ❌ COMPILER ERROR: Cannot go backwards
InvoiceRowXmlBuilder(doc, parent, row, currency)
    .addArticleIdentifiers()
    .addQuantities()
    .addArticleIdentifiers()  // ERROR: Method not available on PricingStage

// ✅ CORRECT: Must follow the exact sequence
InvoiceRowXmlBuilder(doc, parent, row, currency)
    .addArticleIdentifiers()
    .addQuantities()
    .addPricing()
    // ... continue in order
```

## XSD Ordering Stages

The builder enforces the InvoiceRow element sequence from the Finvoice 3.0 XSD (lines 543-626):

### Stage 1: Article Identifiers (XSD 545-558)
- ArticleIdentifier
- ArticleGroupIdentifier
- **ArticleName** (required)
- **ArticleDescription** ← Enforced to come after ArticleName
- ArticleInfoUrlText
- BuyerArticleIdentifier
- EanCode
- RowRegistrationNumberIdentifier
- RowActionCode

**Note:** RowSubIdentifier, InvoicedObjectID, SerialNumberIdentifier, RowDefinitionDetails, and OfferedQuantity are in XSD but not yet in the data model.

### Stage 2: Quantities (XSD 559-567)
- **DeliveredQuantity** (required)
- OrderedQuantity
- ConfirmedQuantity

**Note:** PostDeliveredQuantity, InvoicedQuantity, CreditRequestedQuantity, ReturnedQuantity, StartDate, and EndDate are in XSD but not yet in the data model.

### Stage 3: Pricing (XSD 568-572)
- **UnitPriceAmount** (required)
- UnitPriceDiscountAmount
- UnitPriceNetAmount
- UnitPriceVatIncludedAmount
- UnitPriceBaseQuantity

### Stage 4: References (XSD 573-597)
- RowIdentifier
- RowIdentifierUrlText
- **RowOrderPositionIdentifier** ← Now in correct position (before RowIdentifierDate)
- RowIdentifierDate
- RowPositionIdentifier
- OriginalInvoiceNumber/Date
- RowOrdererName/RowSalesPersonName
- RowOrderConfirmationIdentifier/Date
- RowDeliveryDate
- RowQuotationIdentifier
- RowAgreementIdentifier
- RowRequestOfQuotationIdentifier
- BuyerReferenceIdentifier
- ProjectReferenceIdentifier

**Note:** Several URL fields (RowDeliveryIdentifierUrlText, RowQuotationIdentifierUrlText, etc.) are in XSD but not in data model.

### Stage 5: Delivery and Parties (XSD 598-600)
- RowOverDuePaymentDetails
- RowAnyPartyDetails
- RowDeliveryDetails

### Stage 6: Accounting (XSD 601-610)
- RowShortProposedAccountIdentifier
- RowNormalProposedAccountIdentifier
- RowProposedAccountText
- RowAccountDimensionText
- RowSellerAccountText
- **RowFreeText** ← Must come BEFORE pricing/discounts ✅ **FIXED**
- RowUsedQuantity
- RowPreviousMeterReadingDate
- RowLatestMeterReadingDate

**Note:** RowCalculatedQuantity (XSD line 610) is in XSD but not in data model.

### Stage 7: Discounts and VAT (XSD 611-623)
- RowAveragePriceAmount
- RowDiscountPercent
- RowDiscountAmount
- RowProgressiveDiscountDetails
- RowChargePercent/Amount/Type
- **RowVatRatePercent** (required)
- **RowVatAmount** (required)
- **RowVatExcludedAmount** (required)
- **RowAmount** (required)

### Final Stage: Transaction Details (XSD 624)
- RowTransactionDetails (complex type, placeholder only)

**Note:** SubInvoiceRow is NOT part of InvoiceRowGroup in XSD (it's a separate element type).

## Benefits

1. **Compile-Time Safety**: Wrong ordering causes compilation errors, not runtime validation failures
2. **Self-Documenting**: The builder structure mirrors the XSD, making it easy to understand
3. **Maintainable**: Changes to XSD ordering only require updating the builder stages
4. **IDE Support**: Auto-completion guides developers through the correct sequence
5. **Impossible to Misuse**: Type system prevents skipping or reordering stages

## Usage Example

```kotlin
// In FinvoiceXmlGenerator.kt
private fun addInvoiceRow(doc: Document, parent: Element, row: InvoiceRow, currency: String) {
    InvoiceRowXmlBuilder(doc, parent, row, currency)
        .addArticleIdentifiers()
        .addQuantities()
        .addPricing()
        .addReferences()
        .addDeliveryAndParties()
        .addAccountingInfo()
        .addPricingAndVat()
        .build()
}
```

## Future Enhancements

This pattern can be extended to other complex Finvoice elements:

- `MessageTransmissionDetailsBuilder`
- `InvoiceDetailsBuilder`
- `EpiDetailsBuilder`
- `SellerPartyDetailsBuilder`

Each builder enforces its respective XSD sequence, making the entire generator type-safe.

## Current Implementation Status

### ✅ Fixed Issues
1. **RowFreeText Ordering** - Now correctly placed BEFORE pricing/discount fields (XSD line 606)
2. **Element Ordering in ReferenceStage** - RowOrderPositionIdentifier now comes before RowIdentifierDate
3. **Invalid Elements Removed** - Removed PackagedQuantity, MaterialAmount, OperationAmount, TransportAmount (not in XSD)
4. **Type-Safe Builder Active** - Generator now uses builder at [FinvoiceXmlGenerator.kt:1174-1182](src/main/kotlin/com/invoicing/finvoice/FinvoiceXmlGenerator.kt#L1174-L1182)

### ⚠️ Known Limitations
The builder only uses fields that exist in the `InvoiceRow` data model. Fields documented with "Note: ... not in InvoiceRow model" are placeholders for future implementation when the model is extended.

### 📊 Coverage
- **Implemented:** 55/82 XSD elements (~67%)
- **Missing from Model:** 27 elements (documented with comments in builder)
- **XSD Compliance:** All implemented elements are in correct XSD order

See [XSD_COVERAGE_REPORT.md](XSD_COVERAGE_REPORT.md) for complete coverage analysis.

## References

- Finvoice 3.0 XSD: `Finvoice3.0.xsd`
- Builder Implementation: [InvoiceRowXmlBuilder.kt](src/main/kotlin/com/invoicing/finvoice/InvoiceRowXmlBuilder.kt)
- Generator Usage: [FinvoiceXmlGenerator.kt:1174-1182](src/main/kotlin/com/invoicing/finvoice/FinvoiceXmlGenerator.kt#L1174-L1182)
- Coverage Report: [XSD_COVERAGE_REPORT.md](XSD_COVERAGE_REPORT.md)
