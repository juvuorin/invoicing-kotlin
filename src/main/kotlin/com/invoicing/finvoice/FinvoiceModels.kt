package com.invoicing.finvoice

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Finvoice 3.0 Data Models
 * Based on Finvoice3.0.xsd specification
 */

// Root element
data class Finvoice(
    val version: String = "3.0",
    val messageTransmissionDetails: MessageTransmissionDetails? = null,
    val sellerPartyDetails: SellerPartyDetails,
    val sellerOrganisationUnitNumber: String? = null,
    val sellerSiteCode: String? = null,
    val sellerContactPersonName: String? = null,
    val sellerContactPersonFunction: List<String>? = null,
    val sellerContactPersonDepartment: List<String>? = null,
    val sellerCommunicationDetails: SellerCommunicationDetails? = null,
    val sellerInformationDetails: SellerInformationDetails? = null,
    val invoiceSenderPartyDetails: InvoiceSenderPartyDetails? = null,
    val invoiceRecipientPartyDetails: InvoiceRecipientPartyDetails? = null,
    val invoiceRecipientOrganisationUnitNumber: String? = null,
    val invoiceRecipientSiteCode: String? = null,
    val invoiceRecipientContactPersonName: String? = null,
    val invoiceRecipientContactPersonFunction: List<String>? = null,
    val invoiceRecipientContactPersonDepartment: List<String>? = null,
    val invoiceRecipientLanguageCode: String? = null,
    val invoiceRecipientCommunicationDetails: InvoiceRecipientCommunicationDetails? = null,
    val buyerPartyDetails: BuyerPartyDetails,
    val buyerOrganisationUnitNumber: String? = null,
    val buyerSiteCode: String? = null,
    val buyerContactPersonName: String? = null,
    val buyerContactPersonFunction: List<String>? = null,
    val buyerContactPersonDepartment: List<String>? = null,
    val buyerCommunicationDetails: BuyerCommunicationDetails? = null,
    val deliveryPartyDetails: DeliveryPartyDetails? = null,
    val deliveryOrganisationUnitNumber: String? = null,
    val deliverySiteCode: String? = null,
    val deliveryContactPersonName: String? = null,
    val deliveryContactPersonFunction: List<String>? = null,
    val deliveryContactPersonDepartment: List<String>? = null,
    val deliveryCommunicationDetails: DeliveryCommunicationDetails? = null,
    val deliveryDetails: DeliveryDetails? = null,
    val anyPartyDetails: List<AnyPartyDetails>? = null,
    val invoiceDetails: InvoiceDetails,
    val paymentCardInfo: PaymentCardInfo? = null,
    val directDebitInfo: DirectDebitInfo? = null,
    val paymentStatusDetails: PaymentStatusDetails? = null,
    val partialPaymentDetails: List<PartialPaymentDetails>? = null,
    val factoringAgreementDetails: FactoringAgreementDetails? = null,
    val virtualBankBarcode: String? = null,
    val invoiceRows: List<InvoiceRow>,
    val specificationDetails: SpecificationDetails? = null,
    val epiDetails: EpiDetails,
    val invoiceUrlNameText: List<String>? = null,
    val invoiceUrlText: List<String>? = null,
    val storageUrlText: String? = null,
    val layOutIdentifier: String? = null,
    val invoiceSegmentIdentifier: String? = null,
    val controlChecksum: String? = null,
    val messageChecksum: String? = null,
    val controlStampText: String? = null,
    val acceptanceStampText: String? = null,
    val originalInvoiceFormat: String? = null,
    val attachmentMessageDetails: AttachmentMessageDetails? = null
)

// Message Transmission Details
data class MessageTransmissionDetails(
    val messageSenderDetails: MessageSenderDetails,
    val messageReceiverDetails: MessageReceiverDetails,
    val messageDetails: MessageDetails
)

data class MessageSenderDetails(
    val fromIdentifier: String,
    val fromIntermediator: String
)

data class MessageReceiverDetails(
    val toIdentifier: String,
    val toIntermediator: String
)

data class MessageDetails(
    val messageIdentifier: String,
    val messageTimeStamp: LocalDateTime,
    val refToMessageIdentifier: String? = null,
    val implementationCode: String? = null
)

// Party Details
data class SellerPartyDetails(
    val sellerPartyIdentifier: String,
    val sellerOrganisationName: List<String>? = null,
    val sellerOrganisationTradingName: String? = null,
    val sellerOrganisationDepartment: List<String>? = null,
    val sellerCode: String? = null,
    val sellerPostalAddressDetails: SellerPostalAddressDetails? = null
)

data class SellerPostalAddressDetails(
    val sellerStreetName: List<String>? = null,
    val sellerTownName: String? = null,
    val sellerPostCodeIdentifier: String? = null,
    val sellerCountryCode: String? = null,
    val sellerCountryName: String? = null,
    val sellerPostOfficeBoxIdentifier: String? = null
)

data class SellerCommunicationDetails(
    val sellerPhoneNumberIdentifier: String? = null,
    val sellerFaxNumberIdentifier: String? = null,
    val sellerEmailaddressIdentifier: String? = null,
    val sellerWebaddressIdentifier: String? = null
)

data class SellerInformationDetails(
    val sellerOfficialPostalAddressDetails: SellerOfficialPostalAddressDetails? = null,
    val sellerHomeTownName: String? = null,
    val sellerVatRegistrationText: String? = null,
    val sellerVatRegistrationDate: LocalDate? = null,
    val sellerTaxRegistrationText: String? = null,
    val sellerPhoneNumber: String? = null,
    val sellerFaxNumber: String? = null,
    val sellerCommonEmailaddressIdentifier: String? = null,
    val sellerWebaddressIdentifier: String? = null,
    val sellerFreeText: List<String>? = null,
    val sellerAccountDetails: List<SellerAccountDetails>? = null
)

data class SellerOfficialPostalAddressDetails(
    val sellerOfficialStreetName: List<String>? = null,
    val sellerOfficialTownName: String? = null,
    val sellerOfficialPostCodeIdentifier: String? = null,
    val sellerOfficialCountryCode: String? = null,
    val sellerOfficialCountryName: String? = null,
    val sellerOfficialPostOfficeBoxIdentifier: String? = null
)

data class SellerAccountDetails(
    val sellerAccountID: SellerAccountID,
    val sellerBic: String? = null
)

data class SellerAccountID(
    val value: String,
    val identificationSchemeName: String
)

data class BuyerPartyDetails(
    val buyerPartyIdentifier: String,
    val buyerOrganisationName: List<String>? = null,
    val buyerOrganisationTradingName: String? = null,
    val buyerOrganisationDepartment: List<String>? = null,
    val buyerCode: String? = null,
    val buyerPostalAddressDetails: BuyerPostalAddressDetails? = null
)

data class BuyerPostalAddressDetails(
    val buyerStreetName: List<String>? = null,
    val buyerTownName: String? = null,
    val buyerPostCodeIdentifier: String? = null,
    val buyerCountryCode: String? = null,
    val buyerCountryName: String? = null,
    val buyerPostOfficeBoxIdentifier: String? = null
)

data class BuyerCommunicationDetails(
    val buyerPhoneNumberIdentifier: String? = null,
    val buyerFaxNumberIdentifier: String? = null,
    val buyerEmailaddressIdentifier: String? = null,
    val buyerWebaddressIdentifier: String? = null
)

data class DeliveryPartyDetails(
    val deliveryPartyIdentifier: String,
    val deliveryOrganisationName: List<String>? = null,
    val deliveryOrganisationDepartment: List<String>? = null,
    val deliveryCode: String? = null,
    val deliveryPostalAddressDetails: DeliveryPostalAddressDetails? = null
)

data class DeliveryPostalAddressDetails(
    val deliveryStreetName: List<String>? = null,
    val deliveryTownName: String? = null,
    val deliveryPostCodeIdentifier: String? = null,
    val deliveryCountryCode: String? = null,
    val deliveryCountryName: String? = null,
    val deliveryPostOfficeBoxIdentifier: String? = null
)

data class DeliveryCommunicationDetails(
    val deliveryPhoneNumberIdentifier: String? = null,
    val deliveryFaxNumberIdentifier: String? = null,
    val deliveryEmailaddressIdentifier: String? = null,
    val deliveryWebaddressIdentifier: String? = null
)

data class DeliveryDetails(
    val deliveryDate: LocalDate? = null,
    val deliveryPeriodDetails: DeliveryPeriodDetails? = null,
    val shipmentPartyDetails: ShipmentPartyDetails? = null,
    val deliveryMethodText: String? = null,
    val deliveryTermsText: String? = null,
    val deliveryTermsCode: String? = null,
    val terminalAddressText: String? = null,
    val waybillIdentifier: String? = null,
    val waybillTypeCode: String? = null,
    val clearanceIdentifier: String? = null,
    val deliveryNoteIdentifier: String? = null,
    val modeOfTransportIdentifier: String? = null,
    val carrierName: String? = null,
    val vesselName: String? = null,
    val locationIdentifier: String? = null,
    val transportInformationDate: LocalDate? = null,
    val countryOfOrigin: String? = null,
    val countryOfDestinationName: String? = null,
    val placeOfDischarge: String? = null,
    val finalDestinationName: String? = null,
    val manufacturerPartyDetails: ManufacturerPartyDetails? = null,
    val manufacturerArticleIdentifier: String? = null,
    val manufacturerOrderIdentifier: String? = null,
    val packageDetails: PackageDetails? = null
)

data class DeliveryPeriodDetails(
    val startDate: LocalDate,
    val endDate: LocalDate
)

data class ShipmentPartyDetails(
    val shipmentPartyIdentifier: String? = null,
    val shipmentPartyName: String? = null
)

data class ManufacturerPartyDetails(
    val manufacturerIdentifier: String? = null,
    val manufacturerName: String? = null
)

data class PackageDetails(
    val packageLength: BigDecimal? = null,
    val packageWidth: BigDecimal? = null,
    val packageHeight: BigDecimal? = null,
    val packageWeight: BigDecimal? = null,
    val packageNetWeight: BigDecimal? = null,
    val packageVolume: BigDecimal? = null
)

// Invoice Sender/Recipient Details
data class InvoiceSenderPartyDetails(
    val invoiceSenderPartyIdentifier: String,
    val invoiceSenderOrganisationName: List<String>? = null,
    val invoiceSenderCode: String? = null
)

data class InvoiceRecipientPartyDetails(
    val invoiceRecipientPartyIdentifier: String,
    val invoiceRecipientOrganisationName: List<String>? = null,
    val invoiceRecipientDepartment: List<String>? = null,
    val invoiceRecipientCode: String? = null,
    val invoiceRecipientPostalAddressDetails: InvoiceRecipientPostalAddressDetails? = null
)

data class InvoiceRecipientPostalAddressDetails(
    val invoiceRecipientStreetName: List<String>? = null,
    val invoiceRecipientTownName: String? = null,
    val invoiceRecipientPostCodeIdentifier: String? = null,
    val invoiceRecipientCountryCode: String? = null,
    val invoiceRecipientCountryName: String? = null,
    val invoiceRecipientPostOfficeBoxIdentifier: String? = null
)

data class InvoiceRecipientCommunicationDetails(
    val invoiceRecipientPhoneNumberIdentifier: String? = null,
    val invoiceRecipientFaxNumberIdentifier: String? = null,
    val invoiceRecipientEmailaddressIdentifier: String? = null,
    val invoiceRecipientWebaddressIdentifier: String? = null
)

// Any Party Details
data class AnyPartyDetails(
    val anyPartyText: String,
    val anyPartyIdentifier: String? = null,
    val anyPartyOrganisationName: List<String>? = null,
    val anyPartyOrganisationDepartment: List<String>? = null,
    val anyPartyCode: String? = null,
    val anyPartyPostalAddressDetails: AnyPartyPostalAddressDetails? = null
)

data class AnyPartyPostalAddressDetails(
    val anyPartyStreetName: List<String>? = null,
    val anyPartyTownName: String? = null,
    val anyPartyPostCodeIdentifier: String? = null,
    val anyPartyCountryCode: String? = null,
    val anyPartyCountryName: String? = null
)

// Invoice Details
data class InvoiceDetails(
    val invoiceTypeCode: String,
    val invoiceTypeCodeUN: String? = null,
    val invoiceTypeText: String,
    val invoiceClassification: String? = null,
    val originCode: String,
    val originText: String? = null,
    val invoicedObjectID: String? = null,
    val invoiceNumber: String,
    val invoiceDate: LocalDate,
    val originalInvoiceNumber: String? = null,
    val originalInvoiceDate: LocalDate? = null,
    val originalInvoiceReference: List<OriginalInvoiceReference>? = null,
    val invoicingPeriodStartDate: LocalDate? = null,
    val invoicingPeriodEndDate: LocalDate? = null,
    val sellerReferenceIdentifier: String? = null,
    val sellerReferenceIdentifierUrlText: String? = null,
    val buyersSellerIdentifier: String? = null,
    val sellersBuyerIdentifier: String? = null,
    val orderIdentifier: String? = null,
    val orderIdentifierUrlText: String? = null,
    val orderDate: LocalDate? = null,
    val ordererName: String? = null,
    val salesPersonName: String? = null,
    val orderConfirmationIdentifier: String? = null,
    val orderConfirmationDate: LocalDate? = null,
    val agreementIdentifier: String? = null,
    val agreementIdentifierUrlText: String? = null,
    val agreementTypeText: String? = null,
    val agreementTypeCode: String? = null,
    val agreementDate: LocalDate? = null,
    val notificationIdentifier: String? = null,
    val notificationDate: LocalDate? = null,
    val registrationNumberIdentifier: String? = null,
    val controllerIdentifier: String? = null,
    val controllerName: String? = null,
    val controlDate: LocalDate? = null,
    val buyerReferenceIdentifier: String? = null,
    val projectReferenceIdentifier: String? = null,
    val definitionDetails: List<DefinitionDetails>? = null,
    val rowsTotalVatExcludedAmount: BigDecimal? = null,
    val discountsTotalVatExcludedAmount: BigDecimal? = null,
    val chargesTotalVatExcludedAmount: BigDecimal? = null,
    val invoiceTotalVatExcludedAmount: BigDecimal? = null,
    val invoiceTotalVatAmount: BigDecimal? = null,
    val invoiceTotalVatAccountingAmount: BigDecimal? = null,
    val invoiceTotalVatIncludedAmount: BigDecimal,
    val invoiceTotalRoundoffAmount: BigDecimal? = null,
    val invoicePaidAmount: BigDecimal? = null,
    val exchangeRate: BigDecimal? = null,
    val otherCurrencyAmountVatExcludedAmount: BigDecimal? = null,
    val otherCurrencyAmountVatIncludedAmount: BigDecimal? = null,
    val creditLimitAmount: BigDecimal? = null,
    val creditInterestPercent: BigDecimal? = null,
    val operationLimitAmount: BigDecimal? = null,
    val monthlyAmount: BigDecimal? = null,
    val shortProposedAccountIdentifier: String? = null,
    val normalProposedAccountIdentifier: String? = null,
    val proposedAccountText: String? = null,
    val accountDimensionText: String? = null,
    val sellerAccountText: String? = null,
    val vatPoint: LocalDate? = null,
    val vatSpecificationDetails: List<VatSpecificationDetails>? = null,
    val invoiceFreeText: List<String>? = null,
    val invoiceVatFreeText: String? = null,
    val paymentTermsDetails: List<PaymentTermsDetails>? = null,
    val discountDetails: List<DiscountDetails>? = null,
    val chargeDetails: List<ChargeDetails>? = null,
    val tenderReference: String? = null
)

data class OriginalInvoiceReference(
    val invoiceNumber: String? = null,
    val invoiceDate: LocalDate? = null
)

data class DefinitionDetails(
    val definitionHeaderText: String,
    val definitionCode: String,
    val definitionValue: String? = null
)

data class VatSpecificationDetails(
    val vatBaseAmount: BigDecimal,
    val vatRatePercent: BigDecimal,
    val vatRateAmount: BigDecimal,
    val vatFreeText: String? = null,
    val vatCode: String? = null
)

data class PaymentTermsDetails(
    val paymentTermsFreeText: String? = null,
    val invoiceDueDate: LocalDate? = null,
    val cashDiscountDate: LocalDate? = null,
    val cashDiscountBaseAmount: BigDecimal? = null,
    val cashDiscountPercent: BigDecimal? = null,
    val cashDiscountAmount: BigDecimal? = null,
    val cashDiscountVatAmount: BigDecimal? = null,
    val cashDiscountIncludingVatAmount: BigDecimal? = null,
    val paymentOverDueFineDetails: List<PaymentOverDueFineDetails>? = null
)

data class PaymentOverDueFineDetails(
    val paymentOverDueFineFreeText: String? = null,
    val paymentOverDueFinePercent: BigDecimal? = null,
    val paymentOverDueFineAmount: BigDecimal? = null
)

data class DiscountDetails(
    val freeText: String? = null,
    val baseAmount: BigDecimal? = null,
    val percent: BigDecimal? = null,
    val amount: BigDecimal? = null,
    val vatPercent: BigDecimal? = null,
    val vatAmount: BigDecimal? = null,
    val amountIncludingVat: BigDecimal? = null
)

data class ChargeDetails(
    val freeText: String? = null,
    val baseAmount: BigDecimal? = null,
    val percent: BigDecimal? = null,
    val amount: BigDecimal? = null,
    val vatPercent: BigDecimal? = null,
    val vatAmount: BigDecimal? = null,
    val amountIncludingVat: BigDecimal? = null
)

// Invoice Row
data class InvoiceRow(
    val articleIdentifier: String? = null,
    val articleGroupIdentifier: String? = null,
    val articleName: String,
    val articleDescription: List<String>? = null,
    val articleInfoUrlText: String? = null,
    val buyerArticleIdentifier: String? = null,
    val eanCode: String? = null,
    val discountedUnitPrice: String? = null,
    val unitCode: String? = null,
    val orderedQuantity: BigDecimal? = null,
    val deliveredQuantity: BigDecimal,
    val confirmedQuantity: BigDecimal? = null,
    val packagedQuantity: BigDecimal? = null,
    val materialAmount: BigDecimal? = null,
    val operationAmount: BigDecimal? = null,
    val transportAmount: BigDecimal? = null,
    val unitPriceAmount: BigDecimal,
    val unitPriceDiscountAmount: BigDecimal? = null,
    val unitPriceNetAmount: BigDecimal? = null,
    val unitPriceVatIncludedAmount: BigDecimal? = null,
    val unitPriceBaseQuantity: BigDecimal? = null,
    val rowIdentifier: String? = null,
    val rowIdentifierUrlText: String? = null,
    val rowIdentifierDate: LocalDate? = null,
    val rowOrderPositionIdentifier: String? = null,
    val rowOrdererName: String? = null,
    val rowSalesPersonName: String? = null,
    val rowOrderConfirmationIdentifier: String? = null,
    val rowOrderConfirmationDate: LocalDate? = null,
    val rowBuyerReferenceIdentifier: String? = null,
    val rowProjectReferenceIdentifier: String? = null,
    val rowOriginalInvoiceIdentifier: String? = null,
    val rowOriginalInvoiceDate: LocalDate? = null,
    val rowActionCode: String? = null,
    val rowDefinitionDetails: List<RowDefinitionDetails>? = null,
    val rowSellerAccountText: String? = null,
    val rowNormalProposedAccountIdentifier: String? = null,
    val rowProposedAccountText: String? = null,
    val rowAccountDimensionText: String? = null,
    val rowDeliveryDate: LocalDate? = null,
    val rowQuotationReference: String? = null,
    val rowAgreementIdentifier: String? = null,
    val rowRequestOfQuotationIdentifier: String? = null,
    val rowAgreementDate: LocalDate? = null,
    val rowManufacturerIdentifier: String? = null,
    val rowManufacturerArticleIdentifier: String? = null,
    val rowManufacturerOrderIdentifier: String? = null,
    val rowManufacturerSerialNumberIdentifier: String? = null,
    val rowManufacturerGoodsReceiptIdentifier: String? = null,
    val rowManufacturerGoodsReceiptDate: LocalDate? = null,
    val rowCountryOfOrigin: String? = null,
    val rowCustomsInfoText: String? = null,
    val rowCountryOfDestinationName: String? = null,
    val rowPlaceOfDischarge: String? = null,
    val rowFinalDestinationName: String? = null,
    val rowTerminalAddressText: String? = null,
    val rowWaybillIdentifier: String? = null,
    val rowWaybillTypeCode: String? = null,
    val rowClearanceIdentifier: String? = null,
    val rowDeliveryNoteIdentifier: String? = null,
    val rowRegistrationNumberIdentifier: String? = null,
    val rowControllerIdentifier: String? = null,
    val rowControllerName: String? = null,
    val rowControlDate: LocalDate? = null,
    val rowAveragePrice: BigDecimal? = null,
    val rowDiscountPercent: BigDecimal? = null,
    val rowDiscountAmount: BigDecimal? = null,
    val rowDiscountBaseAmount: BigDecimal? = null,
    val rowDiscountTypeCode: String? = null,
    val rowDiscountTypeText: String? = null,
    val rowProgressiveDiscountDetails: List<RowProgressiveDiscountDetails>? = null,
    val rowChargePercent: BigDecimal? = null,
    val rowChargeAmount: BigDecimal? = null,
    val rowChargeBaseAmount: BigDecimal? = null,
    val rowChargeTypeCode: String? = null,
    val rowChargeTypeText: String? = null,
    val rowVatRatePercent: BigDecimal,
    val rowVatAmount: BigDecimal,
    val rowVatCode: String? = null,
    val rowVatExcludedAmount: BigDecimal,
    val rowAmount: BigDecimal,
    val rowTransactionReasonCode: String? = null,
    val rowTransactionReasonText: String? = null,
    val rowPositionIdentifier: String? = null,
    val rowDeliveryIdentifierText: String? = null,
    val rowDeliveryIdentifierDate: LocalDate? = null,
    val rowOverDuePaymentDetails: RowOverDuePaymentDetails? = null,
    val rowAnyPartyDetails: List<RowAnyPartyDetails>? = null,
    val rowDeliveryDetails: RowDeliveryDetails? = null,
    val rowShortProposedAccountIdentifier: String? = null,
    val rowNormalProposedAccountText: String? = null,
    val rowAccountingObjectCode: String? = null,
    val rowFreeText: List<String>? = null,
    val rowVatFreeText: String? = null,
    val rowUsedQuantity: BigDecimal? = null,
    val rowPreviousMeterReadingDate: LocalDate? = null,
    val rowLatestMeterReadingDate: LocalDate? = null,
    val rowMeasuredQuantity: BigDecimal? = null,
    val subInvoiceRow: List<SubInvoiceRow>? = null
)

data class RowDefinitionDetails(
    val rowDefinitionHeaderText: String,
    val rowDefinitionCode: String,
    val rowDefinitionValue: String? = null
)

data class RowProgressiveDiscountDetails(
    val rowProgressiveDiscountBase: BigDecimal? = null,
    val rowProgressiveDiscountPercent: BigDecimal? = null,
    val rowProgressiveDiscountAmount: BigDecimal? = null,
    val rowProgressiveDiscountBaseAmount: BigDecimal? = null
)

data class RowOverDuePaymentDetails(
    val rowOriginalInvoiceIdentifier: String? = null,
    val rowOriginalInvoiceDate: LocalDate? = null,
    val rowOriginalDueDate: LocalDate? = null,
    val rowOriginalInvoiceTotalAmount: BigDecimal? = null,
    val rowOriginalEpiRemittanceInfoIdentifier: String? = null,
    val rowPaidAmount: BigDecimal? = null,
    val rowPaidVatExcludedAmount: BigDecimal? = null,
    val rowUnPaidAmount: BigDecimal? = null,
    val rowUnPaidVatExcludedAmount: BigDecimal? = null,
    val rowInterestRate: BigDecimal? = null,
    val rowInterestPeriodStartDate: LocalDate? = null,
    val rowInterestPeriodEndDate: LocalDate? = null,
    val rowInterestPeriodText: String? = null,
    val rowInterestChargeAmount: BigDecimal? = null,
    val rowInterestChargeVatAmount: BigDecimal? = null
)

data class RowAnyPartyDetails(
    val rowAnyPartyText: String,
    val rowAnyPartyIdentifier: String? = null,
    val rowAnyPartyOrganisationName: List<String>? = null,
    val rowAnyPartyOrganisationDepartment: List<String>? = null,
    val rowAnyPartyCode: String? = null
)

data class RowDeliveryDetails(
    val rowDeliveryDate: LocalDate? = null,
    val rowDeliveryPeriodDetails: RowDeliveryPeriodDetails? = null,
    val rowShipmentPartyDetails: RowShipmentPartyDetails? = null,
    val rowDeliveryMethodText: String? = null,
    val rowDeliveryTermsText: String? = null,
    val rowDeliveryTermsCode: String? = null,
    val rowTerminalAddressText: String? = null
)

data class RowDeliveryPeriodDetails(
    val rowDeliveryPeriodStartDate: LocalDate,
    val rowDeliveryPeriodEndDate: LocalDate
)

data class RowShipmentPartyDetails(
    val rowShipmentPartyIdentifier: String? = null,
    val rowShipmentPartyName: String? = null
)

data class SubInvoiceRow(
    val subArticleIdentifier: String? = null,
    val subArticleName: String,
    val subArticleDescription: List<String>? = null,
    val subUnitCode: String? = null,
    val subDeliveredQuantity: BigDecimal,
    val subUnitPriceAmount: BigDecimal,
    val subRowIdentifier: String? = null,
    val subRowPositionIdentifier: String? = null,
    val subRowDefinitionDetails: List<SubRowDefinitionDetails>? = null,
    val subRowDeliveryDate: LocalDate? = null,
    val subRowVatRatePercent: BigDecimal,
    val subRowVatAmount: BigDecimal,
    val subRowVatCode: String? = null,
    val subRowVatExcludedAmount: BigDecimal,
    val subRowAmount: BigDecimal,
    val subRowDeliveryDetails: SubRowDeliveryDetails? = null,
    val subRowFreeText: List<String>? = null
)

data class SubRowDefinitionDetails(
    val subRowDefinitionHeaderText: String,
    val subRowDefinitionCode: String,
    val subRowDefinitionValue: String? = null
)

data class SubRowDeliveryDetails(
    val subRowDeliveryDate: LocalDate? = null,
    val subRowDeliveryPeriodDetails: SubRowDeliveryPeriodDetails? = null
)

data class SubRowDeliveryPeriodDetails(
    val subRowDeliveryPeriodStartDate: LocalDate,
    val subRowDeliveryPeriodEndDate: LocalDate
)

// EPI Details
data class EpiDetails(
    val epiIdentificationDetails: EpiIdentificationDetails,
    val epiPartyDetails: EpiPartyDetails,
    val epiPaymentInstructionDetails: EpiPaymentInstructionDetails
)

data class EpiIdentificationDetails(
    val epiDate: LocalDate,
    val epiReference: String,
    val epiUrl: String? = null
)

data class EpiPartyDetails(
    val epiBfiPartyDetails: EpiBfiPartyDetails,
    val epiBeneficiaryPartyDetails: EpiBeneficiaryPartyDetails
)

data class EpiBfiPartyDetails(
    val epiBfiIdentifier: String
)

data class EpiBeneficiaryPartyDetails(
    val epiNameAddressDetails: String,
    val epiAccountID: EpiAccountID
)

data class EpiAccountID(
    val value: String,
    val identificationSchemeName: String
)

data class EpiPaymentInstructionDetails(
    val epiRemittanceInfoIdentifier: String,
    val epiInstructedAmount: BigDecimal,
    val epiCharge: String,
    val epiDateOptionDate: LocalDate,
    val epiPaymentMeanCode: String? = null
)

// Payment, Specification, and Other Details
data class PaymentCardInfo(
    val primaryAccountNumber: String,
    val cardHolderName: String? = null
)

data class DirectDebitInfo(
    val directDebitServiceReference: String,
    val directDebitDate: LocalDate
)

data class PaymentStatusDetails(
    val paymentStatusCode: String
)

data class PartialPaymentDetails(
    val paidAmount: BigDecimal,
    val paidVatExcludedAmount: BigDecimal? = null,
    val unPaidAmount: BigDecimal? = null,
    val unPaidVatExcludedAmount: BigDecimal? = null,
    val interestPercent: BigDecimal? = null,
    val invoiceDueDate: LocalDate? = null,
    val paymentDate: LocalDate? = null
)

data class FactoringAgreementDetails(
    val factoringAgreementIdentifier: String,
    val transmitterPartyIdentifier: String? = null,
    val transmitterContactPersonName: String? = null,
    val transmitterContactPersonFunction: String? = null,
    val transmitterContactPersonDepartment: String? = null,
    val factoringFreeText: String? = null,
    val factoringTypeCode: String? = null,
    val factoringTypeText: String? = null
)

data class SpecificationDetails(
    val specificationFreeText: String? = null,
    val specificationAmount: BigDecimal? = null
)

data class AttachmentMessageDetails(
    val attachmentMessageIdentifier: String? = null,
    val attachmentMessageHeaderText: String? = null,
    val attachmentMessageFilename: String? = null,
    val attachmentMessageContentText: String? = null,
    val attachmentMessageDetails: String? = null,
    val attachmentMessageProposedFilename: String? = null,
    val attachmentMessageVersionIdentifier: String? = null,
    val attachmentMessageDate: LocalDate? = null
)
