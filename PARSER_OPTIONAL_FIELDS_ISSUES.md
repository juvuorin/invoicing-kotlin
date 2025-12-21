# Finvoice Parser: Optional Fields Analysis

This document tracks fields that are incorrectly marked as required in the parser when the XSD schema specifies them as optional (minOccurs="0").

## Status

### Fixed Issues

#### InvoiceRow Fields (FIXED)
All InvoiceRow fields have been corrected to be optional, matching the XSD specification where ALL 82 fields in InvoiceRowGroup have `minOccurs="0"`.

**Fixed fields:**
- `articleName` - Changed from required to optional
- `unitPriceAmount` - Changed from required to optional
- `rowVatRatePercent` - Changed from required to optional
- `rowVatAmount` - Changed from required to optional
- `rowVatExcludedAmount` - Changed from required to optional
- `rowAmount` - Changed from required to optional

**Files modified:**
- [FinvoiceModels.kt](src/main/kotlin/com/invoicing/finvoice/FinvoiceModels.kt) - Data model updated
- [FinvoiceXmlParser.kt](src/main/kotlin/com/invoicing/finvoice/FinvoiceXmlParser.kt) - Parser updated to use `getOptional*()` methods
- [InvoiceRowXmlBuilder.kt](src/main/kotlin/com/invoicing/finvoice/InvoiceRowXmlBuilder.kt) - Builder updated to handle optional fields
- [FinvoiceParserTool.kt](src/main/kotlin/com/invoicing/finvoice/FinvoiceParserTool.kt) - Display updated to handle optional fields

**Validation:**
- Successfully parses `C:\Users\juuso\Downloads\finvoice_30_example.xml` (real Finvoice 3.0 file)
- All existing tests pass

### Remaining Issues

#### VatSpecificationDetails Fields (NEEDS FIX)
**Location:** FinvoiceXmlParser.kt lines 454-456

The following fields are marked as required but should be optional per XSD (lines 1163-1166):

```kotlin
// Current (INCORRECT):
vatBaseAmount = getRequiredAmount(it, "VatBaseAmount"),
vatRatePercent = getRequiredBigDecimal(it, "VatRatePercent"),
vatRateAmount = getRequiredAmount(it, "VatRateAmount"),

// Should be (CORRECT):
vatBaseAmount = getOptionalAmount(it, "VatBaseAmount"),
vatRatePercent = getOptionalBigDecimal(it, "VatRatePercent"),
vatRateAmount = getOptionalAmount(it, "VatRateAmount"),
```

**XSD Reference (Finvoice3.0.xsd lines 1162-1167):**
```xml
<xs:complexType name="VatSpecificationDetailsType">
  <xs:sequence>
    <xs:element name="VatBaseAmount" type="amount" minOccurs="0"/>
    <xs:element name="VatRatePercent" type="percentage" minOccurs="0"/>
    <xs:element name="VatCode" type="untdid5305" minOccurs="0"/>
    <xs:element name="VatRateAmount" type="amount" minOccurs="0"/>
  </xs:sequence>
</xs:complexType>
```

**Impact:** This may prevent parsing of valid Finvoice files that don't include these VAT specification details.

**Required changes:**
1. Update `VatSpecificationDetails` data class in [FinvoiceModels.kt](src/main/kotlin/com/invoicing/finvoice/FinvoiceModels.kt) to make these fields optional
2. Update parser in [FinvoiceXmlParser.kt](src/main/kotlin/com/invoicing/finvoice/FinvoiceXmlParser.kt) to use `getOptional*()` methods
3. Update any builders or generators that write these fields

#### EPI Fields (NEEDS REVIEW)
**Location:** FinvoiceXmlParser.kt lines 592, 600, 606, 618-619

The following EPI fields are marked as required but may be optional per XSD:

**Optional per XSD:**
- `EpiBfiIdentifier` (line 600) - XSD line 345: `minOccurs="0"`
- `EpiNameAddressDetails` (line 606) - XSD line 351: `minOccurs="0"`
- `EpiRemittanceInfoIdentifier` (line 618) - XSD line 361: `minOccurs="0"`

**Required per XSD (CORRECT):**
- `EpiReference` (line 592) - XSD line 331: no minOccurs attribute (default=1)
- `EpiInstructedAmount` (line 619) - XSD line 362: no minOccurs attribute (default=1)

**Required changes:**
1. Change `EpiBfiIdentifier` from `getRequiredText()` to `getOptionalText()`
2. Change `EpiNameAddressDetails` from `getRequiredText()` to `getOptionalText()`
3. Change `EpiRemittanceInfoIdentifier` from `getRequiredText()` to `getOptionalText()`

### Correctly Required Fields

The following fields are correctly marked as required in the parser:

#### MessageTransmissionDetails
- `FromIdentifier` - XSD: required (no minOccurs)
- `FromIntermediator` - XSD: required (no minOccurs)
- `ToIdentifier` - XSD: required (no minOccurs)
- `ToIntermediator` - XSD: required (no minOccurs)
- `MessageIdentifier` - XSD: required (no minOccurs)
- `MessageTimeStamp` - XSD: required (no minOccurs)

#### InvoiceDetails
- `InvoiceTypeCode` - XSD line 406: required (no minOccurs)
- `InvoiceTypeText` - XSD line 408: required (no minOccurs)
- `OriginCode` - XSD line 410: required (no minOccurs)
- `InvoiceNumber` - XSD line 413: required (no minOccurs)
- `InvoiceDate` - XSD line 414: required (no minOccurs)
- `InvoiceTotalVatIncludedAmount` - XSD line 466: required (no minOccurs)

#### Party Identifiers
- `SellerPartyIdentifier` - XSD: required
- `BuyerPartyIdentifier` - XSD: required
- Various other party identifiers

## Recommendations

1. **Immediate:** Fix VatSpecificationDetails fields (high priority - affects VAT handling)
2. **Soon:** Fix EPI optional fields (medium priority - affects payment details)
3. **Future:** Conduct comprehensive XSD audit to ensure all fields match specification

## Testing

To verify fixes, use the parser tool with real Finvoice 3.0 files:

```bash
parse-invoice.bat <path-to-xml-file>
```

Or via Gradle:

```bash
gradlew.bat parseFinvoice --args="<path-to-xml-file>"
```

Test with files that:
- Omit optional VAT specification details
- Omit optional EPI fields
- Include minimal required fields only

## Related Files

- [Finvoice3.0.xsd](Finvoice3.0.xsd) - Official XSD schema
- [FinvoiceModels.kt](src/main/kotlin/com/invoicing/finvoice/FinvoiceModels.kt) - Data models
- [FinvoiceXmlParser.kt](src/main/kotlin/com/invoicing/finvoice/FinvoiceXmlParser.kt) - XML parser
- [InvoiceRowXmlBuilder.kt](src/main/kotlin/com/invoicing/finvoice/InvoiceRowXmlBuilder.kt) - XML builder
- [FinvoiceParserTool.kt](src/main/kotlin/com/invoicing/finvoice/FinvoiceParserTool.kt) - CLI parser tool
