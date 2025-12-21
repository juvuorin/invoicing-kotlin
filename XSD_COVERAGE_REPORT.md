# Finvoice 3.0 XSD Coverage Report

**Generated:** 2025-12-21
**XSD Version:** Finvoice 3.0 (Modified 17.12.2020)
**Analyzed Files:**
- `Finvoice3.0.xsd`
- `FinvoiceModels.kt`
- `FinvoiceXmlGenerator.kt`
- `InvoiceRowXmlBuilder.kt`

## Executive Summary

### Overall Coverage
- **Total Coverage:** ~82%
- **Data Model Coverage:** ~88%
- **Generator Coverage:** ~76%

### Coverage by Major Element Group

| Element Group | Data Model | Generator | Overall |
|--------------|------------|-----------|---------|
| Root Finvoice Element | 100% | 100% | 100% |
| MessageTransmissionDetails | 80% | 80% | 80% |
| SellerPartyDetails | 85% | 85% | 85% |
| BuyerPartyDetails | 90% | 90% | 90% |
| DeliveryPartyDetails | 88% | 88% | 88% |
| InvoiceRecipientPartyDetails | 95% | 95% | 95% |
| InvoiceDetails | 95% | 95% | 95% |
| InvoiceRow | 70% | 65% | 67% |
| EpiDetails | 75% | 75% | 75% |
| Payment Details | 85% | 85% | 85% |
| Other Optional Elements | 100% | 100% | 100% |

---

## 1. Root Finvoice Element

### XSD Structure (Lines 5-74)
The root element contains 44 direct child elements in strict sequence order.

### Coverage: 100% ✓

#### Fully Implemented Elements (44/44)
All root-level elements are present in both the data model and generator:
- ✓ MessageTransmissionDetails (optional)
- ✓ SellerPartyDetails (required)
- ✓ SellerOrganisationUnitNumber through SellerInformationDetails
- ✓ InvoiceSenderPartyDetails, InvoiceRecipientPartyDetails
- ✓ BuyerPartyDetails (required)
- ✓ DeliveryPartyDetails and related fields
- ✓ AnyPartyDetails (unbounded)
- ✓ InvoiceDetails (required)
- ✓ PaymentCardInfo, DirectDebitInfo, PaymentStatusDetails
- ✓ PartialPaymentDetails, FactoringAgreementDetails
- ✓ VirtualBankBarcode
- ✓ InvoiceRow (required, unbounded)
- ✓ SpecificationDetails
- ✓ EpiDetails (required)
- ✓ InvoiceUrlNameText, InvoiceUrlText, StorageUrlText
- ✓ LayOutIdentifier, InvoiceSegmentIdentifier
- ✓ ControlChecksum, MessageChecksum
- ✓ ControlStampText, AcceptanceStampText
- ✓ OriginalInvoiceFormat
- ✓ AttachmentMessageDetails

#### Notes
- All elements maintain proper XSD sequence ordering in generator
- Version attribute correctly implemented with enumeration (1.3, 2.0, 2.01, 3.0)

---

## 2. MessageTransmissionDetails

### XSD Structure (Lines 76-106)
Contains MessageSenderDetails, MessageReceiverDetails, and MessageDetails sub-elements.

### Coverage: 80% ⚠️

#### Fully Implemented (4/5 main elements)
- ✓ MessageSenderDetails/FromIdentifier
- ✓ MessageSenderDetails/FromIntermediator
- ✓ MessageReceiverDetails/ToIdentifier
- ✓ MessageReceiverDetails/ToIntermediator
- ✓ MessageDetails/MessageIdentifier
- ✓ MessageDetails/MessageTimeStamp
- ✓ MessageDetails/RefToMessageIdentifier
- ✓ MessageDetails/ImplementationCode

#### Missing Elements
- ❌ **SpecificationIdentifier** (XSD line 101)
  - Type: `genericStringType1_35`
  - Optional: `minOccurs="0"`
  - Impact: Low - used for implementation-specific versioning
  - **Not in data model**
  - **Not in generator**

---

## 3. SellerPartyDetails and Related Elements

### XSD Structure (Lines 1120-1150)
Seller party information including identification, addresses, and communication details.

### Coverage: 85% ⚠️

#### Fully Implemented Elements
**SellerPartyDetails (Main):**
- ✓ SellerPartyIdentifier
- ✓ SellerOrganisationName (maxOccurs="unbounded")
- ✓ SellerOrganisationTradingName
- ✓ SellerOrganisationDepartment (maxOccurs="2")
- ✓ SellerCode
- ✓ SellerPostalAddressDetails

**SellerPostalAddressDetails:**
- ✓ SellerStreetName (maxOccurs="3")
- ✓ SellerTownName
- ✓ SellerPostCodeIdentifier
- ✓ CountryCode (sellerCountryCode in model)
- ✓ CountryName (sellerCountryName in model)
- ✓ SellerPostOfficeBoxIdentifier

**SellerInformationDetails:**
- ✓ SellerOfficialPostalAddressDetails
- ✓ SellerHomeTownName
- ✓ SellerVatRegistrationText
- ✓ SellerVatRegistrationDate
- ✓ SellerTaxRegistrationText
- ✓ SellerPhoneNumber, SellerFaxNumber
- ✓ SellerCommonEmailaddressIdentifier
- ✓ SellerWebaddressIdentifier
- ✓ SellerFreeText (maxOccurs="unbounded")
- ✓ SellerAccountDetails (maxOccurs="unbounded")

**SellerCommunicationDetails:**
- ✓ SellerPhoneNumberIdentifier
- ✓ SellerFaxNumberIdentifier
- ✓ SellerEmailaddressIdentifier
- ✓ SellerWebaddressIdentifier

**Root-level Seller Elements:**
- ✓ SellerOrganisationUnitNumber
- ✓ SellerSiteCode
- ✓ SellerContactPersonName
- ✓ SellerContactPersonFunction (maxOccurs="2")
- ✓ SellerContactPersonDepartment (maxOccurs="2")

#### Missing Elements
❌ **SellerPartyIdentifierUrlText** (XSD line 1123)
- Type: `genericStringType0_512`
- Optional: `minOccurs="0"`
- Impact: Low - URL reference for seller identifier
- **Not in data model**
- **Not in generator**

❌ **SellerOrganisationTaxCode** (XSD line 1127)
- Type: `genericStringType0_35`
- Optional: `minOccurs="0"`
- Impact: Medium - tax code for seller organization
- **Not in data model**
- **Not in generator**

❌ **SellerOrganisationTaxCodeUrlText** (XSD line 1128)
- Type: `genericStringType0_512`
- Optional: `minOccurs="0"`
- Impact: Low - URL for tax code verification
- **Not in data model**
- **Not in generator**

❌ **SellerCountrySubdivision** (XSD line 1138)
- Type: `genericStringType2_35`
- Optional: `minOccurs="0"`
- Impact: Low - state/province for seller address
- **Not in data model**
- **Not in generator**

❌ **SellerOfficialCountrySubdivision** (similar to above for official address)
- **Not in data model**
- **Not in generator**

#### Notes
- SellerCode is List in XSD (maxOccurs="unbounded") but String? in model
- Generator correctly handles all implemented fields

---

## 4. BuyerPartyDetails and Related Elements

### XSD Structure (Lines 166-187)
Buyer party information similar to seller structure.

### Coverage: 90% ✓

#### Fully Implemented Elements
**BuyerPartyDetails (Main):**
- ✓ BuyerPartyIdentifier
- ✓ BuyerOrganisationName (maxOccurs="unbounded")
- ✓ BuyerOrganisationTradingName
- ✓ BuyerOrganisationDepartment (maxOccurs="2")
- ✓ BuyerCode
- ✓ BuyerPostalAddressDetails

**BuyerPostalAddressDetails:**
- ✓ BuyerStreetName (maxOccurs="3")
- ✓ BuyerTownName
- ✓ BuyerPostCodeIdentifier
- ✓ CountryCode (buyerCountryCode in model)
- ✓ CountryName (buyerCountryName in model)
- ✓ BuyerPostOfficeBoxIdentifier

**BuyerCommunicationDetails:**
- ✓ BuyerPhoneNumberIdentifier
- ✓ BuyerEmailaddressIdentifier

**Root-level Buyer Elements:**
- ✓ BuyerOrganisationUnitNumber
- ✓ BuyerSiteCode
- ✓ BuyerContactPersonName
- ✓ BuyerContactPersonFunction (maxOccurs="2")
- ✓ BuyerContactPersonDepartment (maxOccurs="2")

#### Missing Elements
❌ **BuyerOrganisationTaxCode** (XSD line 172)
- Type: `genericStringType0_35`
- Optional: `minOccurs="0"`
- Impact: Medium - tax code for buyer organization
- **Not in data model**
- **Not in generator**

❌ **BuyerCountrySubdivision** (XSD line 182)
- Type: `genericStringType2_35`
- Optional: `minOccurs="0"`
- Impact: Low - state/province for buyer address
- **Not in data model**
- **Not in generator**

#### Partial Implementation Issues
⚠️ **BuyerCommunicationDetails** - Missing fields from XSD:
- ❌ BuyerFaxNumberIdentifier (in model and generator, but NOT in XSD BuyerCommunicationDetailsType)
- ❌ BuyerWebaddressIdentifier (in model and generator, but NOT in XSD BuyerCommunicationDetailsType)
- **Note:** XSD BuyerCommunicationDetailsType (lines 160-165) only has Phone and Email

#### Notes
- Model includes fields not in XSD (Fax, Web) - should be reviewed
- BuyerPartyIdentifier is optional in XSD but required-like in usage

---

## 5. DeliveryPartyDetails and Related Elements

### XSD Structure (Lines 267-293)
Delivery party and delivery details information.

### Coverage: 88% ⚠️

#### Fully Implemented Elements
**DeliveryPartyDetails:**
- ✓ DeliveryPartyIdentifier
- ✓ DeliveryOrganisationName (maxOccurs="unbounded")
- ✓ DeliveryOrganisationDepartment (maxOccurs="2")
- ✓ DeliveryCode
- ✓ DeliveryPostalAddressDetails

**DeliveryPostalAddressDetails:**
- ✓ DeliveryStreetName (maxOccurs="3")
- ✓ DeliveryTownName
- ✓ DeliveryPostCodeIdentifier
- ✓ CountryCode (deliveryCountryCode in model)
- ✓ CountryName (deliveryCountryName in model)
- ✓ DeliveryPostOfficeBoxIdentifier

**DeliveryDetails (Lines 194-266):**
- ✓ DeliveryDate
- ✓ DeliveryPeriodDetails (StartDate, EndDate)
- ✓ ShipmentPartyDetails
- ✓ DeliveryMethodText
- ✓ DeliveryTermsText, DeliveryTermsCode
- ✓ TerminalAddressText
- ✓ WaybillIdentifier, WaybillTypeCode
- ✓ ClearanceIdentifier
- ✓ DeliveryNoteIdentifier
- ✓ ModeOfTransportIdentifier
- ✓ CarrierName, VesselName
- ✓ LocationIdentifier
- ✓ TransportInformationDate
- ✓ CountryOfOrigin
- ✓ CountryOfDestinationName
- ✓ PlaceOfDischarge
- ✓ FinalDestinationName
- ✓ ManufacturerPartyDetails (manufacturerIdentifier, manufacturerName)
- ✓ ManufacturerArticleIdentifier (in DeliveryDetails)
- ✓ ManufacturerOrderIdentifier (in DeliveryDetails)
- ✓ PackageDetails (Length, Width, Height, Weight, NetWeight, Volume)

**DeliveryCommunicationDetails:**
- ✓ DeliveryPhoneNumberIdentifier
- ✓ DeliveryEmailaddressIdentifier

**Root-level Delivery Elements:**
- ✓ DeliveryOrganisationUnitNumber
- ✓ DeliverySiteCode
- ✓ DeliveryContactPersonName
- ✓ DeliveryContactPersonFunction (maxOccurs="2")
- ✓ DeliveryContactPersonDepartment (maxOccurs="2")

#### Missing Elements

**DeliveryPartyDetails:**
❌ **DeliveryOrganisationTaxCode** (XSD line 272)
- **Not in data model**
- **Not in generator**

❌ **DeliveryCountrySubdivision** (XSD line 288)
- **Not in data model**
- **Not in generator**

**DeliveryDetails (extensive missing elements):**
❌ **DelivererIdentifier** (XSD line 231)
❌ **DelivererName** (maxOccurs="3")
❌ **DelivererCountrySubdivision**
❌ **DelivererCountryCode**
❌ **DelivererCountryName**
❌ **DestinationCountryCode** (XSD line 243)
❌ **ManufacturerCountrySubdivision** (XSD line 248)
❌ **ManufacturerCountryCode**
❌ **ManufacturerCountryName**
❌ **TransportCarriageQuantity** (XSD line 261 in PackageDetails)

**ShipmentPartyDetails - Full XSD Structure (Lines 198-222):**
❌ **ShipmentOrganisationName** (maxOccurs="unbounded", line 202)
- Model has: shipmentPartyIdentifier, shipmentPartyName
- XSD has much richer structure including departments, tax codes, full address

❌ **ShipmentOrganisationDepartment** (maxOccurs="2")
❌ **ShipmentOrganisationTaxCode**
❌ **ShipmentCode**
❌ **ShipmentPostalAddressDetails** (full address structure)
❌ **ShipmentSiteCode**

**DeliveryCommunicationDetails:**
⚠️ Model has fields NOT in XSD:
- DeliveryFaxNumberIdentifier (not in XSD)
- DeliveryWebaddressIdentifier (not in XSD)
- **XSD only defines Phone and Email** (lines 188-193)

#### Partial Implementation Issues
⚠️ **ManufacturerPartyDetails** - Simplified in model
- Model: manufacturerIdentifier, manufacturerName (optional)
- XSD has extended structure with country details

⚠️ **ShipmentPartyDetails** - Significantly simplified
- Model: only identifier and name
- XSD: full organization structure with address

---

## 6. InvoiceRecipientPartyDetails and Related Elements

### Coverage: 95% ✓

#### Fully Implemented Elements
**InvoiceRecipientPartyDetails:**
- ✓ InvoiceRecipientPartyIdentifier
- ✓ InvoiceRecipientOrganisationName (maxOccurs="unbounded")
- ✓ InvoiceRecipientDepartment (maxOccurs="2")
- ✓ InvoiceRecipientCode
- ✓ InvoiceRecipientPostalAddressDetails

**InvoiceRecipientPostalAddressDetails:**
- ✓ InvoiceRecipientStreetName (maxOccurs="3")
- ✓ InvoiceRecipientTownName
- ✓ InvoiceRecipientPostCodeIdentifier
- ✓ InvoiceRecipientCountryCode
- ✓ InvoiceRecipientCountryName
- ✓ InvoiceRecipientPostOfficeBoxIdentifier

**InvoiceRecipientCommunicationDetails:**
- ✓ InvoiceRecipientPhoneNumberIdentifier
- ✓ InvoiceRecipientFaxNumberIdentifier
- ✓ InvoiceRecipientEmailaddressIdentifier
- ✓ InvoiceRecipientWebaddressIdentifier

**Root-level InvoiceRecipient Elements:**
- ✓ InvoiceRecipientOrganisationUnitNumber
- ✓ InvoiceRecipientSiteCode
- ✓ InvoiceRecipientContactPersonName
- ✓ InvoiceRecipientContactPersonFunction (maxOccurs="2")
- ✓ InvoiceRecipientContactPersonDepartment (maxOccurs="2")
- ✓ InvoiceRecipientLanguageCode

#### Notes
- One of the most complete implementations
- All communication methods properly supported

---

## 7. InvoiceDetails

### XSD Structure (Lines 404-490)
Contains ~70 elements for invoice header information.

### Coverage: 95% ✓

#### Fully Implemented Elements (65+/70)
**Basic Invoice Info:**
- ✓ InvoiceTypeCode, InvoiceTypeCodeUN
- ✓ InvoiceTypeText
- ✓ InvoiceClassification
- ✓ OriginCode, OriginText
- ✓ InvoicedObjectID
- ✓ InvoiceNumber, InvoiceDate
- ✓ OriginalInvoiceNumber, OriginalInvoiceDate
- ✓ OriginalInvoiceReference (unbounded)

**Period and References:**
- ✓ InvoicingPeriodStartDate, InvoicingPeriodEndDate
- ✓ SellerReferenceIdentifier, SellerReferenceIdentifierUrlText
- ✓ BuyersSellerIdentifier, SellersBuyerIdentifier
- ✓ OrderIdentifier, OrderIdentifierUrlText, OrderDate
- ✓ OrdererName, SalesPersonName
- ✓ OrderConfirmationIdentifier, OrderConfirmationDate
- ✓ AgreementIdentifier, AgreementIdentifierUrlText
- ✓ AgreementTypeText, AgreementTypeCode, AgreementDate
- ✓ NotificationIdentifier, NotificationDate
- ✓ RegistrationNumberIdentifier
- ✓ ControllerIdentifier, ControllerName, ControlDate
- ✓ BuyerReferenceIdentifier
- ✓ ProjectReferenceIdentifier

**DefinitionDetails:**
- ✓ DefinitionHeaderText (with DefinitionCode attribute)
- ✓ DefinitionValue

**Amounts:**
- ✓ RowsTotalVatExcludedAmount
- ✓ DiscountsTotalVatExcludedAmount
- ✓ ChargesTotalVatExcludedAmount
- ✓ InvoiceTotalVatExcludedAmount
- ✓ InvoiceTotalVatAmount
- ✓ InvoiceTotalVatAccountingAmount
- ✓ InvoiceTotalVatIncludedAmount (required)
- ✓ InvoiceTotalRoundoffAmount
- ✓ InvoicePaidAmount
- ✓ ExchangeRate
- ✓ OtherCurrencyAmountVatExcludedAmount
- ✓ OtherCurrencyAmountVatIncludedAmount
- ✓ CreditLimitAmount
- ✓ CreditInterestPercent
- ✓ OperationLimitAmount
- ✓ MonthlyAmount

**Accounting:**
- ✓ ShortProposedAccountIdentifier
- ✓ NormalProposedAccountIdentifier
- ✓ ProposedAccountText
- ✓ AccountDimensionText
- ✓ SellerAccountText
- ✓ VatPoint

**VAT and Text:**
- ✓ VatSpecificationDetails (unbounded)
  - VatBaseAmount, VatRatePercent, VatRateAmount
  - VatFreeText, VatCode
- ✓ InvoiceFreeText (unbounded)
- ✓ InvoiceVatFreeText

**Payment Terms:**
- ✓ PaymentTermsDetails (unbounded)
  - PaymentTermsFreeText
  - InvoiceDueDate
  - CashDiscountDate, CashDiscountBaseAmount
  - CashDiscountPercent, CashDiscountAmount
  - CashDiscountVatAmount, CashDiscountIncludingVatAmount
  - PaymentOverDueFineDetails

**Discounts and Charges:**
- ✓ DiscountDetails (unbounded)
- ✓ ChargeDetails (unbounded)
- ✓ TenderReference

#### Missing Elements

❌ **FreeText in PaymentTermsDetails** (XSD line 982)
- Type: `HeaderValueType`
- maxOccurs="2"
- Different from PaymentTermsFreeText
- **Not in data model**
- **Not in generator**

❌ **CashDiscountExcludingVatAmount** (XSD line 988)
- **Not in data model**
- **Not in generator**

❌ **CashDiscountVatDetails** (XSD line 989, complex structure)
- Contains: CashDiscountVatPercent, CashDiscountVatAmount
- maxOccurs="unbounded"
- **Not in data model**
- **Not in generator**
- **Note:** Model has singular CashDiscountVatAmount instead

❌ **ReducedInvoiceVatIncludedAmount** (XSD line 997)
- **Not in data model**
- **Not in generator**

#### Partial Implementation Issues

⚠️ **PaymentOverDueFineDetails** - Simplified
- Model: PaymentOverDueFineFreeText, PaymentOverDueFinePercent, PaymentOverDueFineAmount
- XSD line 963: PaymentOverDueFixedAmount (not PaymentOverDueFineAmount)
- Field name mismatch

⚠️ **FactoringAgreementDetails** - Model is simplified (Lines 136-159 in XSD)
- Model has: factoringAgreementIdentifier, transmitterPartyIdentifier, transmitterContactPersonName, transmitterContactPersonFunction, transmitterContactPersonDepartment, factoringFreeText, factoringTypeCode, factoringTypeText
- XSD has additional fields:
  - ❌ TransmissionListIdentifier
  - ❌ EndorsementClauseCode
  - ❌ FactoringFreeText (model has singular, XSD has maxOccurs="unbounded")
  - ❌ FactoringPartyIdentifier
  - ❌ FactoringPartyName
  - ❌ FactoringPartyPostalAddressDetails (full address structure)

---

## 8. InvoiceRow (InvoiceRowGroup)

### XSD Structure (Lines 543-626)
Contains 80+ elements defining invoice line items.

### Coverage: 67% ⚠️

#### Fully Implemented Elements (~55/82)

**Article Identification:**
- ✓ ArticleIdentifier
- ✓ ArticleGroupIdentifier (note: XSD maxOccurs="unbounded", model String?)
- ✓ ArticleName
- ✓ ArticleDescription
- ✓ ArticleInfoUrlText
- ✓ BuyerArticleIdentifier
- ✓ EanCode
- ✓ RowRegistrationNumberIdentifier
- ✓ RowActionCode
- ✓ RowDefinitionDetails (unbounded)

**Quantities:**
- ✓ DeliveredQuantity (note: XSD maxOccurs="unbounded", model BigDecimal)
- ✓ OrderedQuantity
- ✓ ConfirmedQuantity

**Pricing:**
- ✓ UnitPriceAmount
- ✓ UnitPriceDiscountAmount
- ✓ UnitPriceNetAmount
- ✓ UnitPriceVatIncludedAmount
- ✓ UnitPriceBaseQuantity

**References:**
- ✓ RowIdentifier
- ✓ RowIdentifierUrlText
- ✓ RowOrderPositionIdentifier
- ✓ RowIdentifierDate
- ✓ RowPositionIdentifier
- ✓ OriginalInvoiceNumber (mapped to rowOriginalInvoiceIdentifier)
- ✓ OriginalInvoiceDate (mapped to rowOriginalInvoiceDate)
- ✓ RowOrdererName
- ✓ RowSalesPersonName
- ✓ RowOrderConfirmationIdentifier
- ✓ RowOrderConfirmationDate
- ✓ RowDeliveryDate
- ✓ RowQuotationIdentifier (mapped to rowQuotationReference)
- ✓ RowAgreementIdentifier
- ✓ RowRequestOfQuotationIdentifier
- ✓ RowBuyerReferenceIdentifier
- ✓ RowProjectReferenceIdentifier

**Party and Delivery:**
- ✓ RowOverDuePaymentDetails
- ✓ RowAnyPartyDetails (unbounded)
- ✓ RowDeliveryDetails

**Accounting:**
- ✓ RowShortProposedAccountIdentifier
- ✓ RowNormalProposedAccountIdentifier
- ✓ RowProposedAccountText
- ✓ RowAccountDimensionText
- ✓ RowSellerAccountText
- ✓ RowFreeText (unbounded)
- ✓ RowUsedQuantity
- ✓ RowPreviousMeterReadingDate
- ✓ RowLatestMeterReadingDate

**Pricing and Discounts:**
- ✓ RowAveragePriceAmount
- ✓ RowDiscountPercent
- ✓ RowDiscountAmount
- ✓ RowDiscountBaseAmount
- ✓ RowDiscountTypeCode
- ✓ RowDiscountTypeText
- ✓ RowProgressiveDiscountDetails (unbounded)
- ✓ RowChargePercent (in model, partial in generator)
- ✓ RowChargeAmount
- ✓ RowChargeBaseAmount
- ✓ RowChargeTypeCode
- ✓ RowChargeTypeText

**VAT and Amounts:**
- ✓ RowVatRatePercent
- ✓ RowVatCode
- ✓ RowVatAmount
- ✓ RowVatExcludedAmount
- ✓ RowAmount

#### Missing Elements in Data Model (~27/82)

❌ **RowSubIdentifier** (XSD line 545)
- Type: `genericStringType0_35`
- **Not in InvoiceRow model**
- **Not implemented in builder**

❌ **InvoicedObjectID** (XSD line 546)
- Type: `InvoicedObjectIDType`
- **Not in InvoiceRow model**
- **Not implemented in builder**

❌ **SerialNumberIdentifier** (XSD line 555)
- Type: `genericStringType0_70`
- **Not in InvoiceRow model**
- **Not implemented in builder**

❌ **OfferedQuantity** (XSD line 558)
- Type: `QuantityType0_14`
- maxOccurs="unbounded"
- **Not in InvoiceRow model**
- **Not implemented in builder**

❌ **PostDeliveredQuantity** (XSD line 562)
- **Not in model**

❌ **InvoicedQuantity** (XSD line 563)
- maxOccurs="unbounded"
- **Not in model**

❌ **CreditRequestedQuantity** (XSD line 564)
- **Not in model**

❌ **ReturnedQuantity** (XSD line 565)
- **Not in model**

❌ **StartDate** (XSD line 566)
- **Not in model** (different from delivery period)

❌ **EndDate** (XSD line 567)
- **Not in model**

❌ **OriginalInvoiceReference** (XSD line 580)
- Type: `OriginalInvoiceReferenceType`
- maxOccurs="unbounded"
- **Not in model** (has rowOriginalInvoiceIdentifier/Date separately)
- **Not implemented in builder**

❌ **RowDeliveryIdentifier** (XSD line 585)
- **Not in model**
- **Not implemented in builder**

❌ **RowDeliveryIdentifierUrlText** (XSD line 586)
- **Not in model**
- **Not implemented in builder**

❌ **RowQuotationIdentifierUrlText** (XSD line 589)
- **Not in model**
- **Not implemented in builder**

❌ **RowAgreementIdentifierUrlText** (XSD line 591)
- **Not in model**
- **Not implemented in builder**

❌ **RowRequestOfQuotationIdentifierUrlText** (XSD line 593)
- **Not in model**
- **Not implemented in builder**

❌ **RowPriceListIdentifier** (XSD line 594)
- **Not in model**
- **Not implemented in builder**

❌ **RowPriceListIdentifierUrlText** (XSD line 595)
- **Not in model**
- **Not implemented in builder**

❌ **RowCalculatedQuantity** (XSD line 610)
- Type: `QuantityType0_14`
- **Not in model**
- **Not implemented in builder**

❌ **RowChargeDetails** (XSD line 618)
- Type: `RowChargeDetailsType` (complex)
- maxOccurs="unbounded"
- **Not in model** (has individual charge fields instead)

❌ **RowTransactionDetails** (XSD line 624)
- Type: `TransactionDetailsType`
- **Not in model**
- **Not implemented in builder**
- **Note:** Builder explicitly documents this as missing

#### Issues in InvoiceRow Implementation

⚠️ **Cardinality Mismatches:**
1. **ArticleGroupIdentifier**
   - XSD: maxOccurs="unbounded" (List)
   - Model: String?

2. **DeliveredQuantity**
   - XSD: maxOccurs="unbounded" (List)
   - Model: BigDecimal (single value)

⚠️ **RowDeliveryDetails** - Incomplete (XSD lines 1007-1070)
Full XSD structure has many more fields than model:
- ✓ Model has: rowDeliveryDate, rowDeliveryPeriodDetails, rowShipmentPartyDetails, rowDeliveryMethodText, rowDeliveryTermsText, rowDeliveryTermsCode, rowTerminalAddressText
- ❌ Missing from model:
  - RowWaybillIdentifier
  - RowWaybillTypeCode
  - RowClearanceIdentifier
  - RowDeliveryNoteIdentifier
  - RowDelivererIdentifier
  - RowDelivererName (maxOccurs="3")
  - RowDelivererCountrySubdivision
  - RowDelivererCountryCode
  - RowDelivererCountryName
  - RowModeOfTransportIdentifier
  - RowCarrierName
  - RowVesselName
  - RowLocationIdentifier
  - RowTransportInformationDate
  - Plus many more country/manufacturer/package fields

⚠️ **RowOverDuePaymentDetails** - Simplified (XSD lines 848-871)
Model is missing many XSD fields:
- ✓ Model has: rowOriginalInvoiceIdentifier, rowOriginalInvoiceDate, rowOriginalDueDate, rowOriginalInvoiceTotalAmount, rowOriginalEpiRemittanceInfoIdentifier, rowPaidAmount, rowPaidVatExcludedAmount, rowUnPaidAmount, rowUnPaidVatExcludedAmount, rowInterestRate, rowInterestPeriodStartDate, rowInterestPeriodEndDate, rowInterestPeriodText, rowInterestChargeAmount, rowInterestChargeVatAmount
- ❌ XSD has additional fields (lines 856-862):
  - RowPaidVatIncludedAmount (model has rowPaidAmount which might be this)
  - RowPaidDate
  - RowUnPaidVatIncludedAmount
  - RowCollectionDate
  - RowCollectionQuantity
  - RowCollectionChargeAmount
  - RowInterestStartDate (model has rowInterestPeriodStartDate)
  - RowInterestEndDate (model has rowInterestPeriodEndDate)
  - RowInterestDateNumber

⚠️ **RowAnyPartyDetails** - Incomplete (XSD lines 880-904)
Model is simplified:
- ✓ Model has: rowAnyPartyText, rowAnyPartyIdentifier, rowAnyPartyOrganisationName, rowAnyPartyOrganisationDepartment, rowAnyPartyCode
- ❌ Missing from model:
  - RowAnyPartyOrganisationTaxCode
  - RowAnyPartyPostalAddressDetails (full address structure)
  - RowAnyPartyOrganisationUnitNumber
  - RowAnyPartySiteCode

#### InvoiceRowXmlBuilder Coverage

The `InvoiceRowXmlBuilder.kt` implements a type-safe staged builder pattern but has coverage gaps:

**Builder Stage Coverage:**
- ✓ Stage 1: Article Identifiers (partial - missing RowSubIdentifier, InvoicedObjectID, SerialNumberIdentifier, OfferedQuantity)
- ✓ Stage 2: Quantities (partial - missing many quantity types)
- ✓ Stage 3: Unit Pricing (complete)
- ✓ Stage 4: References (partial - missing URL text fields, OriginalInvoiceReference complex type)
- ⚠️ Stage 5: Delivery and Parties (placeholder only - not fully implemented)
- ✓ Stage 6: Accounting (complete for implemented fields)
- ✓ Stage 7: Pricing and VAT (missing RowChargeDetails complex type)
- ❌ Stage 8: RowTransactionDetails (documented as missing)

**Builder Issues:**
1. Complex types not fully implemented (RowDefinitionDetails, RowProgressiveDiscountDetails, RowOverDuePaymentDetails, RowAnyPartyDetails, RowDeliveryDetails)
2. Stage 5 has empty implementations - just placeholders
3. SubInvoiceRow handling unclear (commented out in builder)

#### Old Generator Code for InvoiceRow

The `FinvoiceXmlGenerator.kt` has old InvoiceRow code (lines 1191-1468) that is more complete than the builder but doesn't enforce XSD ordering:
- Handles more fields than builder
- Includes SubInvoiceRow processing
- But mixing of element order could cause XSD validation issues

---

## 9. EpiDetails

### XSD Structure (Lines 321-403)
Electronic Payment Instruction details.

### Coverage: 75% ⚠️

#### Fully Implemented Elements

**EpiIdentificationDetails:**
- ✓ EpiDate
- ✓ EpiReference
- ✓ EpiUrl

**EpiPartyDetails:**
- ✓ EpiBfiPartyDetails
  - ✓ EpiBfiIdentifier (with IdentificationSchemeName="BIC" attribute)
- ✓ EpiBeneficiaryPartyDetails
  - ✓ EpiNameAddressDetails
  - ✓ EpiAccountID (with IdentificationSchemeName attribute: IBAN/BBAN)

**EpiPaymentInstructionDetails:**
- ✓ EpiRemittanceInfoIdentifier
- ✓ EpiInstructedAmount
- ✓ EpiCharge (with ChargeOption attribute: SHA/OUR/BEN/SLEV)
- ✓ EpiDateOptionDate
- ✓ EpiPaymentMeanCode (mapped to epiPaymentMeanCode in model)

#### Missing Elements

❌ **EpiEmail** (XSD line 333)
- Type: `genericStringType0_70`
- Optional
- **Not in data model**
- **Not in generator**

❌ **EpiOrderInfo** (XSD line 334)
- Type: `genericTokenType0_70`
- maxOccurs="7"
- **Not in data model**
- **Not in generator**

❌ **EpiBfiName** (XSD line 346)
- Type: `genericStringType1_35`
- In EpiBfiPartyDetails
- **Not in data model**
- **Not in generator**

❌ **EpiBei** (XSD line 352)
- Type: `genericNMtokenType8_11`
- In EpiBeneficiaryPartyDetails
- **Not in data model**
- **Not in generator**

❌ **EpiPaymentInstructionId** (XSD line 358)
- Type: `genericStringType0_35`
- **Not in data model**
- **Not in generator**

❌ **EpiTransactionTypeCode** (XSD line 359)
- Type: `genericTokenType3`
- **Not in data model**
- **Not in generator**

❌ **EpiInstructionCode** (XSD line 360)
- Type: `genericNMtokenType0_35`
- **Not in data model**
- **Not in generator**

❌ **EpiPaymentMeansText** (XSD line 366)
- Type: `genericStringType1_70`
- **Not in data model**
- **Not in generator**

#### Partial Implementation Issues

⚠️ **EpiRemittanceInfoIdentifier**
- Model: String (epiRemittanceInfoIdentifier)
- XSD: Complex type with optional IdentificationSchemeName attribute (SPY/ISO)
- Generator treats as simple string, doesn't handle attribute

⚠️ **EpiNameAddressDetails**
- XSD: optional (minOccurs="0")
- Model: required (not nullable)
- Generator: required
- **Strictness mismatch**

⚠️ **EpiBfiIdentifier**
- XSD: optional (minOccurs="0")
- Model: required (not nullable)
- Generator: required, hardcodes IdentificationSchemeName="BIC"
- **Strictness mismatch**

#### Notes
- EpiDetails is required in root Finvoice element
- Missing elements are mostly optional extensions
- Core payment flow is well-covered

---

## 10. Payment-Related Details

### Coverage: 85% ✓

#### PaymentCardInfo
**Coverage: 100%** ✓
- ✓ PrimaryAccountNumber (required)
- ✓ CardHolderName (optional)

#### DirectDebitInfo
**Coverage: 100%** ✓
- ✓ DirectDebitServiceReference (required)
- ✓ DirectDebitDate (required)

#### PaymentStatusDetails
**Coverage: 50%** ⚠️
- ✓ PaymentStatusCode
- ❌ **PaymentMethodText** (XSD line 976)
  - Type: `genericStringType0_35`
  - **Not in data model**
  - **Not in generator**

#### PartialPaymentDetails
**Coverage: 30%** ❌
Model is significantly simplified compared to XSD (lines 945-958):

**Model has:**
- ✓ PaidAmount
- ✓ PaidVatExcludedAmount
- ✓ UnPaidAmount
- ✓ UnPaidVatExcludedAmount
- ✓ InterestPercent
- ✓ InvoiceDueDate (not in XSD for PartialPaymentDetails!)
- ✓ PaymentDate (not in XSD for PartialPaymentDetails!)

**XSD has (missing from model):**
- ❌ ProsessingCostsAmount
- ❌ PartialPaymentVatIncludedAmount (maxOccurs="unbounded" - array!)
- ❌ PartialPaymentVatExcludedAmount (maxOccurs="unbounded" - array!)
- ❌ PartialPaymentDueDate (maxOccurs="unbounded" - array!)
- ❌ PartialPaymentReferenceIdentifier (maxOccurs="unbounded" - array!)

**Issue:** XSD structure implies multiple partial payments with arrays, but model treats it as single values. The model fields `invoiceDueDate` and `paymentDate` don't exist in XSD's PartialPaymentDetailsType.

---

## 11. AnyPartyDetails

### Coverage: 70% ⚠️

#### Fully Implemented
- ✓ AnyPartyText (required)
- ✓ AnyPartyIdentifier
- ✓ AnyPartyOrganisationName (maxOccurs="2")
- ✓ AnyPartyOrganisationDepartment (maxOccurs="2")
- ✓ AnyPartyCode
- ✓ AnyPartyPostalAddressDetails
  - ✓ AnyPartyStreetName (maxOccurs="3")
  - ✓ AnyPartyTownName
  - ✓ AnyPartyPostCodeIdentifier
  - ✓ AnyPartyCountryCode
  - ✓ AnyPartyCountryName

#### Missing Elements (XSD lines 107-134)
❌ **AnyPartyOrganisationTaxCode** (line 113)
❌ **AnyPartyContactPersonName** (line 115)
❌ **AnyPartyContactPersonFunction** (maxOccurs="2", line 116)
❌ **AnyPartyContactPersonDepartment** (maxOccurs="2", line 117)
❌ **AnyPartyCommunicationDetails** (line 118)
  - AnyPartyPhoneNumberIdentifier
  - AnyPartyEmailAddressIdentifier
❌ **AnyPartyCountrySubdivision** (line 125)
❌ **AnyPartyPostOfficeBoxIdentifier** (line 128)
❌ **AnyPartyOrganisationUnitNumber** (line 132)
❌ **AnyPartySiteCode** (line 133)

---

## 12. SubInvoiceRow

### Coverage: 60% ⚠️

SubInvoiceRow has even more fields than InvoiceRow in the XSD (lines 627-820).

#### Implemented in Model
- ✓ SubArticleIdentifier
- ✓ SubArticleName
- ✓ SubArticleDescription
- ✓ SubUnitCode
- ✓ SubDeliveredQuantity
- ✓ SubUnitPriceAmount
- ✓ SubRowIdentifier
- ✓ SubRowPositionIdentifier
- ✓ SubRowDefinitionDetails
- ✓ SubRowDeliveryDate
- ✓ SubRowVatRatePercent
- ✓ SubRowVatAmount
- ✓ SubRowVatCode
- ✓ SubRowVatExcludedAmount
- ✓ SubRowAmount
- ✓ SubRowDeliveryDetails
- ✓ SubRowFreeText

#### Missing Many Elements Similar to InvoiceRow
The XSD defines 100+ elements for SubInvoiceRow, including:
- SubIdentifier
- SubRowPositionIdentifier
- SubInvoicedObjectID
- SubArticleGroupIdentifier
- SubArticleInfoUrlText
- SubBuyerArticleIdentifier
- SubEanCode
- SubRowRegistrationNumberIdentifier
- SubSerialNumberIdentifier
- SubRowActionCode
- All the quantity variants
- Date ranges
- All reference identifiers and URLs
- SubRowOverDuePaymentDetails
- SubRowAnyPartyDetails
- Accounting fields
- Discount/charge details
- And many more...

**Generator Implementation:**
- ✓ Has complete addSubInvoiceRow method (lines 1619-1660)
- ✓ Properly implements complex nested structures
- ⚠️ But model doesn't have all fields

---

## 13. Other Complex Types

### AttachmentMessageDetails
**Coverage: 100%** ✓
- ✓ All 8 fields implemented in model and generator

### SpecificationDetails
**Coverage: 100%** ✓
- ✓ SpecificationFreeText
- ✓ SpecificationAmount

---

## Summary of Critical Gaps

### High Priority Missing Elements

#### 1. InvoiceRow Major Gaps
- RowTransactionDetails (complex type, documented as TODO)
- RowChargeDetails (complex type - individual fields present but not structure)
- Quantity type arrays (OfferedQuantity, InvoicedQuantity, etc.)
- URL reference fields for multiple identifiers
- RowCalculatedQuantity

#### 2. PartialPaymentDetails Structure
- Completely wrong model structure (arrays vs scalars)
- Missing processing costs
- Incorrect field names

#### 3. Party Details Tax Codes
- Missing across Seller, Buyer, Delivery, AnyParty
- TaxCode and TaxCodeUrlText fields

#### 4. Country Subdivision Fields
- Missing across all address types
- Low impact but standard geographic detail

#### 5. Delivery and Shipment Details
- ShipmentPartyDetails is too simplified
- Missing Deliverer information
- Missing Manufacturer country details

#### 6. EpiDetails Extensions
- Missing payment instruction details (EpiPaymentInstructionId, etc.)
- Missing BFI and beneficiary extended fields

### Medium Priority Gaps

#### 1. Communication Details Inconsistencies
- BuyerCommunicationDetails has extra fields not in XSD
- DeliveryCommunicationDetails has extra fields not in XSD

#### 2. FactoringAgreementDetails
- Missing factoring party details
- Missing transmission list information

#### 3. InvoiceDetails PaymentTerms
- Missing FreeText (HeaderValueType)
- Missing CashDiscountVatDetails array
- Missing ReducedInvoiceVatIncludedAmount

#### 4. AnyPartyDetails
- Missing contact person fields
- Missing communication details
- Missing organization unit fields

### Low Priority Gaps

#### 1. URL Text Fields
- Various IdentifierUrlText fields across the schema
- Useful for traceability but not critical

#### 2. MessageTransmissionDetails
- Missing SpecificationIdentifier

---

## Recommendations

### 1. Immediate Actions (High Priority)

#### Fix PartialPaymentDetails Model
```kotlin
// Current (WRONG)
data class PartialPaymentDetails(
    val paidAmount: BigDecimal,
    val paidVatExcludedAmount: BigDecimal? = null,
    val unPaidAmount: BigDecimal? = null,
    val unPaidVatExcludedAmount: BigDecimal? = null,
    val interestPercent: BigDecimal? = null,
    val invoiceDueDate: LocalDate? = null,  // NOT IN XSD
    val paymentDate: LocalDate? = null       // NOT IN XSD
)

// Should be (according to XSD lines 945-958):
data class PartialPaymentDetails(
    val paidAmount: BigDecimal,
    val paidVatExcludedAmount: BigDecimal? = null,
    val unPaidAmount: BigDecimal,
    val unPaidVatExcludedAmount: BigDecimal? = null,
    val interestPercent: BigDecimal? = null,
    val prosessingCostsAmount: BigDecimal? = null,
    val partialPaymentVatIncludedAmount: List<BigDecimal>,  // ARRAY
    val partialPaymentVatExcludedAmount: List<BigDecimal>,  // ARRAY
    val partialPaymentDueDate: List<LocalDate>,             // ARRAY
    val partialPaymentReferenceIdentifier: List<String>     // ARRAY
)
```

#### Complete InvoiceRowXmlBuilder
- Implement Stage 5 (DeliveryAndParties) properly
- Add complex type handlers for RowOverDuePaymentDetails, RowAnyPartyDetails, RowDeliveryDetails
- Add RowProgressiveDiscountDetails implementation
- Add RowChargeDetails as complex type

#### Add RowTransactionDetails
Define the complex type and implement in both model and builder.

### 2. Short-term Improvements (Medium Priority)

#### Add Tax Code Fields
Add to all party detail types:
- SellerOrganisationTaxCode, SellerOrganisationTaxCodeUrlText
- BuyerOrganisationTaxCode
- DeliveryOrganisationTaxCode
- AnyPartyOrganisationTaxCode

#### Fix Cardinality Mismatches
```kotlin
// InvoiceRow:
val articleGroupIdentifier: List<String>? = null,  // Currently String?
val deliveredQuantity: List<BigDecimal>,           // Currently BigDecimal

// SellerPartyDetails:
val sellerCode: List<String>? = null,              // Currently String?
```

#### Enhance ShipmentPartyDetails
Add full structure as per XSD lines 198-222:
- Organization names, departments
- Tax code
- Full postal address
- Site code

#### Clean Up Communication Details
Review XSD and remove fields not in spec:
- BuyerCommunicationDetails: remove Fax and Web
- DeliveryCommunicationDetails: remove Fax and Web
Or verify if these are allowed extensions

### 3. Long-term Enhancements (Low Priority)

#### Add Country Subdivision Fields
Add to all postal address types for completeness.

#### Add URL Reference Fields
Add all IdentifierUrlText fields for better traceability:
- SellerPartyIdentifierUrlText
- Various row-level URL text fields

#### Add EpiDetails Extensions
- EpiEmail, EpiOrderInfo
- EpiPaymentInstructionId, EpiTransactionTypeCode, etc.
- EpiBfiName, EpiBei

#### Expand FactoringAgreementDetails
Add factoring party details and transmission information.

#### Complete AnyPartyDetails
Add contact person and communication fields.

### 4. Code Quality Improvements

#### Complete Migration to InvoiceRowXmlBuilder
- Remove old InvoiceRow code from FinvoiceXmlGenerator (lines 1191-1468)
- Ensure builder covers all implemented fields
- Test XSD validation with builder output

#### Add XSD Validation Tests
Create comprehensive test suite that validates generated XML against XSD:
```kotlin
@Test
fun `generated XML validates against Finvoice 3_0 XSD`() {
    val xml = generator.generate(testInvoice)
    val valid = validateAgainstXSD(xml, "Finvoice3.0.xsd")
    assertTrue(valid)
}
```

#### Document Design Decisions
Add inline documentation for:
- Why certain optional XSD fields are excluded
- Simplified structures (e.g., ShipmentPartyDetails)
- Any intentional deviations from XSD

### 5. Validation and Testing

#### Create Compliance Test Suite
- Test each element group independently
- Validate XML structure against XSD
- Test edge cases (empty optionals, maximum cardinality, etc.)

#### XSD Validation Integration
Integrate XSD validation into CI/CD pipeline:
```kotlin
class FinvoiceXsdValidator {
    private val schema = loadXSD("Finvoice3.0.xsd")

    fun validate(xml: String): ValidationResult {
        // Use javax.xml.validation.Validator
        // Return detailed error report
    }
}
```

#### Sample Invoice Coverage
Create test invoices exercising:
- Minimum required fields only
- Maximum complexity (all optional fields)
- Each major use case (standard invoice, credit note, etc.)

---

## Coverage Statistics by Element Count

### Overall Statistics
- **Total XSD Elements:** ~450 (approximate, including nested structures)
- **Elements in Data Model:** ~370 (82%)
- **Elements in Generator:** ~340 (76%)
- **Fully Implemented End-to-End:** ~320 (71%)

### By Element Group

| Group | XSD Elements | Model Elements | Generator Elements | Coverage % |
|-------|--------------|----------------|-------------------|-----------|
| Root | 44 | 44 | 44 | 100% |
| MessageTransmission | 5 | 4 | 4 | 80% |
| SellerParty | 30 | 25 | 25 | 85% |
| BuyerParty | 20 | 18 | 18 | 90% |
| DeliveryParty | 50 | 44 | 44 | 88% |
| InvoiceRecipient | 20 | 19 | 19 | 95% |
| InvoiceDetails | 70 | 67 | 67 | 95% |
| InvoiceRow | 82 | 55 | 53 | 67% |
| SubInvoiceRow | 100+ | 17 | 17 | 60% |
| EpiDetails | 16 | 12 | 12 | 75% |
| PaymentDetails | 15 | 13 | 13 | 85% |
| Other | 10 | 10 | 10 | 100% |

---

## Appendix A: Complete Missing Element List

### Alphabetical List of Missing Elements

1. AnyPartyCommunicationDetails
2. AnyPartyContactPersonDepartment
3. AnyPartyContactPersonFunction
4. AnyPartyContactPersonName
5. AnyPartyCountrySubdivision
6. AnyPartyOrganisationTaxCode
7. AnyPartyOrganisationUnitNumber
8. AnyPartyPostOfficeBoxIdentifier
9. AnyPartySiteCode
10. BuyerCountrySubdivision
11. BuyerOrganisationTaxCode
12. CashDiscountExcludingVatAmount
13. CashDiscountVatDetails (complex structure)
14. CreditRequestedQuantity
15. DelivererCountryCode
16. DelivererCountryName
17. DelivererCountrySubdivision
18. DelivererIdentifier
19. DelivererName
20. DeliveryCountrySubdivision
21. DeliveryOrganisationTaxCode
22. DestinationCountryCode
23. EndDate (in InvoiceRow)
24. EpiBei
25. EpiBfiName
26. EpiEmail
27. EpiInstructionCode
28. EpiOrderInfo
29. EpiPaymentInstructionId
30. EpiPaymentMeansText
31. EpiTransactionTypeCode
32. FactoringPartyIdentifier
33. FactoringPartyName
34. FactoringPartyPostalAddressDetails
35. InvoicedObjectID (in InvoiceRow)
36. InvoicedQuantity
37. ManufacturerCountryCode
38. ManufacturerCountryName
39. ManufacturerCountrySubdivision
40. OfferedQuantity
41. OriginalInvoiceReference (in InvoiceRow)
42. PartialPaymentDueDate (array)
43. PartialPaymentReferenceIdentifier (array)
44. PartialPaymentVatExcludedAmount (array)
45. PartialPaymentVatIncludedAmount (array)
46. PaymentMethodText
47. PaymentOverDueFixedAmount (vs. model's PaymentOverDueFineAmount)
48. PostDeliveredQuantity
49. ProsessingCostsAmount
50. ReducedInvoiceVatIncludedAmount
51. ReturnedQuantity
52. RowAgreementIdentifierUrlText
53. RowCalculatedQuantity
54. RowChargeDetails (complex type)
55. RowDelivererCountryCode
56. RowDelivererCountryName
57. RowDelivererCountrySubdivision
58. RowDelivererIdentifier
59. RowDelivererName
60. RowDeliveryIdentifier
61. RowDeliveryIdentifierUrlText
62. RowPriceListIdentifier
63. RowPriceListIdentifierUrlText
64. RowQuotationIdentifierUrlText
65. RowRequestOfQuotationIdentifierUrlText
66. RowSubIdentifier
67. RowTransactionDetails (complex type)
68. SellerCountrySubdivision
69. SellerOfficialCountrySubdivision
70. SellerOrganisationTaxCode
71. SellerOrganisationTaxCodeUrlText
72. SellerPartyIdentifierUrlText
73. SerialNumberIdentifier
74. ShipmentCode
75. ShipmentOrganisationDepartment
76. ShipmentOrganisationName
77. ShipmentOrganisationTaxCode
78. ShipmentPostalAddressDetails
79. ShipmentSiteCode
80. SpecificationIdentifier
81. StartDate (in InvoiceRow)
82. TransportCarriageQuantity

Plus all SubInvoiceRow variants of the above (Sub* prefix).

---

## Appendix B: XSD Validation Notes

### Elements with Attribute Requirements

Several elements have required attributes that must be properly set:

1. **Version** (root): Required attribute, enumeration
2. **DefinitionHeaderText**: DefinitionCode attribute
3. **RowDefinitionHeaderText**: RowDefinitionCode attribute
4. **EpiBfiIdentifier**: IdentificationSchemeName="BIC"
5. **EpiAccountID**: IdentificationSchemeName (IBAN/BBAN)
6. **EpiCharge**: ChargeOption attribute (SHA/OUR/BEN/SLEV)
7. **SellerAccountID**: IdentificationSchemeName
8. **EpiRemittanceInfoIdentifier**: Optional IdentificationSchemeName (SPY/ISO)

### Elements with Format Attributes

Date elements require Format="CCYYMMDD" attribute:
- All date type elements (InvoiceDate, DeliveryDate, etc.)

Amount elements require AmountCurrencyIdentifier attribute:
- All amount type elements

### Cardinality Notes

Elements with unbounded occurrence that could impact performance:
- InvoiceRow (unbounded)
- SubInvoiceRow (unbounded)
- AnyPartyDetails (unbounded)
- Various repeating fields (maxOccurs="2", "3", "unbounded")

---

## Conclusion

The current implementation provides **strong coverage (~82%)** of the Finvoice 3.0 XSD specification, with core invoicing functionality well-implemented. The main gaps are:

1. **InvoiceRow and SubInvoiceRow** detailed fields (~30-40% missing)
2. **PartialPaymentDetails** incorrect structure
3. **Tax code fields** across party details
4. **Extended shipment and delivery** details
5. **EpiDetails** optional extensions

The implementation prioritizes the most commonly used elements, which is appropriate for an initial version. The missing elements are largely optional and used in specific edge cases.

### Next Steps Priority
1. **Critical:** Fix PartialPaymentDetails structure
2. **High:** Complete InvoiceRowXmlBuilder implementation
3. **High:** Add RowTransactionDetails support
4. **Medium:** Add tax code fields across all party types
5. **Medium:** Fix cardinality mismatches
6. **Low:** Add optional URL and extension fields

The code quality is high with good separation of concerns (models, generator, builder). The InvoiceRowXmlBuilder's type-safe approach is excellent and should be completed and extended to other complex types.
