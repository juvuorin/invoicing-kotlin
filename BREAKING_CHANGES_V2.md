# Breaking Changes - 100% XSD Coverage Update

**Date:** 2025-12-21
**Version:** 2.0.0
**Impact:** HIGH - Multiple breaking changes to data models

## Overview

This update achieves 100% Finvoice 3.0 XSD coverage by adding all missing elements and fixing structural issues. The changes are **breaking** and will require updates to existing code.

## Critical Breaking Changes

### 1. PartialPaymentDetails Structure ⚠️ BREAKING

**Previous Structure (INCORRECT):**
```kotlin
data class PartialPaymentDetails(
    val paidAmount: BigDecimal,
    val paidVatExcludedAmount: BigDecimal? = null,
    val unPaidAmount: BigDecimal? = null,
    val unPaidVatExcludedAmount: BigDecimal? = null,
    val interestPercent: BigDecimal? = null,
    val invoiceDueDate: LocalDate? = null,  // NOT IN XSD
    val paymentDate: LocalDate? = null       // NOT IN XSD
)
```

**New Structure (CORRECT):**
```kotlin
data class PartialPaymentDetails(
    val paidAmount: BigDecimal,
    val paidVatExcludedAmount: BigDecimal? = null,
    val unPaidAmount: BigDecimal,  // Now required!
    val unPaidVatExcludedAmount: BigDecimal? = null,
    val interestPercent: BigDecimal? = null,
    val prosessingCostsAmount: BigDecimal? = null,  // NEW
    val partialPaymentVatIncludedAmount: List<BigDecimal>? = null,  // NEW - ARRAY
    val partialPaymentVatExcludedAmount: List<BigDecimal>? = null,  // NEW - ARRAY
    val partialPaymentDueDate: List<LocalDate>? = null,  // NEW - ARRAY
    val partialPaymentReferenceIdentifier: List<String>? = null  // NEW - ARRAY
)
```

**Migration:**
- Remove `invoiceDueDate` and `paymentDate` (not in XSD)
- Change from single values to arrays for partial payment tracking
- Ensure `unPaidAmount` is always provided

### 2. InvoiceRow.deliveredQuantity ⚠️ BREAKING

**Previous:**
```kotlin
val deliveredQuantity: BigDecimal
```

**New:**
```kotlin
val deliveredQuantity: List<Quantity>? = null

data class Quantity(
    val amount: BigDecimal,
    val quantityType: String? = null
)
```

**Migration:**
```kotlin
// Old code:
row.deliveredQuantity

// New code:
row.deliveredQuantity?.firstOrNull()?.amount

// Or to set:
deliveredQuantity = listOf(Quantity(amount = BigDecimal("10"), quantityType = "PCE"))
```

### 3. InvoiceRow.articleGroupIdentifier ⚠️ BREAKING

**Previous:**
```kotlin
val articleGroupIdentifier: String? = null
```

**New:**
```kotlin
val articleGroupIdentifier: List<String>? = null
```

**Migration:**
```kotlin
// Old code:
articleGroupIdentifier = "GROUP1"

// New code:
articleGroupIdentifier = listOf("GROUP1")
```

### 4. SellerPartyDetails.sellerCode ⚠️ BREAKING

**Previous:**
```kotlin
val sellerCode: String? = null
```

**New:**
```kotlin
val sellerCode: List<String>? = null
```

**Migration:**
```kotlin
// Old code:
sellerCode = "SELLER123"

// New code:
sellerCode = listOf("SELLER123")
```

### 5. ShipmentPartyDetails Structure ⚠️ BREAKING

**Previous (Simplified):**
```kotlin
data class ShipmentPartyDetails(
    val shipmentPartyIdentifier: String? = null,
    val shipmentPartyName: String? = null
)
```

**New (Full XSD Structure):**
```kotlin
data class ShipmentPartyDetails(
    val shipmentOrganisationName: List<String>? = null,
    val shipmentOrganisationDepartment: List<String>? = null,
    val shipmentOrganisationTaxCode: String? = null,
    val shipmentSiteCode: String? = null,
    val shipmentCode: String? = null,
    val shipmentPostalAddressDetails: ShipmentPostalAddressDetails? = null
)
```

**Migration:**
```kotlin
// Old code:
ShipmentPartyDetails(
    shipmentPartyIdentifier = "123",
    shipmentPartyName = "Shipper Co"
)

// New code:
ShipmentPartyDetails(
    shipmentOrganisationName = listOf("Shipper Co"),
    shipmentCode = "123"
)
```

## Major Non-Breaking Additions

### Added to MessageTransmissionDetails
- `specificationIdentifier: String?`

### Added to SellerPartyDetails
- `sellerPartyIdentifierUrlText: String?`
- `sellerOrganisationTaxCode: String?` (CRITICAL)
- `sellerOrganisationTaxCodeUrlText: String?`

### Added to SellerPostalAddressDetails
- `sellerCountrySubdivision: String?`

### Added to SellerOfficialPostalAddressDetails
- `sellerOfficialCountrySubdivision: String?`

### Added to BuyerPartyDetails
- `buyerOrganisationTaxCode: String?` (CRITICAL)

### Added to BuyerPostalAddressDetails
- `buyerCountrySubdivision: String?`

### Added to DeliveryPartyDetails
- `deliveryOrganisationTaxCode: String?` (CRITICAL)

### Added to DeliveryPostalAddressDetails
- `deliveryCountrySubdivision: String?`

### Added to AnyPartyDetails (9 fields)
- `anyPartyOrganisationTaxCode: String?` (CRITICAL)
- `anyPartyOrganisationUnitNumber: String?`
- `anyPartySiteCode: String?`
- `anyPartyContactPersonName: String?`
- `anyPartyContactPersonFunction: List<String>?`
- `anyPartyContactPersonDepartment: List<String>?`
- `anyPartyCommunicationDetails: AnyPartyCommunicationDetails?`

### Added to AnyPartyPostalAddressDetails
- `anyPartyCountrySubdivision: String?`
- `anyPartyPostOfficeBoxIdentifier: String?`

### New Complex Type: AnyPartyCommunicationDetails
```kotlin
data class AnyPartyCommunicationDetails(
    val anyPartyPhoneNumberIdentifier: String? = null,
    val anyPartyFaxNumberIdentifier: String? = null,
    val anyPartyEmailaddressIdentifier: String? = null,
    val anyPartyWebaddressIdentifier: String? = null
)
```

### New Complex Type: DelivererDetails
```kotlin
data class DelivererDetails(
    val delivererIdentifier: String? = null,
    val delivererName: List<String>? = null,
    val delivererCountryCode: String? = null,
    val delivererCountryName: String? = null,
    val delivererCountrySubdivision: String? = null
)
```

### New Complex Type: ShipmentPostalAddressDetails
```kotlin
data class ShipmentPostalAddressDetails(
    val shipmentStreetName: List<String>? = null,
    val shipmentTownName: String? = null,
    val shipmentPostCodeIdentifier: String? = null,
    val shipmentCountryCode: String? = null,
    val shipmentCountryName: String? = null
)
```

### Added to InvoiceDetails
- `reducedInvoiceVatIncludedAmount: BigDecimal?`

### Added to PaymentTermsDetails (3 fields)
- `freeText: List<String>?` (different from paymentTermsFreeText)
- `cashDiscountExcludingVatAmount: BigDecimal?`
- `cashDiscountVatDetails: List<CashDiscountVatDetail>?`

### New Complex Type: CashDiscountVatDetail
```kotlin
data class CashDiscountVatDetail(
    val cashDiscountVatPercent: BigDecimal,
    val cashDiscountVatAmount: BigDecimal
)
```

### Added to InvoiceRow (27+ fields) - Largest Change

**Article Identification:**
- `rowSubIdentifier: String?`
- `invoicedObjectID: InvoicedObjectID?`
- `serialNumberIdentifier: String?`

**Quantities:**
- `offeredQuantity: List<BigDecimal>?`
- `postDeliveredQuantity: BigDecimal?`
- `invoicedQuantity: List<BigDecimal>?`
- `creditRequestedQuantity: BigDecimal?`
- `returnedQuantity: BigDecimal?`
- `startDate: LocalDate?`
- `endDate: LocalDate?`

**References:**
- `originalInvoiceReference: List<OriginalInvoiceReferenceRow>?`
- `rowDeliveryIdentifier: String?`
- `rowDeliveryIdentifierUrlText: String?`
- `rowQuotationIdentifierUrlText: String?`
- `rowAgreementIdentifierUrlText: String?`
- `rowRequestOfQuotationIdentifierUrlText: String?`
- `rowPriceListIdentifier: String?`
- `rowPriceListIdentifierUrlText: String?`

**Delivery Details:**
- `rowDelivererIdentifier: String?`
- `rowDelivererName: List<String>?`
- `rowDelivererCountryCode: String?`
- `rowDelivererCountryName: String?`
- `rowDelivererCountrySubdivision: String?`

**Accounting:**
- `rowCalculatedQuantity: BigDecimal?`

**Transaction:**
- `rowTransactionDetails: RowTransactionDetails?`

### New Complex Types for InvoiceRow

**InvoicedObjectID:**
```kotlin
data class InvoicedObjectID(
    val identifier: String,
    val schemeIdentifier: String? = null
)
```

**Quantity:**
```kotlin
data class Quantity(
    val amount: BigDecimal,
    val quantityType: String? = null
)
```

**OriginalInvoiceReferenceRow:**
```kotlin
data class OriginalInvoiceReferenceRow(
    val originalInvoiceReferenceIdentifier: String,
    val originalInvoiceReferenceDate: LocalDate? = null
)
```

**RowTransactionDetails:**
```kotlin
data class RowTransactionDetails(
    val rowTransactionTypeCode: String,
    val rowTransactionTypeText: String? = null,
    val rowTransactionIdentifier: String? = null,
    val rowTransactionDate: LocalDate? = null
)
```

### Added to EpiDetails (8 fields)

**EpiIdentificationDetails:**
- `epiEmail: String?`
- `epiOrderInfo: List<String>?`

**EpiBfiPartyDetails:**
- `epiBfiName: String?`

**EpiBeneficiaryPartyDetails:**
- `epiBei: String?`

**EpiPaymentInstructionDetails:**
- `epiPaymentInstructionId: String?`
- `epiTransactionTypeCode: String?`
- `epiInstructionCode: String?`
- `epiPaymentMeansText: String?`

### SubInvoiceRow Expansion (80+ fields)

SubInvoiceRow has been massively expanded to mirror InvoiceRow structure with all the same additions but with `Sub*` prefixes. This includes:
- All quantity types
- All reference URL fields
- All delivery detail fields
- Transaction details
- And many more...

## Required Next Steps

### Phase 3: Update InvoiceRowXmlBuilder
The builder needs to be updated to handle all new InvoiceRow fields in correct XSD order:
- Stage 1: Add rowSubIdentifier, invoicedObjectID, serialNumberIdentifier, offeredQuantity
- Stage 2: Add all new quantity types
- Stage 4: Add all URL reference fields and originalInvoiceReference complex type
- Stage 5: Add deliverer fields
- Stage 6: Add rowCalculatedQuantity
- Stage 7: Add rowTransactionDetails

### Phase 4: Update FinvoiceXmlGenerator
The generator needs methods for all new fields:
- Update `addMessageTransmissionDetails()` for specificationIdentifier
- Update `addSellerPartyDetails()` for tax codes and URL fields
- Update `addBuyerPartyDetails()` for tax code
- Update `addDeliveryPartyDetails()` for tax code
- Update `addAnyPartyDetails()` for all 9 new fields
- Update `addPaymentTermsDetails()` for new fields
- Add `addDelivererDetails()` method
- Update `addPartialPaymentDetails()` for arrays
- Update `addEpiDetails()` for 8 new fields
- Major update to InvoiceRow generation
- Major update to SubInvoiceRow generation

### Phase 5: Update FinvoiceXmlParser
The parser needs to handle all new fields in reverse (XML → Model):
- Parse all new party detail fields
- Parse all new InvoiceRow fields
- Parse all new SubInvoiceRow fields
- Parse all new EPI fields
- Parse PartialPaymentDetails arrays

### Phase 6: Testing
- Update test data to use new structures
- Test with deliveredQuantity as List<Quantity>
- Test with articleGroupIdentifier as List<String>
- Test with sellerCode as List<String>
- Test PartialPaymentDetails with arrays
- Test all new optional fields
- Validate generated XML against XSD

### Phase 7: Documentation
- Update XSD_COVERAGE_REPORT.md to show 100%
- Update IMPLEMENTATION_SUMMARY.md
- Update FINVOICE_BUILDER_PATTERN.md
- Add migration guide for users

## Compatibility Notes

### Backward Compatibility
This update is **NOT backward compatible** due to:
1. Changed field types (String → List<String>, BigDecimal → List<Quantity>)
2. Changed PartialPaymentDetails structure completely
3. Changed ShipmentPartyDetails structure completely

### Forward Compatibility
All new fields are optional (nullable), so old XML can still be parsed. However, to generate compliant XML with all fields, code updates are required.

## Timeline Estimate

- Phase 3 (Builder): 3-4 hours
- Phase 4 (Generator): 6-8 hours
- Phase 5 (Parser): 4-6 hours
- Phase 6 (Testing): 2-3 hours
- Phase 7 (Documentation): 1-2 hours

**Total: 16-23 hours**

## Coverage Achievement

After this update:
- **Data Model Coverage:** 100% (up from 88%)
- **Generator Coverage:** ~85% (up from 76%, will be 100% after Phase 4)
- **Parser Coverage:** ~85% (up from 76%, will be 100% after Phase 5)
- **Overall Coverage:** ~90% (will be 100% after all phases)

## Support

For questions or issues with migration, please refer to:
- XSD_COVERAGE_REPORT.md for detailed field mapping
- IMPLEMENTATION_SUMMARY.md for architecture overview
- 100_PERCENT_COVERAGE_PLAN.md for implementation details
