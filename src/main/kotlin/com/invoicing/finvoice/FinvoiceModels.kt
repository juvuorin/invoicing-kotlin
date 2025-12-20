package com.invoicing.finvoice

import java.math.BigDecimal
import java.time.LocalDate

/**
 * Finvoice 3.0 data models
 * Based on: https://www.finanssiala.fi/wp-content/uploads/2021/03/Finvoice_palvelukuvaus_30.pdf
 */

data class Finvoice(
    val version: String = "3.0",
    val messageTransmissionDetails: MessageTransmissionDetails,
    val sellerPartyDetails: SellerPartyDetails,
    val sellerCommunicationDetails: SellerCommunicationDetails? = null,
    val sellerInformationDetails: SellerInformationDetails? = null,
    val sellerOrganisationUnitNumber: String? = null,
    val sellerSiteCode: String? = null,
    val invoiceDetails: InvoiceDetails,
    val buyerPartyDetails: BuyerPartyDetails,
    val buyerCommunicationDetails: BuyerCommunicationDetails? = null,
    val buyerInformationDetails: BuyerInformationDetails? = null,
    val buyerOrganisationUnitNumber: String? = null,
    val deliveryDetails: DeliveryDetails? = null,
    val deliveryPartyDetails: DeliveryPartyDetails? = null,
    val invoiceRecipientDetails: InvoiceRecipientDetails? = null,
    val invoiceRecipientCommunicationDetails: InvoiceRecipientCommunicationDetails? = null,
    val invoiceRows: List<InvoiceRow>,
    val epiDetails: EpiDetails,
    val vatSpecificationDetails: List<VatSpecificationDetails>? = null,
    val paymentTermsDetails: PaymentTermsDetails? = null,
    val attachmentMessageDetails: List<AttachmentMessageDetails>? = null
)

data class MessageTransmissionDetails(
    val messageIdentifier: String,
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
    val messageTimeStamp: LocalDate,
    val implementationCode: String? = null,
    val refToMessageIdentifier: String? = null
)

data class SellerPartyDetails(
    val sellerPartyIdentifier: String,
    val sellerPartyIdentifierUrlText: String? = null,
    val sellerOrganisationName: List<String>,
    val sellerOrganisationTradingName: String? = null,
    val sellerOrganisationDepartment: List<String>? = null,
    val sellerCode: String? = null,
    val sellerPostalAddressDetails: SellerPostalAddressDetails? = null
)

data class SellerPostalAddressDetails(
    val sellerStreetName: List<String>? = null,
    val sellerTownName: String? = null,
    val sellerPostCodeIdentifier: String? = null,
    val sellerCountrySubdivision: String? = null,
    val countryCode: String? = null,
    val countryName: String? = null,
    val sellerPostOfficeBoxIdentifier: String? = null
)

data class SellerCommunicationDetails(
    val sellerPhoneNumberIdentifier: String? = null,
    val sellerEmailaddressIdentifier: String? = null
)

data class SellerInformationDetails(
    val sellerVatIdentifier: String? = null,
    val sellerTaxRegistrationText: String? = null,
    val sellerOfficialPostalAddressDetails: SellerOfficialPostalAddressDetails? = null,
    val sellerCommonTaxRegistrationText: String? = null,
    val sellerOrganisationUnitNumber: String? = null,
    val sellerHomeStateIdentifier: String? = null,
    val sellerVatRegistrationText: String? = null,
    val sellerVatRegistrationDate: LocalDate? = null,
    val sellerAdditionalIdentifiers: List<String>? = null
)

data class SellerOfficialPostalAddressDetails(
    val sellerOfficialStreetName: List<String>? = null,
    val sellerOfficialTownName: String? = null,
    val sellerOfficialPostCodeIdentifier: String? = null,
    val sellerOfficialCountrySubdivision: String? = null,
    val countryCode: String? = null,
    val countryName: String? = null
)

data class InvoiceDetails(
    val invoiceTypeCode: String,
    val invoiceTypeText: String? = null,
    val originCode: String? = null,
    val originText: String? = null,
    val invoiceNumber: String,
    val invoiceDate: LocalDate,
    val originalInvoiceNumber: String? = null,
    val originalInvoiceDate: LocalDate? = null,
    val invoicingPeriodStartDate: LocalDate? = null,
    val invoicingPeriodEndDate: LocalDate? = null,
    val sellerReferenceIdentifier: String? = null,
    val sellerReferenceIdentifierUrlText: String? = null,
    val buyersSellerIdentifier: String? = null,
    val sellersBuyerIdentifier: String? = null,
    val orderIdentifier: String? = null,
    val orderIdentifierUrlText: String? = null,
    val ordererName: String? = null,
    val orderDate: LocalDate? = null,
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
    val invoiceFreeText: List<String>? = null,
    val invoiceTotalVatExcludedAmount: BigDecimal,
    val invoiceTotalVatAmount: BigDecimal,
    val invoiceTotalVatIncludedAmount: BigDecimal,
    val invoiceTotalRoundoffAmount: BigDecimal? = null,
    val creditLimitAmount: BigDecimal? = null,
    val operationLimitAmount: BigDecimal? = null,
    val monthlyAmount: BigDecimal? = null,
    val shortProposedAccountIdentifier: String? = null,
    val normalProposedAccountIdentifier: String? = null,
    val proposedAccountText: String? = null,
    val accountDimensionText: String? = null,
    val sellerAccountText: String? = null,
    val vatPoint: LocalDate? = null,
    val vatSpecificationDetails: List<VatSpecificationDetails>? = null,
    val invoiceTotalVatAccountingAmount: BigDecimal? = null,
    val paymentTermsDetails: PaymentTermsDetails? = null,
    val discountDetails: List<DiscountDetails>? = null,
    val rowsTotalVatExcludedAmount: BigDecimal? = null,
    val totalWeightGross: BigDecimal? = null,
    val waybillIdentifier: String? = null,
    val waybillTypeCode: String? = null,
    val clearanceIdentifier: String? = null,
    val deliveryNoteIdentifier: String? = null,
    val deliveryPeriodDetails: DeliveryPeriodDetails? = null,
    val modeOfTransportIdentifier: String? = null,
    val carrierName: String? = null,
    val containerIdentifier: String? = null,
    val shipName: String? = null,
    val transportInformationDate: LocalDate? = null,
    val countryOfOrigin: String? = null,
    val countryOfDestinationName: String? = null,
    val placeOfDischarge: String? = null,
    val finalDestinationName: String? = null,
    val manufacturerArticleIdentifier: String? = null,
    val manufacturerIdentifier: String? = null,
    val manufacturerName: String? = null,
    val manufacturerCountryCode: String? = null,
    val manufacturerCountryName: String? = null,
    val manufacturerOrderIdentifier: String? = null,
    val packageDetails: PackageDetails? = null
)

data class DefinitionDetails(
    val definitionHeaderText: String,
    val definitionValue: String
)

data class DeliveryPeriodDetails(
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null
)

data class PackageDetails(
    val packageLength: BigDecimal? = null,
    val packageWidth: BigDecimal? = null,
    val packageHeight: BigDecimal? = null,
    val packageNetWeight: BigDecimal? = null,
    val packageGrossWeight: BigDecimal? = null,
    val packageVolume: BigDecimal? = null
)

data class BuyerPartyDetails(
    val buyerPartyIdentifier: String,
    val buyerPartyIdentifierUrlText: String? = null,
    val buyerOrganisationName: List<String>,
    val buyerOrganisationTradingName: String? = null,
    val buyerOrganisationDepartment: List<String>? = null,
    val buyerCode: String? = null,
    val buyerPostalAddressDetails: BuyerPostalAddressDetails? = null
)

data class BuyerPostalAddressDetails(
    val buyerStreetName: List<String>? = null,
    val buyerTownName: String? = null,
    val buyerPostCodeIdentifier: String? = null,
    val buyerCountrySubdivision: String? = null,
    val countryCode: String? = null,
    val countryName: String? = null,
    val buyerPostOfficeBoxIdentifier: String? = null
)

data class BuyerCommunicationDetails(
    val buyerPhoneNumberIdentifier: String? = null,
    val buyerEmailaddressIdentifier: String? = null
)

data class BuyerInformationDetails(
    val buyerVatIdentifier: String? = null,
    val buyerTaxRegistrationText: String? = null,
    val buyerOfficialPostalAddressDetails: BuyerOfficialPostalAddressDetails? = null,
    val buyerCommonTaxRegistrationText: String? = null,
    val buyerOrganisationUnitNumber: String? = null,
    val buyerHomeStateIdentifier: String? = null,
    val buyerVatRegistrationText: String? = null,
    val buyerVatRegistrationDate: LocalDate? = null
)

data class BuyerOfficialPostalAddressDetails(
    val buyerOfficialStreetName: List<String>? = null,
    val buyerOfficialTownName: String? = null,
    val buyerOfficialPostCodeIdentifier: String? = null,
    val buyerOfficialCountrySubdivision: String? = null,
    val countryCode: String? = null,
    val countryName: String? = null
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
    val modeOfTransportIdentifier: String? = null,
    val carrierName: String? = null,
    val transportInformationDate: LocalDate? = null,
    val countryOfOrigin: String? = null,
    val countryOfDestinationName: String? = null,
    val placeOfDischarge: String? = null,
    val finalDestinationName: String? = null,
    val manufacturerIdentifier: String? = null,
    val manufacturerName: String? = null,
    val manufacturerCountryCode: String? = null,
    val manufacturerCountryName: String? = null
)

data class ShipmentPartyDetails(
    val shipmentPartyIdentifier: String? = null,
    val shipmentPartyIdentifierUrlText: String? = null,
    val shipmentOrganisationName: List<String>? = null,
    val shipmentOrganisationDepartment: List<String>? = null,
    val shipmentCode: String? = null,
    val shipmentSiteCode: String? = null,
    val shipmentPostalAddressDetails: ShipmentPostalAddressDetails? = null
)

data class ShipmentPostalAddressDetails(
    val shipmentStreetName: List<String>? = null,
    val shipmentTownName: String? = null,
    val shipmentPostCodeIdentifier: String? = null,
    val shipmentCountrySubdivision: String? = null,
    val countryCode: String? = null,
    val countryName: String? = null
)

data class DeliveryPartyDetails(
    val deliveryPartyIdentifier: String,
    val deliveryPartyIdentifierUrlText: String? = null,
    val deliveryOrganisationName: List<String>,
    val deliveryOrganisationTradingName: String? = null,
    val deliveryOrganisationDepartment: List<String>? = null,
    val deliveryCode: String? = null,
    val deliveryPostalAddressDetails: DeliveryPostalAddressDetails? = null
)

data class DeliveryPostalAddressDetails(
    val deliveryStreetName: List<String>? = null,
    val deliveryTownName: String? = null,
    val deliveryPostCodeIdentifier: String? = null,
    val deliveryCountrySubdivision: String? = null,
    val countryCode: String? = null,
    val countryName: String? = null,
    val deliveryPostOfficeBoxIdentifier: String? = null
)

data class InvoiceRecipientDetails(
    val invoiceRecipientPartyIdentifier: String,
    val invoiceRecipientOrganisationName: List<String>,
    val invoiceRecipientOrganisationTradingName: String? = null,
    val invoiceRecipientDepartment: List<String>? = null,
    val invoiceRecipientCode: String? = null,
    val invoiceRecipientPostalAddressDetails: InvoiceRecipientPostalAddressDetails? = null
)

data class InvoiceRecipientPostalAddressDetails(
    val invoiceRecipientStreetName: List<String>? = null,
    val invoiceRecipientTownName: String? = null,
    val invoiceRecipientPostCodeIdentifier: String? = null,
    val invoiceRecipientCountrySubdivision: String? = null,
    val countryCode: String? = null,
    val countryName: String? = null,
    val invoiceRecipientPostOfficeBoxIdentifier: String? = null
)

data class InvoiceRecipientCommunicationDetails(
    val invoiceRecipientPhoneNumberIdentifier: String? = null,
    val invoiceRecipientEmailaddressIdentifier: String? = null
)

data class InvoiceRow(
    val articleIdentifier: String? = null,
    val articleGroupIdentifier: String? = null,
    val articleName: String? = null,
    val articleDescription: List<String>? = null,
    val articleInfoUrlText: String? = null,
    val buyerArticleIdentifier: String? = null,
    val eanCode: String? = null,
    val registrationNumberIdentifier: String? = null,
    val serialNumberIdentifier: String? = null,
    val rowIdentifier: String? = null,
    val rowIdentifierUrlText: String? = null,
    val rowIdentifierDate: LocalDate? = null,
    val rowOrdererName: String? = null,
    val rowSalesPersonName: String? = null,
    val rowOrderConfirmationIdentifier: String? = null,
    val rowOrderConfirmationDate: LocalDate? = null,
    val originalInvoiceNumber: String? = null,
    val rowActionCode: String? = null,
    val rowDefinitionDetails: List<RowDefinitionDetails>? = null,
    val offeredQuantity: BigDecimal? = null,
    val deliveredQuantity: BigDecimal,
    val orderedQuantity: BigDecimal? = null,
    val confirmedQuantity: BigDecimal? = null,
    val postDeliveredQuantity: BigDecimal? = null,
    val invoicedQuantity: BigDecimal? = null,
    val creditRequestedQuantity: BigDecimal? = null,
    val returnedQuantity: BigDecimal? = null,
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val unitPriceAmount: BigDecimal,
    val unitPriceDiscountAmount: BigDecimal? = null,
    val unitPriceNetAmount: BigDecimal? = null,
    val unitPriceVatIncludedAmount: BigDecimal? = null,
    val unitPriceBaseQuantity: BigDecimal? = null,
    val rowIdentifierText: String? = null,
    val rowPositionIdentifier: String? = null,
    val rowDeliveryDate: LocalDate? = null,
    val rowDeliveryPeriodDetails: DeliveryPeriodDetails? = null,
    val originalRowPrice: BigDecimal? = null,
    val rowFreeText: List<String>? = null,
    val rowUsedQuantity: BigDecimal? = null,
    val rowPreviousMeterReadingDate: LocalDate? = null,
    val rowLatestMeterReadingDate: LocalDate? = null,
    val rowCalculatedQuantity: BigDecimal? = null,
    val rowAveragePriceAmount: BigDecimal? = null,
    val rowDiscountPercent: BigDecimal? = null,
    val rowDiscountAmount: BigDecimal? = null,
    val rowDiscountBaseAmount: BigDecimal? = null,
    val rowDiscountTypeCode: String? = null,
    val rowDiscountTypeText: String? = null,
    val rowProgressiveDiscountDetails: List<RowProgressiveDiscountDetails>? = null,
    val rowChargeDetails: List<RowChargeDetails>? = null,
    val rowVatRatePercent: BigDecimal,
    val rowVatCode: String? = null,
    val rowVatAmount: BigDecimal,
    val rowVatExcludedAmount: BigDecimal,
    val rowAmount: BigDecimal,
    val rowTransactionDetails: RowTransactionDetails? = null,
    val rowShortProposedAccountIdentifier: String? = null,
    val rowNormalProposedAccountIdentifier: String? = null,
    val rowProposedAccountText: String? = null,
    val rowAccountDimensionText: String? = null,
    val rowSellerAccountText: String? = null,
    val sellerReferenceIdentifier: String? = null,
    val buyerReferenceIdentifier: String? = null,
    val projectReferenceIdentifier: String? = null,
    val overDuePaymentDetails: OverDuePaymentDetails? = null,
    val rowAgreementDetails: RowAgreementDetails? = null,
    val rowDeliveryDetails: RowDeliveryDetails? = null,
    val subInvoiceRows: List<SubInvoiceRow>? = null
)

data class RowDefinitionDetails(
    val definitionHeaderText: String,
    val definitionValue: String
)

data class RowProgressiveDiscountDetails(
    val progressiveDiscountBase: BigDecimal? = null,
    val progressiveDiscountPercent: BigDecimal? = null,
    val progressiveDiscountAmount: BigDecimal? = null
)

data class RowChargeDetails(
    val chargeTypeCode: String? = null,
    val chargeTypeText: String? = null,
    val chargeBaseAmount: BigDecimal? = null,
    val chargePercent: BigDecimal? = null,
    val chargeAmount: BigDecimal? = null,
    val chargeVatRatePercent: BigDecimal? = null,
    val chargeVatAmount: BigDecimal? = null
)

data class RowTransactionDetails(
    val rowTransactionDate: LocalDate? = null,
    val rowTransactionAmount: BigDecimal? = null,
    val rowTransactionVatAmount: BigDecimal? = null
)

data class OverDuePaymentDetails(
    val originalInvoiceNumber: String? = null,
    val originalInvoiceDate: LocalDate? = null,
    val originalDueDate: LocalDate? = null,
    val originalInvoiceTotalAmount: BigDecimal? = null,
    val originalEpiRemittanceInfoIdentifier: String? = null,
    val originalEpiPaymentInstructionIdentifier: String? = null,
    val paidAmount: BigDecimal? = null,
    val paidVatExcludedAmount: BigDecimal? = null,
    val unPaidAmount: BigDecimal? = null,
    val unPaidVatExcludedAmount: BigDecimal? = null,
    val interestRate: BigDecimal? = null,
    val interestPeriodStartDate: LocalDate? = null,
    val interestPeriodEndDate: LocalDate? = null,
    val interestDays: Int? = null,
    val interestChargePeriodText: String? = null,
    val interestChargeAmount: BigDecimal? = null,
    val interestChargeVatAmount: BigDecimal? = null
)

data class RowAgreementDetails(
    val rowAgreementIdentifier: String? = null,
    val rowAgreementDate: LocalDate? = null,
    val rowAgreementType: String? = null,
    val rowAgreementTypeCode: String? = null
)

data class RowDeliveryDetails(
    val rowDeliveryDate: LocalDate? = null,
    val rowDeliveryPeriodDetails: DeliveryPeriodDetails? = null,
    val rowTerminalAddressText: String? = null,
    val rowWaybillIdentifier: String? = null,
    val rowWaybillTypeCode: String? = null,
    val rowClearanceIdentifier: String? = null,
    val rowDeliveryNoteIdentifier: String? = null,
    val rowPackageDetails: PackageDetails? = null
)

data class SubInvoiceRow(
    val subArticleIdentifier: String? = null,
    val subArticleName: String? = null,
    val subArticleDescription: List<String>? = null,
    val subEanCode: String? = null,
    val subQuantity: BigDecimal? = null,
    val subUnitCode: String? = null,
    val subUnitPriceAmount: BigDecimal? = null,
    val subUnitPriceVatIncludedAmount: BigDecimal? = null,
    val subUnitPriceBaseQuantity: BigDecimal? = null,
    val subRowPositionIdentifier: String? = null,
    val subRowDefinitionDetails: List<RowDefinitionDetails>? = null,
    val subFreeText: List<String>? = null,
    val subVatRatePercent: BigDecimal? = null,
    val subVatCode: String? = null,
    val subVatAmount: BigDecimal? = null,
    val subVatExcludedAmount: BigDecimal? = null,
    val subAmount: BigDecimal? = null,
    val subDiscountPercent: BigDecimal? = null,
    val subDiscountAmount: BigDecimal? = null
)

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
    val epiBfiIdentifier: String,
    val epiBfiIdentifierType: String? = null
)

data class EpiBeneficiaryPartyDetails(
    val epiNameAddressDetails: String,
    val epiBei: String? = null,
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
    val epiPaymentMeansText: String? = null,
    val epiPaymentMeansCode: String? = null
)

data class VatSpecificationDetails(
    val vatBaseAmount: BigDecimal,
    val vatRatePercent: BigDecimal,
    val vatRateAmount: BigDecimal,
    val vatCode: String? = null,
    val vatFreeText: String? = null,
    val vatFreeTextSubjectCode: String? = null
)

data class PaymentTermsDetails(
    val paymentTermsFreeText: String? = null,
    val invoiceDueDate: LocalDate? = null,
    val cashDiscountDate: LocalDate? = null,
    val cashDiscountBaseAmount: BigDecimal? = null,
    val cashDiscountPercent: BigDecimal? = null,
    val cashDiscountAmount: BigDecimal? = null,
    val cashDiscountVatDetails: List<CashDiscountVatDetails>? = null,
    val paymentOverDueFineDetails: PaymentOverDueFineDetails? = null
)

data class CashDiscountVatDetails(
    val cashDiscountVatPercent: BigDecimal? = null,
    val cashDiscountVatAmount: BigDecimal? = null
)

data class PaymentOverDueFineDetails(
    val paymentOverDueFineFreeText: String? = null,
    val paymentOverDueFinePercent: BigDecimal? = null
)

data class DiscountDetails(
    val freeText: String? = null,
    val amount: BigDecimal? = null,
    val baseAmount: BigDecimal? = null,
    val percent: BigDecimal? = null,
    val vatDetails: List<DiscountVatDetails>? = null
)

data class DiscountVatDetails(
    val discountVatPercent: BigDecimal? = null,
    val discountVatAmount: BigDecimal? = null
)

data class AttachmentMessageDetails(
    val attachmentMessageIdentifier: String? = null,
    val attachmentMessageHeaderText: String? = null,
    val attachmentMessageSubjectText: String? = null,
    val attachmentMessageFreeText: List<String>? = null,
    val attachmentMessageFilename: String,
    val attachmentMessageCode: String? = null,
    val attachmentMessageDescription: String? = null,
    val attachmentMessageCharacterSet: String? = null,
    val attachmentMessageAuthenticator: String? = null,
    val attachmentMessageProposedFilename: String? = null,
    val attachmentMessageVersionIdentifier: String? = null,
    val attachmentMessageDate: LocalDate? = null
)
