# 100% XSD Coverage Implementation Plan

**Goal:** Achieve complete Finvoice 3.0 XSD compliance
**Current Coverage:** 82%
**Target Coverage:** 100%
**Estimated Effort:** 16-24 hours

## Phase 1: Critical Structural Fixes (MUST DO FIRST)

### 1.1 Fix PartialPaymentDetails Structure ⚠️ BREAKING CHANGE
**Impact:** HIGH - Changes data model structure
**File:** `FinvoiceModels.kt`

**Current (WRONG):**
```kotlin
data class PartialPaymentDetails(
    val partialPaymentVatExcludedAmount: BigDecimal? = null,
    val partialPaymentVatIncludedAmount: BigDecimal? = null,
    val partialPaymentDueDate: LocalDate? = null
)
```

**Should be:**
```kotlin
data class PartialPaymentDetails(
    val partialPaymentVatExcludedAmount: List<BigDecimal>? = null,
    val partialPaymentVatIncludedAmount: List<BigDecimal>? = null,
    val partialPaymentDueDate: List<LocalDate>? = null,
    val partialPaymentReferenceIdentifier: List<String>? = null
)
```

**Also affects:**
- `FinvoiceXmlGenerator.kt` - Update `addPartialPaymentDetails()` method
- `FinvoiceXmlParser.kt` - Update parsing logic

### 1.2 Fix Cardinality Mismatches ⚠️ BREAKING CHANGE
**Impact:** HIGH - Changes field types

**InvoiceRow changes:**
```kotlin
// Change from:
val deliveredQuantity: BigDecimal
val articleGroupIdentifier: String? = null

// To:
val deliveredQuantity: List<Quantity>  // Multiple quantities with QuantityType
val articleGroupIdentifier: List<String>? = null
```

**SellerPartyDetails changes:**
```kotlin
// Change from:
val sellerCode: String? = null

// To:
val sellerCode: List<String>? = null
```

## Phase 2: Add Missing Model Fields

### 2.1 MessageTransmissionDetails (80% → 100%)
**File:** `FinvoiceModels.kt`

Add:
```kotlin
data class MessageTransmissionDetails(
    // ... existing fields ...
    val specificationIdentifier: String? = null  // NEW
)
```

### 2.2 SellerPartyDetails (85% → 100%)
**File:** `FinvoiceModels.kt`

Add:
```kotlin
data class SellerPartyDetails(
    // ... existing fields ...
    val sellerPartyIdentifierUrlText: String? = null,  // NEW
    val sellerCountrySubdivision: String? = null,  // NEW
    val sellerOrganisationTaxCode: String? = null,  // NEW (CRITICAL)
    val sellerOrganisationTaxCodeUrlText: String? = null  // NEW
)

data class SellerInformationDetails(
    // ... existing fields ...
    val sellerOfficialCountrySubdivision: String? = null  // NEW
)
```

### 2.3 BuyerPartyDetails (90% → 100%)
**File:** `FinvoiceModels.kt`

Add:
```kotlin
data class BuyerPartyDetails(
    // ... existing fields ...
    val buyerCountrySubdivision: String? = null,  // NEW
    val buyerOrganisationTaxCode: String? = null  // NEW (CRITICAL)
)
```

### 2.4 DeliveryPartyDetails (88% → 100%)
**File:** `FinvoiceModels.kt`

Add:
```kotlin
data class DeliveryPartyDetails(
    // ... existing fields ...
    val deliveryCountrySubdivision: String? = null,  // NEW
    val deliveryOrganisationTaxCode: String? = null  // NEW (CRITICAL)
)

// Add completely missing DelivererDetails
data class DelivererDetails(
    val delivererIdentifier: String? = null,
    val delivererName: String? = null,
    val delivererCountryCode: String? = null,
    val delivererCountryName: String? = null,
    val delivererCountrySubdivision: String? = null
)
```

### 2.5 InvoiceDetails (95% → 100%)
**File:** `FinvoiceModels.kt`

Add to `PaymentTermsDetails`:
```kotlin
data class PaymentTermsDetails(
    // ... existing fields ...
    val freeText: List<String>? = null,  // NEW (different from PaymentTermsFreeText)
    val cashDiscountExcludingVatAmount: BigDecimal? = null,  // NEW
    val cashDiscountVatDetails: List<CashDiscountVatDetail>? = null  // NEW (complex)
)

data class CashDiscountVatDetail(
    val cashDiscountVatPercent: BigDecimal,
    val cashDiscountVatAmount: BigDecimal
)
```

Add to `InvoiceDetails`:
```kotlin
data class InvoiceDetails(
    // ... existing fields ...
    val reducedInvoiceVatIncludedAmount: BigDecimal? = null  // NEW
)
```

### 2.6 InvoiceRow (67% → 100%) - LARGEST CHANGE
**File:** `FinvoiceModels.kt`

Add 27 missing fields:
```kotlin
data class InvoiceRow(
    // ... existing fields ...

    // Article identification (Stage 1)
    val rowSubIdentifier: String? = null,  // NEW
    val invoicedObjectID: InvoicedObjectID? = null,  // NEW (complex type)
    val serialNumberIdentifier: String? = null,  // NEW

    // Quantities (Stage 2)
    val offeredQuantity: List<BigDecimal>? = null,  // NEW (unbounded)
    val postDeliveredQuantity: BigDecimal? = null,  // NEW
    val invoicedQuantity: List<BigDecimal>? = null,  // NEW (unbounded)
    val creditRequestedQuantity: BigDecimal? = null,  // NEW
    val returnedQuantity: BigDecimal? = null,  // NEW
    val startDate: LocalDate? = null,  // NEW
    val endDate: LocalDate? = null,  // NEW

    // References (Stage 4)
    val originalInvoiceReference: List<OriginalInvoiceReference>? = null,  // NEW (complex)
    val rowDeliveryIdentifier: String? = null,  // NEW
    val rowDeliveryIdentifierUrlText: String? = null,  // NEW
    val rowQuotationIdentifierUrlText: String? = null,  // NEW
    val rowAgreementIdentifierUrlText: String? = null,  // NEW
    val rowRequestOfQuotationIdentifierUrlText: String? = null,  // NEW
    val rowPriceListIdentifier: String? = null,  // NEW
    val rowPriceListIdentifierUrlText: String? = null,  // NEW

    // Delivery details (Stage 5)
    val rowDelivererIdentifier: String? = null,  // NEW
    val rowDelivererName: String? = null,  // NEW
    val rowDelivererCountryCode: String? = null,  // NEW
    val rowDelivererCountryName: String? = null,  // NEW
    val rowDelivererCountrySubdivision: String? = null,  // NEW

    // Accounting (Stage 6)
    val rowCalculatedQuantity: BigDecimal? = null,  // NEW

    // Final stage
    val rowTransactionDetails: RowTransactionDetails? = null  // NEW (complex type)
)

// New complex types
data class InvoicedObjectID(
    val identifier: String,
    val schemeIdentifier: String? = null
)

data class OriginalInvoiceReference(
    val originalInvoiceReferenceIdentifier: String,
    val originalInvoiceReferenceDate: LocalDate? = null
)

data class RowTransactionDetails(
    val rowTransactionTypeCode: String,
    val rowTransactionTypeText: String? = null,
    val rowTransactionIdentifier: String? = null,
    val rowTransactionDate: LocalDate? = null
)
```

### 2.7 EpiDetails (75% → 100%)
**File:** `FinvoiceModels.kt`

Add:
```kotlin
data class EpiDetails(
    // ... existing fields ...
    val epiBei: String? = null,  // NEW
    val epiBfiName: String? = null,  // NEW
    val epiEmail: String? = null,  // NEW
    val epiInstructionCode: String? = null,  // NEW
    val epiPaymentInstructionId: String? = null,  // NEW
    val epiTransactionTypeCode: String? = null,  // NEW
    val epiOrderInfo: String? = null,  // NEW
    val epiPaymentMeansText: String? = null  // NEW
)
```

### 2.8 SubInvoiceRow (60% → 100%)
**File:** `FinvoiceModels.kt`

Add 80+ missing Sub* variants - mirror InvoiceRow structure but with Sub* prefix.

### 2.9 AnyPartyDetails & ShipmentDetails (Missing fields)
**File:** `FinvoiceModels.kt`

Add:
```kotlin
data class AnyPartyDetails(
    // ... existing fields ...
    val anyPartyOrganisationTaxCode: String? = null,  // NEW (CRITICAL)
    val anyPartyOrganisationUnitNumber: String? = null,  // NEW
    val anyPartySiteCode: String? = null,  // NEW
    val anyPartyCountrySubdivision: String? = null,  // NEW
    val anyPartyPostOfficeBoxIdentifier: String? = null,  // NEW
    val anyPartyContactPersonName: String? = null,  // NEW
    val anyPartyContactPersonFunction: List<String>? = null,  // NEW
    val anyPartyContactPersonDepartment: List<String>? = null,  // NEW
    val anyPartyCommunicationDetails: AnyPartyCommunicationDetails? = null  // NEW
)

data class AnyPartyCommunicationDetails(
    val anyPartyPhoneNumberIdentifier: String? = null,
    val anyPartyFaxNumberIdentifier: String? = null,
    val anyPartyEmailaddressIdentifier: String? = null,
    val anyPartyWebaddressIdentifier: String? = null
)

// Add ShipmentPartyDetails (completely missing)
data class ShipmentPartyDetails(
    val shipmentOrganisationName: String,
    val shipmentOrganisationDepartment: List<String>? = null,
    val shipmentOrganisationTaxCode: String? = null,
    val shipmentSiteCode: String? = null,
    val shipmentCode: String? = null,
    val shipmentPostalAddressDetails: ShipmentPostalAddressDetails? = null
)

data class ShipmentPostalAddressDetails(
    val shipmentStreetName: List<String>? = null,
    val shipmentTownName: String? = null,
    val shipmentPostCodeIdentifier: String? = null,
    val shipmentCountryCode: String? = null,
    val shipmentCountryName: String? = null
)
```

## Phase 3: Update InvoiceRowXmlBuilder

### 3.1 Update Stage 1 (Article Identifiers)
**File:** `InvoiceRowXmlBuilder.kt`

Add:
```kotlin
fun addArticleIdentifiers(): QuantityStage {
    row.rowSubIdentifier?.let {
        addElement("RowSubIdentifier", it)
    }
    row.invoicedObjectID?.let {
        addInvoicedObjectID(it)
    }
    // ... existing code ...
    row.serialNumberIdentifier?.let {
        addElement("SerialNumberIdentifier", it)
    }
    row.rowDefinitionDetails?.forEach {
        addRowDefinitionDetails(it)
    }
    row.offeredQuantity?.forEach {
        addElement("OfferedQuantity", it.toPlainString())
    }
    return QuantityStage()
}
```

### 3.2 Update Stage 2 (Quantities)
Add all missing quantity fields with proper ordering.

### 3.3 Update Stage 4 (References)
Add all URL text fields and OriginalInvoiceReference.

### 3.4 Update Stage 6 (Accounting)
Add RowCalculatedQuantity.

### 3.5 Update Final Stage
Add RowTransactionDetails implementation.

## Phase 4: Update FinvoiceXmlGenerator

### 4.1 Update All Party Details Methods
Add tax code fields to:
- `addSellerPartyDetails()`
- `addBuyerPartyDetails()`
- `addDeliveryPartyDetails()`
- `addAnyPartyDetails()`

### 4.2 Update InvoiceDetails Methods
- Fix `addPartialPaymentDetails()` for arrays
- Add missing PaymentTermsDetails fields
- Add ReducedInvoiceVatIncludedAmount

### 4.3 Update EpiDetails Method
Add 8 missing EPI fields.

### 4.4 Update SubInvoiceRow Method
Add 80+ missing Sub* fields.

## Phase 5: Update FinvoiceXmlParser

Update parsing logic for all new fields in reverse (XML → Model).

## Phase 6: Update Tests & Validation

### 6.1 Update Sample Files
Modify tests to include new fields where appropriate.

### 6.2 Run Full Validation
```bash
./gradlew test
```

### 6.3 Verify XSD Validation
Validate all sample XMLs against Finvoice3.0.xsd.

## Phase 7: Update Documentation

### 7.1 Update XSD_COVERAGE_REPORT.md
Mark all fields as implemented (100%).

### 7.2 Update FINVOICE_BUILDER_PATTERN.md
Remove all "Note: ... not in model" comments.

### 7.3 Update IMPLEMENTATION_SUMMARY.md
Change coverage to 100%.

## Implementation Order (by priority)

1. ✅ **PartialPaymentDetails fix** (HIGH PRIORITY - Breaking change)
2. ✅ **Cardinality mismatches** (HIGH PRIORITY - Breaking change)
3. ✅ **Tax code fields** (HIGH PRIORITY - Common requirement)
4. ✅ **InvoiceRow missing fields** (MEDIUM - Largest impact on coverage)
5. ✅ **EpiDetails missing fields** (MEDIUM)
6. ✅ **Other party details** (MEDIUM)
7. ✅ **SubInvoiceRow completion** (LOW - Rarely used)
8. ✅ **URL reference fields** (LOW - Optional metadata)

## Breaking Changes Summary

⚠️ **Users will need to update their code for:**
1. `PartialPaymentDetails` - now uses arrays
2. `deliveredQuantity` - now is a list (or keep as single but add list support)
3. `articleGroupIdentifier` - now is a list
4. `sellerCode` - now is a list

## Estimated Timeline

- Phase 1: 2-3 hours (critical fixes)
- Phase 2: 6-8 hours (model updates)
- Phase 3: 2-3 hours (builder updates)
- Phase 4: 3-4 hours (generator updates)
- Phase 5: 2-3 hours (parser updates)
- Phase 6: 1-2 hours (testing)
- Phase 7: 1 hour (documentation)

**Total: 17-24 hours**

## Success Criteria

- ✅ All XSD elements present in data model
- ✅ All elements handled in generator
- ✅ All elements handled in parser
- ✅ Builder updated with all fields
- ✅ All tests pass
- ✅ All sample XMLs validate against XSD
- ✅ Coverage reports show 100%
- ✅ Documentation updated
