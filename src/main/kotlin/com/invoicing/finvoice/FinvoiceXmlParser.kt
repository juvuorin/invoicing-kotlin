package com.invoicing.finvoice

import org.w3c.dom.Element
import org.w3c.dom.Node
import org.w3c.dom.NodeList
import java.io.StringReader
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Parses Finvoice 3.0 XML into data models
 */
class FinvoiceXmlParser {

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd")

    fun parse(xml: String): Finvoice {
        val docFactory = DocumentBuilderFactory.newInstance()
        val docBuilder = docFactory.newDocumentBuilder()
        val doc = docBuilder.parse(org.xml.sax.InputSource(StringReader(xml)))
        doc.documentElement.normalize()

        val root = doc.documentElement

        return Finvoice(
            version = root.getAttribute("Version") ?: "3.0",
            messageTransmissionDetails = parseMessageTransmissionDetails(root.getFirstElement("MessageTransmissionDetails")),
            sellerPartyDetails = parseSellerPartyDetails(root.getFirstElement("SellerPartyDetails")),
            sellerCommunicationDetails = root.getFirstElementOrNull("SellerCommunicationDetails")?.let { parseSellerCommunicationDetails(it) },
            sellerInformationDetails = root.getFirstElementOrNull("SellerInformationDetails")?.let { parseSellerInformationDetails(it) },
            sellerOrganisationUnitNumber = root.getFirstElementTextOrNull("SellerOrganisationUnitNumber"),
            sellerSiteCode = root.getFirstElementTextOrNull("SellerSiteCode"),
            invoiceDetails = parseInvoiceDetails(root.getFirstElement("InvoiceDetails")),
            buyerPartyDetails = parseBuyerPartyDetails(root.getFirstElement("BuyerPartyDetails")),
            buyerCommunicationDetails = root.getFirstElementOrNull("BuyerCommunicationDetails")?.let { parseBuyerCommunicationDetails(it) },
            buyerInformationDetails = root.getFirstElementOrNull("BuyerInformationDetails")?.let { parseBuyerInformationDetails(it) },
            buyerOrganisationUnitNumber = root.getFirstElementTextOrNull("BuyerOrganisationUnitNumber"),
            deliveryDetails = root.getFirstElementOrNull("DeliveryDetails")?.let { parseDeliveryDetails(it) },
            deliveryPartyDetails = root.getFirstElementOrNull("DeliveryPartyDetails")?.let { parseDeliveryPartyDetails(it) },
            invoiceRecipientDetails = root.getFirstElementOrNull("InvoiceRecipientDetails")?.let { parseInvoiceRecipientDetails(it) },
            invoiceRecipientCommunicationDetails = root.getFirstElementOrNull("InvoiceRecipientCommunicationDetails")?.let { parseInvoiceRecipientCommunicationDetails(it) },
            invoiceRows = root.getElements("InvoiceRow").map { parseInvoiceRow(it) },
            epiDetails = parseEpiDetails(root.getFirstElement("EpiDetails")),
            vatSpecificationDetails = root.getElements("VatSpecificationDetails").map { parseVatSpecificationDetails(it) }.takeIf { it.isNotEmpty() },
            paymentTermsDetails = root.getFirstElementOrNull("PaymentTermsDetails")?.let { parsePaymentTermsDetails(it) },
            attachmentMessageDetails = root.getElements("AttachmentMessageDetails").map { parseAttachmentMessageDetails(it) }.takeIf { it.isNotEmpty() }
        )
    }

    private fun parseMessageTransmissionDetails(element: Element): MessageTransmissionDetails {
        return MessageTransmissionDetails(
            messageIdentifier = element.getFirstElementText("MessageIdentifier"),
            messageSenderDetails = MessageSenderDetails(
                fromIdentifier = element.getFirstElement("MessageSenderDetails").getFirstElementText("FromIdentifier"),
                fromIntermediator = element.getFirstElement("MessageSenderDetails").getFirstElementText("FromIntermediator")
            ),
            messageReceiverDetails = MessageReceiverDetails(
                toIdentifier = element.getFirstElement("MessageReceiverDetails").getFirstElementText("ToIdentifier"),
                toIntermediator = element.getFirstElement("MessageReceiverDetails").getFirstElementText("ToIntermediator")
            ),
            messageDetails = element.getFirstElement("MessageDetails").let { details ->
                MessageDetails(
                    messageTimeStamp = parseDate(details.getFirstElementText("MessageTimeStamp")),
                    implementationCode = details.getFirstElementTextOrNull("ImplementationCode"),
                    refToMessageIdentifier = details.getFirstElementTextOrNull("RefToMessageIdentifier")
                )
            }
        )
    }

    private fun parseSellerPartyDetails(element: Element): SellerPartyDetails {
        return SellerPartyDetails(
            sellerPartyIdentifier = element.getFirstElementText("SellerPartyIdentifier"),
            sellerPartyIdentifierUrlText = element.getFirstElementTextOrNull("SellerPartyIdentifierUrlText"),
            sellerOrganisationName = element.getElementsText("SellerOrganisationName"),
            sellerOrganisationTradingName = element.getFirstElementTextOrNull("SellerOrganisationTradingName"),
            sellerOrganisationDepartment = element.getElementsText("SellerOrganisationDepartment").takeIf { it.isNotEmpty() },
            sellerCode = element.getFirstElementTextOrNull("SellerCode"),
            sellerPostalAddressDetails = element.getFirstElementOrNull("SellerPostalAddressDetails")?.let { parseSellerPostalAddressDetails(it) }
        )
    }

    private fun parseSellerPostalAddressDetails(element: Element): SellerPostalAddressDetails {
        return SellerPostalAddressDetails(
            sellerStreetName = element.getElementsText("SellerStreetName").takeIf { it.isNotEmpty() },
            sellerTownName = element.getFirstElementTextOrNull("SellerTownName"),
            sellerPostCodeIdentifier = element.getFirstElementTextOrNull("SellerPostCodeIdentifier"),
            sellerCountrySubdivision = element.getFirstElementTextOrNull("SellerCountrySubdivision"),
            countryCode = element.getFirstElementTextOrNull("CountryCode"),
            countryName = element.getFirstElementTextOrNull("CountryName"),
            sellerPostOfficeBoxIdentifier = element.getFirstElementTextOrNull("SellerPostOfficeBoxIdentifier")
        )
    }

    private fun parseSellerCommunicationDetails(element: Element): SellerCommunicationDetails {
        return SellerCommunicationDetails(
            sellerPhoneNumberIdentifier = element.getFirstElementTextOrNull("SellerPhoneNumberIdentifier"),
            sellerEmailaddressIdentifier = element.getFirstElementTextOrNull("SellerEmailaddressIdentifier")
        )
    }

    private fun parseSellerInformationDetails(element: Element): SellerInformationDetails {
        return SellerInformationDetails(
            sellerVatIdentifier = element.getFirstElementTextOrNull("SellerVatIdentifier"),
            sellerTaxRegistrationText = element.getFirstElementTextOrNull("SellerTaxRegistrationText"),
            sellerOfficialPostalAddressDetails = element.getFirstElementOrNull("SellerOfficialPostalAddressDetails")?.let { parseSellerOfficialPostalAddressDetails(it) },
            sellerCommonTaxRegistrationText = element.getFirstElementTextOrNull("SellerCommonTaxRegistrationText"),
            sellerOrganisationUnitNumber = element.getFirstElementTextOrNull("SellerOrganisationUnitNumber"),
            sellerHomeStateIdentifier = element.getFirstElementTextOrNull("SellerHomeStateIdentifier"),
            sellerVatRegistrationText = element.getFirstElementTextOrNull("SellerVatRegistrationText"),
            sellerVatRegistrationDate = element.getFirstElementTextOrNull("SellerVatRegistrationDate")?.let { parseDate(it) },
            sellerAdditionalIdentifiers = element.getElementsText("SellerAdditionalIdentifier").takeIf { it.isNotEmpty() }
        )
    }

    private fun parseSellerOfficialPostalAddressDetails(element: Element): SellerOfficialPostalAddressDetails {
        return SellerOfficialPostalAddressDetails(
            sellerOfficialStreetName = element.getElementsText("SellerOfficialStreetName").takeIf { it.isNotEmpty() },
            sellerOfficialTownName = element.getFirstElementTextOrNull("SellerOfficialTownName"),
            sellerOfficialPostCodeIdentifier = element.getFirstElementTextOrNull("SellerOfficialPostCodeIdentifier"),
            sellerOfficialCountrySubdivision = element.getFirstElementTextOrNull("SellerOfficialCountrySubdivision"),
            countryCode = element.getFirstElementTextOrNull("CountryCode"),
            countryName = element.getFirstElementTextOrNull("CountryName")
        )
    }

    private fun parseInvoiceDetails(element: Element): InvoiceDetails {
        return InvoiceDetails(
            invoiceTypeCode = element.getFirstElementText("InvoiceTypeCode"),
            invoiceTypeText = element.getFirstElementTextOrNull("InvoiceTypeText"),
            originCode = element.getFirstElementTextOrNull("OriginCode"),
            originText = element.getFirstElementTextOrNull("OriginText"),
            invoiceNumber = element.getFirstElementText("InvoiceNumber"),
            invoiceDate = parseDate(element.getFirstElementText("InvoiceDate")),
            originalInvoiceNumber = element.getFirstElementTextOrNull("OriginalInvoiceNumber"),
            originalInvoiceDate = element.getFirstElementTextOrNull("OriginalInvoiceDate")?.let { parseDate(it) },
            invoicingPeriodStartDate = element.getFirstElementTextOrNull("InvoicingPeriodStartDate")?.let { parseDate(it) },
            invoicingPeriodEndDate = element.getFirstElementTextOrNull("InvoicingPeriodEndDate")?.let { parseDate(it) },
            sellerReferenceIdentifier = element.getFirstElementTextOrNull("SellerReferenceIdentifier"),
            sellerReferenceIdentifierUrlText = element.getFirstElementTextOrNull("SellerReferenceIdentifierUrlText"),
            buyersSellerIdentifier = element.getFirstElementTextOrNull("BuyersSellerIdentifier"),
            sellersBuyerIdentifier = element.getFirstElementTextOrNull("SellersBuyerIdentifier"),
            orderIdentifier = element.getFirstElementTextOrNull("OrderIdentifier"),
            orderIdentifierUrlText = element.getFirstElementTextOrNull("OrderIdentifierUrlText"),
            ordererName = element.getFirstElementTextOrNull("OrdererName"),
            orderDate = element.getFirstElementTextOrNull("OrderDate")?.let { parseDate(it) },
            agreementIdentifier = element.getFirstElementTextOrNull("AgreementIdentifier"),
            agreementIdentifierUrlText = element.getFirstElementTextOrNull("AgreementIdentifierUrlText"),
            agreementTypeText = element.getFirstElementTextOrNull("AgreementTypeText"),
            agreementTypeCode = element.getFirstElementTextOrNull("AgreementTypeCode"),
            agreementDate = element.getFirstElementTextOrNull("AgreementDate")?.let { parseDate(it) },
            notificationIdentifier = element.getFirstElementTextOrNull("NotificationIdentifier"),
            notificationDate = element.getFirstElementTextOrNull("NotificationDate")?.let { parseDate(it) },
            registrationNumberIdentifier = element.getFirstElementTextOrNull("RegistrationNumberIdentifier"),
            controllerIdentifier = element.getFirstElementTextOrNull("ControllerIdentifier"),
            controllerName = element.getFirstElementTextOrNull("ControllerName"),
            controlDate = element.getFirstElementTextOrNull("ControlDate")?.let { parseDate(it) },
            buyerReferenceIdentifier = element.getFirstElementTextOrNull("BuyerReferenceIdentifier"),
            projectReferenceIdentifier = element.getFirstElementTextOrNull("ProjectReferenceIdentifier"),
            definitionDetails = element.getElements("DefinitionDetails").map { parseDefinitionDetails(it) }.takeIf { it.isNotEmpty() },
            invoiceFreeText = element.getElementsText("InvoiceFreeText").takeIf { it.isNotEmpty() },
            invoiceTotalVatExcludedAmount = parseBigDecimal(element.getFirstElementText("InvoiceTotalVatExcludedAmount")),
            invoiceTotalVatAmount = parseBigDecimal(element.getFirstElementText("InvoiceTotalVatAmount")),
            invoiceTotalVatIncludedAmount = parseBigDecimal(element.getFirstElementText("InvoiceTotalVatIncludedAmount")),
            invoiceTotalRoundoffAmount = element.getFirstElementTextOrNull("InvoiceTotalRoundoffAmount")?.let { parseBigDecimal(it) },
            creditLimitAmount = element.getFirstElementTextOrNull("CreditLimitAmount")?.let { parseBigDecimal(it) },
            operationLimitAmount = element.getFirstElementTextOrNull("OperationLimitAmount")?.let { parseBigDecimal(it) },
            monthlyAmount = element.getFirstElementTextOrNull("MonthlyAmount")?.let { parseBigDecimal(it) },
            shortProposedAccountIdentifier = element.getFirstElementTextOrNull("ShortProposedAccountIdentifier"),
            normalProposedAccountIdentifier = element.getFirstElementTextOrNull("NormalProposedAccountIdentifier"),
            proposedAccountText = element.getFirstElementTextOrNull("ProposedAccountText"),
            accountDimensionText = element.getFirstElementTextOrNull("AccountDimensionText"),
            sellerAccountText = element.getFirstElementTextOrNull("SellerAccountText"),
            vatPoint = element.getFirstElementTextOrNull("VatPoint")?.let { parseDate(it) },
            vatSpecificationDetails = element.getElements("VatSpecificationDetails").map { parseVatSpecificationDetails(it) }.takeIf { it.isNotEmpty() },
            invoiceTotalVatAccountingAmount = element.getFirstElementTextOrNull("InvoiceTotalVatAccountingAmount")?.let { parseBigDecimal(it) },
            paymentTermsDetails = element.getFirstElementOrNull("PaymentTermsDetails")?.let { parsePaymentTermsDetails(it) },
            discountDetails = element.getElements("DiscountDetails").map { parseDiscountDetails(it) }.takeIf { it.isNotEmpty() },
            rowsTotalVatExcludedAmount = element.getFirstElementTextOrNull("RowsTotalVatExcludedAmount")?.let { parseBigDecimal(it) },
            totalWeightGross = element.getFirstElementTextOrNull("TotalWeightGross")?.let { parseBigDecimal(it) },
            waybillIdentifier = element.getFirstElementTextOrNull("WaybillIdentifier"),
            waybillTypeCode = element.getFirstElementTextOrNull("WaybillTypeCode"),
            clearanceIdentifier = element.getFirstElementTextOrNull("ClearanceIdentifier"),
            deliveryNoteIdentifier = element.getFirstElementTextOrNull("DeliveryNoteIdentifier"),
            deliveryPeriodDetails = element.getFirstElementOrNull("DeliveryPeriodDetails")?.let { parseDeliveryPeriodDetails(it) },
            modeOfTransportIdentifier = element.getFirstElementTextOrNull("ModeOfTransportIdentifier"),
            carrierName = element.getFirstElementTextOrNull("CarrierName"),
            containerIdentifier = element.getFirstElementTextOrNull("ContainerIdentifier"),
            shipName = element.getFirstElementTextOrNull("ShipName"),
            transportInformationDate = element.getFirstElementTextOrNull("TransportInformationDate")?.let { parseDate(it) },
            countryOfOrigin = element.getFirstElementTextOrNull("CountryOfOrigin"),
            countryOfDestinationName = element.getFirstElementTextOrNull("CountryOfDestinationName"),
            placeOfDischarge = element.getFirstElementTextOrNull("PlaceOfDischarge"),
            finalDestinationName = element.getFirstElementTextOrNull("FinalDestinationName"),
            manufacturerArticleIdentifier = element.getFirstElementTextOrNull("ManufacturerArticleIdentifier"),
            manufacturerIdentifier = element.getFirstElementTextOrNull("ManufacturerIdentifier"),
            manufacturerName = element.getFirstElementTextOrNull("ManufacturerName"),
            manufacturerCountryCode = element.getFirstElementTextOrNull("ManufacturerCountryCode"),
            manufacturerCountryName = element.getFirstElementTextOrNull("ManufacturerCountryName"),
            manufacturerOrderIdentifier = element.getFirstElementTextOrNull("ManufacturerOrderIdentifier"),
            packageDetails = element.getFirstElementOrNull("PackageDetails")?.let { parsePackageDetails(it) }
        )
    }

    private fun parseDefinitionDetails(element: Element): DefinitionDetails {
        return DefinitionDetails(
            definitionHeaderText = element.getFirstElementText("DefinitionHeaderText"),
            definitionValue = element.getFirstElementText("DefinitionValue")
        )
    }

    private fun parseDeliveryPeriodDetails(element: Element): DeliveryPeriodDetails {
        return DeliveryPeriodDetails(
            startDate = element.getFirstElementTextOrNull("StartDate")?.let { parseDate(it) },
            endDate = element.getFirstElementTextOrNull("EndDate")?.let { parseDate(it) }
        )
    }

    private fun parsePackageDetails(element: Element): PackageDetails {
        return PackageDetails(
            packageLength = element.getFirstElementTextOrNull("PackageLength")?.let { parseBigDecimal(it) },
            packageWidth = element.getFirstElementTextOrNull("PackageWidth")?.let { parseBigDecimal(it) },
            packageHeight = element.getFirstElementTextOrNull("PackageHeight")?.let { parseBigDecimal(it) },
            packageNetWeight = element.getFirstElementTextOrNull("PackageNetWeight")?.let { parseBigDecimal(it) },
            packageGrossWeight = element.getFirstElementTextOrNull("PackageGrossWeight")?.let { parseBigDecimal(it) },
            packageVolume = element.getFirstElementTextOrNull("PackageVolume")?.let { parseBigDecimal(it) }
        )
    }

    private fun parseBuyerPartyDetails(element: Element): BuyerPartyDetails {
        return BuyerPartyDetails(
            buyerPartyIdentifier = element.getFirstElementText("BuyerPartyIdentifier"),
            buyerPartyIdentifierUrlText = element.getFirstElementTextOrNull("BuyerPartyIdentifierUrlText"),
            buyerOrganisationName = element.getElementsText("BuyerOrganisationName"),
            buyerOrganisationTradingName = element.getFirstElementTextOrNull("BuyerOrganisationTradingName"),
            buyerOrganisationDepartment = element.getElementsText("BuyerOrganisationDepartment").takeIf { it.isNotEmpty() },
            buyerCode = element.getFirstElementTextOrNull("BuyerCode"),
            buyerPostalAddressDetails = element.getFirstElementOrNull("BuyerPostalAddressDetails")?.let { parseBuyerPostalAddressDetails(it) }
        )
    }

    private fun parseBuyerPostalAddressDetails(element: Element): BuyerPostalAddressDetails {
        return BuyerPostalAddressDetails(
            buyerStreetName = element.getElementsText("BuyerStreetName").takeIf { it.isNotEmpty() },
            buyerTownName = element.getFirstElementTextOrNull("BuyerTownName"),
            buyerPostCodeIdentifier = element.getFirstElementTextOrNull("BuyerPostCodeIdentifier"),
            buyerCountrySubdivision = element.getFirstElementTextOrNull("BuyerCountrySubdivision"),
            countryCode = element.getFirstElementTextOrNull("CountryCode"),
            countryName = element.getFirstElementTextOrNull("CountryName"),
            buyerPostOfficeBoxIdentifier = element.getFirstElementTextOrNull("BuyerPostOfficeBoxIdentifier")
        )
    }

    private fun parseBuyerCommunicationDetails(element: Element): BuyerCommunicationDetails {
        return BuyerCommunicationDetails(
            buyerPhoneNumberIdentifier = element.getFirstElementTextOrNull("BuyerPhoneNumberIdentifier"),
            buyerEmailaddressIdentifier = element.getFirstElementTextOrNull("BuyerEmailaddressIdentifier")
        )
    }

    private fun parseBuyerInformationDetails(element: Element): BuyerInformationDetails {
        return BuyerInformationDetails(
            buyerVatIdentifier = element.getFirstElementTextOrNull("BuyerVatIdentifier"),
            buyerTaxRegistrationText = element.getFirstElementTextOrNull("BuyerTaxRegistrationText"),
            buyerOfficialPostalAddressDetails = element.getFirstElementOrNull("BuyerOfficialPostalAddressDetails")?.let { parseBuyerOfficialPostalAddressDetails(it) },
            buyerCommonTaxRegistrationText = element.getFirstElementTextOrNull("BuyerCommonTaxRegistrationText"),
            buyerOrganisationUnitNumber = element.getFirstElementTextOrNull("BuyerOrganisationUnitNumber"),
            buyerHomeStateIdentifier = element.getFirstElementTextOrNull("BuyerHomeStateIdentifier"),
            buyerVatRegistrationText = element.getFirstElementTextOrNull("BuyerVatRegistrationText"),
            buyerVatRegistrationDate = element.getFirstElementTextOrNull("BuyerVatRegistrationDate")?.let { parseDate(it) }
        )
    }

    private fun parseBuyerOfficialPostalAddressDetails(element: Element): BuyerOfficialPostalAddressDetails {
        return BuyerOfficialPostalAddressDetails(
            buyerOfficialStreetName = element.getElementsText("BuyerOfficialStreetName").takeIf { it.isNotEmpty() },
            buyerOfficialTownName = element.getFirstElementTextOrNull("BuyerOfficialTownName"),
            buyerOfficialPostCodeIdentifier = element.getFirstElementTextOrNull("BuyerOfficialPostCodeIdentifier"),
            buyerOfficialCountrySubdivision = element.getFirstElementTextOrNull("BuyerOfficialCountrySubdivision"),
            countryCode = element.getFirstElementTextOrNull("CountryCode"),
            countryName = element.getFirstElementTextOrNull("CountryName")
        )
    }

    private fun parseDeliveryDetails(element: Element): DeliveryDetails {
        return DeliveryDetails(
            deliveryDate = element.getFirstElementTextOrNull("DeliveryDate")?.let { parseDate(it) },
            deliveryPeriodDetails = element.getFirstElementOrNull("DeliveryPeriodDetails")?.let { parseDeliveryPeriodDetails(it) },
            shipmentPartyDetails = element.getFirstElementOrNull("ShipmentPartyDetails")?.let { parseShipmentPartyDetails(it) },
            deliveryMethodText = element.getFirstElementTextOrNull("DeliveryMethodText"),
            deliveryTermsText = element.getFirstElementTextOrNull("DeliveryTermsText"),
            deliveryTermsCode = element.getFirstElementTextOrNull("DeliveryTermsCode"),
            terminalAddressText = element.getFirstElementTextOrNull("TerminalAddressText"),
            waybillIdentifier = element.getFirstElementTextOrNull("WaybillIdentifier"),
            waybillTypeCode = element.getFirstElementTextOrNull("WaybillTypeCode"),
            clearanceIdentifier = element.getFirstElementTextOrNull("ClearanceIdentifier"),
            modeOfTransportIdentifier = element.getFirstElementTextOrNull("ModeOfTransportIdentifier"),
            carrierName = element.getFirstElementTextOrNull("CarrierName"),
            transportInformationDate = element.getFirstElementTextOrNull("TransportInformationDate")?.let { parseDate(it) },
            countryOfOrigin = element.getFirstElementTextOrNull("CountryOfOrigin"),
            countryOfDestinationName = element.getFirstElementTextOrNull("CountryOfDestinationName"),
            placeOfDischarge = element.getFirstElementTextOrNull("PlaceOfDischarge"),
            finalDestinationName = element.getFirstElementTextOrNull("FinalDestinationName"),
            manufacturerIdentifier = element.getFirstElementTextOrNull("ManufacturerIdentifier"),
            manufacturerName = element.getFirstElementTextOrNull("ManufacturerName"),
            manufacturerCountryCode = element.getFirstElementTextOrNull("ManufacturerCountryCode"),
            manufacturerCountryName = element.getFirstElementTextOrNull("ManufacturerCountryName")
        )
    }

    private fun parseShipmentPartyDetails(element: Element): ShipmentPartyDetails {
        return ShipmentPartyDetails(
            shipmentPartyIdentifier = element.getFirstElementTextOrNull("ShipmentPartyIdentifier"),
            shipmentPartyIdentifierUrlText = element.getFirstElementTextOrNull("ShipmentPartyIdentifierUrlText"),
            shipmentOrganisationName = element.getElementsText("ShipmentOrganisationName").takeIf { it.isNotEmpty() },
            shipmentOrganisationDepartment = element.getElementsText("ShipmentOrganisationDepartment").takeIf { it.isNotEmpty() },
            shipmentCode = element.getFirstElementTextOrNull("ShipmentCode"),
            shipmentSiteCode = element.getFirstElementTextOrNull("ShipmentSiteCode"),
            shipmentPostalAddressDetails = element.getFirstElementOrNull("ShipmentPostalAddressDetails")?.let { parseShipmentPostalAddressDetails(it) }
        )
    }

    private fun parseShipmentPostalAddressDetails(element: Element): ShipmentPostalAddressDetails {
        return ShipmentPostalAddressDetails(
            shipmentStreetName = element.getElementsText("ShipmentStreetName").takeIf { it.isNotEmpty() },
            shipmentTownName = element.getFirstElementTextOrNull("ShipmentTownName"),
            shipmentPostCodeIdentifier = element.getFirstElementTextOrNull("ShipmentPostCodeIdentifier"),
            shipmentCountrySubdivision = element.getFirstElementTextOrNull("ShipmentCountrySubdivision"),
            countryCode = element.getFirstElementTextOrNull("CountryCode"),
            countryName = element.getFirstElementTextOrNull("CountryName")
        )
    }

    private fun parseDeliveryPartyDetails(element: Element): DeliveryPartyDetails {
        return DeliveryPartyDetails(
            deliveryPartyIdentifier = element.getFirstElementText("DeliveryPartyIdentifier"),
            deliveryPartyIdentifierUrlText = element.getFirstElementTextOrNull("DeliveryPartyIdentifierUrlText"),
            deliveryOrganisationName = element.getElementsText("DeliveryOrganisationName"),
            deliveryOrganisationTradingName = element.getFirstElementTextOrNull("DeliveryOrganisationTradingName"),
            deliveryOrganisationDepartment = element.getElementsText("DeliveryOrganisationDepartment").takeIf { it.isNotEmpty() },
            deliveryCode = element.getFirstElementTextOrNull("DeliveryCode"),
            deliveryPostalAddressDetails = element.getFirstElementOrNull("DeliveryPostalAddressDetails")?.let { parseDeliveryPostalAddressDetails(it) }
        )
    }

    private fun parseDeliveryPostalAddressDetails(element: Element): DeliveryPostalAddressDetails {
        return DeliveryPostalAddressDetails(
            deliveryStreetName = element.getElementsText("DeliveryStreetName").takeIf { it.isNotEmpty() },
            deliveryTownName = element.getFirstElementTextOrNull("DeliveryTownName"),
            deliveryPostCodeIdentifier = element.getFirstElementTextOrNull("DeliveryPostCodeIdentifier"),
            deliveryCountrySubdivision = element.getFirstElementTextOrNull("DeliveryCountrySubdivision"),
            countryCode = element.getFirstElementTextOrNull("CountryCode"),
            countryName = element.getFirstElementTextOrNull("CountryName"),
            deliveryPostOfficeBoxIdentifier = element.getFirstElementTextOrNull("DeliveryPostOfficeBoxIdentifier")
        )
    }

    private fun parseInvoiceRecipientDetails(element: Element): InvoiceRecipientDetails {
        return InvoiceRecipientDetails(
            invoiceRecipientPartyIdentifier = element.getFirstElementText("InvoiceRecipientPartyIdentifier"),
            invoiceRecipientOrganisationName = element.getElementsText("InvoiceRecipientOrganisationName"),
            invoiceRecipientOrganisationTradingName = element.getFirstElementTextOrNull("InvoiceRecipientOrganisationTradingName"),
            invoiceRecipientDepartment = element.getElementsText("InvoiceRecipientDepartment").takeIf { it.isNotEmpty() },
            invoiceRecipientCode = element.getFirstElementTextOrNull("InvoiceRecipientCode"),
            invoiceRecipientPostalAddressDetails = element.getFirstElementOrNull("InvoiceRecipientPostalAddressDetails")?.let { parseInvoiceRecipientPostalAddressDetails(it) }
        )
    }

    private fun parseInvoiceRecipientPostalAddressDetails(element: Element): InvoiceRecipientPostalAddressDetails {
        return InvoiceRecipientPostalAddressDetails(
            invoiceRecipientStreetName = element.getElementsText("InvoiceRecipientStreetName").takeIf { it.isNotEmpty() },
            invoiceRecipientTownName = element.getFirstElementTextOrNull("InvoiceRecipientTownName"),
            invoiceRecipientPostCodeIdentifier = element.getFirstElementTextOrNull("InvoiceRecipientPostCodeIdentifier"),
            invoiceRecipientCountrySubdivision = element.getFirstElementTextOrNull("InvoiceRecipientCountrySubdivision"),
            countryCode = element.getFirstElementTextOrNull("CountryCode"),
            countryName = element.getFirstElementTextOrNull("CountryName"),
            invoiceRecipientPostOfficeBoxIdentifier = element.getFirstElementTextOrNull("InvoiceRecipientPostOfficeBoxIdentifier")
        )
    }

    private fun parseInvoiceRecipientCommunicationDetails(element: Element): InvoiceRecipientCommunicationDetails {
        return InvoiceRecipientCommunicationDetails(
            invoiceRecipientPhoneNumberIdentifier = element.getFirstElementTextOrNull("InvoiceRecipientPhoneNumberIdentifier"),
            invoiceRecipientEmailaddressIdentifier = element.getFirstElementTextOrNull("InvoiceRecipientEmailaddressIdentifier")
        )
    }

    private fun parseInvoiceRow(element: Element): InvoiceRow {
        return InvoiceRow(
            articleIdentifier = element.getFirstElementTextOrNull("ArticleIdentifier"),
            articleGroupIdentifier = element.getFirstElementTextOrNull("ArticleGroupIdentifier"),
            articleName = element.getFirstElementTextOrNull("ArticleName"),
            articleDescription = element.getElementsText("ArticleDescription").takeIf { it.isNotEmpty() },
            articleInfoUrlText = element.getFirstElementTextOrNull("ArticleInfoUrlText"),
            buyerArticleIdentifier = element.getFirstElementTextOrNull("BuyerArticleIdentifier"),
            eanCode = element.getFirstElementTextOrNull("EanCode"),
            registrationNumberIdentifier = element.getFirstElementTextOrNull("RegistrationNumberIdentifier"),
            serialNumberIdentifier = element.getFirstElementTextOrNull("SerialNumberIdentifier"),
            rowIdentifier = element.getFirstElementTextOrNull("RowIdentifier"),
            rowIdentifierUrlText = element.getFirstElementTextOrNull("RowIdentifierUrlText"),
            rowIdentifierDate = element.getFirstElementTextOrNull("RowIdentifierDate")?.let { parseDate(it) },
            rowOrdererName = element.getFirstElementTextOrNull("RowOrdererName"),
            rowSalesPersonName = element.getFirstElementTextOrNull("RowSalesPersonName"),
            rowOrderConfirmationIdentifier = element.getFirstElementTextOrNull("RowOrderConfirmationIdentifier"),
            rowOrderConfirmationDate = element.getFirstElementTextOrNull("RowOrderConfirmationDate")?.let { parseDate(it) },
            originalInvoiceNumber = element.getFirstElementTextOrNull("OriginalInvoiceNumber"),
            rowActionCode = element.getFirstElementTextOrNull("RowActionCode"),
            rowDefinitionDetails = element.getElements("RowDefinitionDetails").map { parseRowDefinitionDetails(it) }.takeIf { it.isNotEmpty() },
            offeredQuantity = element.getFirstElementTextOrNull("OfferedQuantity")?.let { parseBigDecimal(it) },
            deliveredQuantity = parseBigDecimal(element.getFirstElementText("DeliveredQuantity")),
            orderedQuantity = element.getFirstElementTextOrNull("OrderedQuantity")?.let { parseBigDecimal(it) },
            confirmedQuantity = element.getFirstElementTextOrNull("ConfirmedQuantity")?.let { parseBigDecimal(it) },
            postDeliveredQuantity = element.getFirstElementTextOrNull("PostDeliveredQuantity")?.let { parseBigDecimal(it) },
            invoicedQuantity = element.getFirstElementTextOrNull("InvoicedQuantity")?.let { parseBigDecimal(it) },
            creditRequestedQuantity = element.getFirstElementTextOrNull("CreditRequestedQuantity")?.let { parseBigDecimal(it) },
            returnedQuantity = element.getFirstElementTextOrNull("ReturnedQuantity")?.let { parseBigDecimal(it) },
            startDate = element.getFirstElementTextOrNull("StartDate")?.let { parseDate(it) },
            endDate = element.getFirstElementTextOrNull("EndDate")?.let { parseDate(it) },
            unitPriceAmount = parseBigDecimal(element.getFirstElementText("UnitPriceAmount")),
            unitPriceDiscountAmount = element.getFirstElementTextOrNull("UnitPriceDiscountAmount")?.let { parseBigDecimal(it) },
            unitPriceNetAmount = element.getFirstElementTextOrNull("UnitPriceNetAmount")?.let { parseBigDecimal(it) },
            unitPriceVatIncludedAmount = element.getFirstElementTextOrNull("UnitPriceVatIncludedAmount")?.let { parseBigDecimal(it) },
            unitPriceBaseQuantity = element.getFirstElementTextOrNull("UnitPriceBaseQuantity")?.let { parseBigDecimal(it) },
            rowIdentifierText = element.getFirstElementTextOrNull("RowIdentifierText"),
            rowPositionIdentifier = element.getFirstElementTextOrNull("RowPositionIdentifier"),
            rowDeliveryDate = element.getFirstElementTextOrNull("RowDeliveryDate")?.let { parseDate(it) },
            rowDeliveryPeriodDetails = element.getFirstElementOrNull("RowDeliveryPeriodDetails")?.let { parseDeliveryPeriodDetails(it) },
            originalRowPrice = element.getFirstElementTextOrNull("OriginalRowPrice")?.let { parseBigDecimal(it) },
            rowFreeText = element.getElementsText("RowFreeText").takeIf { it.isNotEmpty() },
            rowUsedQuantity = element.getFirstElementTextOrNull("RowUsedQuantity")?.let { parseBigDecimal(it) },
            rowPreviousMeterReadingDate = element.getFirstElementTextOrNull("RowPreviousMeterReadingDate")?.let { parseDate(it) },
            rowLatestMeterReadingDate = element.getFirstElementTextOrNull("RowLatestMeterReadingDate")?.let { parseDate(it) },
            rowCalculatedQuantity = element.getFirstElementTextOrNull("RowCalculatedQuantity")?.let { parseBigDecimal(it) },
            rowAveragePriceAmount = element.getFirstElementTextOrNull("RowAveragePriceAmount")?.let { parseBigDecimal(it) },
            rowDiscountPercent = element.getFirstElementTextOrNull("RowDiscountPercent")?.let { parseBigDecimal(it) },
            rowDiscountAmount = element.getFirstElementTextOrNull("RowDiscountAmount")?.let { parseBigDecimal(it) },
            rowDiscountBaseAmount = element.getFirstElementTextOrNull("RowDiscountBaseAmount")?.let { parseBigDecimal(it) },
            rowDiscountTypeCode = element.getFirstElementTextOrNull("RowDiscountTypeCode"),
            rowDiscountTypeText = element.getFirstElementTextOrNull("RowDiscountTypeText"),
            rowProgressiveDiscountDetails = element.getElements("RowProgressiveDiscountDetails").map { parseRowProgressiveDiscountDetails(it) }.takeIf { it.isNotEmpty() },
            rowChargeDetails = element.getElements("RowChargeDetails").map { parseRowChargeDetails(it) }.takeIf { it.isNotEmpty() },
            rowVatRatePercent = parseBigDecimal(element.getFirstElementText("RowVatRatePercent")),
            rowVatCode = element.getFirstElementTextOrNull("RowVatCode"),
            rowVatAmount = parseBigDecimal(element.getFirstElementText("RowVatAmount")),
            rowVatExcludedAmount = parseBigDecimal(element.getFirstElementText("RowVatExcludedAmount")),
            rowAmount = parseBigDecimal(element.getFirstElementText("RowAmount")),
            rowTransactionDetails = element.getFirstElementOrNull("RowTransactionDetails")?.let { parseRowTransactionDetails(it) },
            rowShortProposedAccountIdentifier = element.getFirstElementTextOrNull("RowShortProposedAccountIdentifier"),
            rowNormalProposedAccountIdentifier = element.getFirstElementTextOrNull("RowNormalProposedAccountIdentifier"),
            rowProposedAccountText = element.getFirstElementTextOrNull("RowProposedAccountText"),
            rowAccountDimensionText = element.getFirstElementTextOrNull("RowAccountDimensionText"),
            rowSellerAccountText = element.getFirstElementTextOrNull("RowSellerAccountText"),
            sellerReferenceIdentifier = element.getFirstElementTextOrNull("SellerReferenceIdentifier"),
            buyerReferenceIdentifier = element.getFirstElementTextOrNull("BuyerReferenceIdentifier"),
            projectReferenceIdentifier = element.getFirstElementTextOrNull("ProjectReferenceIdentifier"),
            overDuePaymentDetails = element.getFirstElementOrNull("OverDuePaymentDetails")?.let { parseOverDuePaymentDetails(it) },
            rowAgreementDetails = element.getFirstElementOrNull("RowAgreementDetails")?.let { parseRowAgreementDetails(it) },
            rowDeliveryDetails = element.getFirstElementOrNull("RowDeliveryDetails")?.let { parseRowDeliveryDetails(it) },
            subInvoiceRows = element.getElements("SubInvoiceRow").map { parseSubInvoiceRow(it) }.takeIf { it.isNotEmpty() }
        )
    }

    private fun parseRowDefinitionDetails(element: Element): RowDefinitionDetails {
        return RowDefinitionDetails(
            definitionHeaderText = element.getFirstElementText("DefinitionHeaderText"),
            definitionValue = element.getFirstElementText("DefinitionValue")
        )
    }

    private fun parseRowProgressiveDiscountDetails(element: Element): RowProgressiveDiscountDetails {
        return RowProgressiveDiscountDetails(
            progressiveDiscountBase = element.getFirstElementTextOrNull("ProgressiveDiscountBase")?.let { parseBigDecimal(it) },
            progressiveDiscountPercent = element.getFirstElementTextOrNull("ProgressiveDiscountPercent")?.let { parseBigDecimal(it) },
            progressiveDiscountAmount = element.getFirstElementTextOrNull("ProgressiveDiscountAmount")?.let { parseBigDecimal(it) }
        )
    }

    private fun parseRowChargeDetails(element: Element): RowChargeDetails {
        return RowChargeDetails(
            chargeTypeCode = element.getFirstElementTextOrNull("ChargeTypeCode"),
            chargeTypeText = element.getFirstElementTextOrNull("ChargeTypeText"),
            chargeBaseAmount = element.getFirstElementTextOrNull("ChargeBaseAmount")?.let { parseBigDecimal(it) },
            chargePercent = element.getFirstElementTextOrNull("ChargePercent")?.let { parseBigDecimal(it) },
            chargeAmount = element.getFirstElementTextOrNull("ChargeAmount")?.let { parseBigDecimal(it) },
            chargeVatRatePercent = element.getFirstElementTextOrNull("ChargeVatRatePercent")?.let { parseBigDecimal(it) },
            chargeVatAmount = element.getFirstElementTextOrNull("ChargeVatAmount")?.let { parseBigDecimal(it) }
        )
    }

    private fun parseRowTransactionDetails(element: Element): RowTransactionDetails {
        return RowTransactionDetails(
            rowTransactionDate = element.getFirstElementTextOrNull("RowTransactionDate")?.let { parseDate(it) },
            rowTransactionAmount = element.getFirstElementTextOrNull("RowTransactionAmount")?.let { parseBigDecimal(it) },
            rowTransactionVatAmount = element.getFirstElementTextOrNull("RowTransactionVatAmount")?.let { parseBigDecimal(it) }
        )
    }

    private fun parseOverDuePaymentDetails(element: Element): OverDuePaymentDetails {
        return OverDuePaymentDetails(
            originalInvoiceNumber = element.getFirstElementTextOrNull("OriginalInvoiceNumber"),
            originalInvoiceDate = element.getFirstElementTextOrNull("OriginalInvoiceDate")?.let { parseDate(it) },
            originalDueDate = element.getFirstElementTextOrNull("OriginalDueDate")?.let { parseDate(it) },
            originalInvoiceTotalAmount = element.getFirstElementTextOrNull("OriginalInvoiceTotalAmount")?.let { parseBigDecimal(it) },
            originalEpiRemittanceInfoIdentifier = element.getFirstElementTextOrNull("OriginalEpiRemittanceInfoIdentifier"),
            originalEpiPaymentInstructionIdentifier = element.getFirstElementTextOrNull("OriginalEpiPaymentInstructionIdentifier"),
            paidAmount = element.getFirstElementTextOrNull("PaidAmount")?.let { parseBigDecimal(it) },
            paidVatExcludedAmount = element.getFirstElementTextOrNull("PaidVatExcludedAmount")?.let { parseBigDecimal(it) },
            unPaidAmount = element.getFirstElementTextOrNull("UnPaidAmount")?.let { parseBigDecimal(it) },
            unPaidVatExcludedAmount = element.getFirstElementTextOrNull("UnPaidVatExcludedAmount")?.let { parseBigDecimal(it) },
            interestRate = element.getFirstElementTextOrNull("InterestRate")?.let { parseBigDecimal(it) },
            interestPeriodStartDate = element.getFirstElementTextOrNull("InterestPeriodStartDate")?.let { parseDate(it) },
            interestPeriodEndDate = element.getFirstElementTextOrNull("InterestPeriodEndDate")?.let { parseDate(it) },
            interestDays = element.getFirstElementTextOrNull("InterestDays")?.toInt(),
            interestChargePeriodText = element.getFirstElementTextOrNull("InterestChargePeriodText"),
            interestChargeAmount = element.getFirstElementTextOrNull("InterestChargeAmount")?.let { parseBigDecimal(it) },
            interestChargeVatAmount = element.getFirstElementTextOrNull("InterestChargeVatAmount")?.let { parseBigDecimal(it) }
        )
    }

    private fun parseRowAgreementDetails(element: Element): RowAgreementDetails {
        return RowAgreementDetails(
            rowAgreementIdentifier = element.getFirstElementTextOrNull("RowAgreementIdentifier"),
            rowAgreementDate = element.getFirstElementTextOrNull("RowAgreementDate")?.let { parseDate(it) },
            rowAgreementType = element.getFirstElementTextOrNull("RowAgreementType"),
            rowAgreementTypeCode = element.getFirstElementTextOrNull("RowAgreementTypeCode")
        )
    }

    private fun parseRowDeliveryDetails(element: Element): RowDeliveryDetails {
        return RowDeliveryDetails(
            rowDeliveryDate = element.getFirstElementTextOrNull("RowDeliveryDate")?.let { parseDate(it) },
            rowDeliveryPeriodDetails = element.getFirstElementOrNull("RowDeliveryPeriodDetails")?.let { parseDeliveryPeriodDetails(it) },
            rowTerminalAddressText = element.getFirstElementTextOrNull("RowTerminalAddressText"),
            rowWaybillIdentifier = element.getFirstElementTextOrNull("RowWaybillIdentifier"),
            rowWaybillTypeCode = element.getFirstElementTextOrNull("RowWaybillTypeCode"),
            rowClearanceIdentifier = element.getFirstElementTextOrNull("RowClearanceIdentifier"),
            rowDeliveryNoteIdentifier = element.getFirstElementTextOrNull("RowDeliveryNoteIdentifier"),
            rowPackageDetails = element.getFirstElementOrNull("RowPackageDetails")?.let { parsePackageDetails(it) }
        )
    }

    private fun parseSubInvoiceRow(element: Element): SubInvoiceRow {
        return SubInvoiceRow(
            subArticleIdentifier = element.getFirstElementTextOrNull("SubArticleIdentifier"),
            subArticleName = element.getFirstElementTextOrNull("SubArticleName"),
            subArticleDescription = element.getElementsText("SubArticleDescription").takeIf { it.isNotEmpty() },
            subEanCode = element.getFirstElementTextOrNull("SubEanCode"),
            subQuantity = element.getFirstElementTextOrNull("SubQuantity")?.let { parseBigDecimal(it) },
            subUnitCode = element.getFirstElementTextOrNull("SubUnitCode"),
            subUnitPriceAmount = element.getFirstElementTextOrNull("SubUnitPriceAmount")?.let { parseBigDecimal(it) },
            subUnitPriceVatIncludedAmount = element.getFirstElementTextOrNull("SubUnitPriceVatIncludedAmount")?.let { parseBigDecimal(it) },
            subUnitPriceBaseQuantity = element.getFirstElementTextOrNull("SubUnitPriceBaseQuantity")?.let { parseBigDecimal(it) },
            subRowPositionIdentifier = element.getFirstElementTextOrNull("SubRowPositionIdentifier"),
            subRowDefinitionDetails = element.getElements("SubRowDefinitionDetails").map { parseRowDefinitionDetails(it) }.takeIf { it.isNotEmpty() },
            subFreeText = element.getElementsText("SubFreeText").takeIf { it.isNotEmpty() },
            subVatRatePercent = element.getFirstElementTextOrNull("SubVatRatePercent")?.let { parseBigDecimal(it) },
            subVatCode = element.getFirstElementTextOrNull("SubVatCode"),
            subVatAmount = element.getFirstElementTextOrNull("SubVatAmount")?.let { parseBigDecimal(it) },
            subVatExcludedAmount = element.getFirstElementTextOrNull("SubVatExcludedAmount")?.let { parseBigDecimal(it) },
            subAmount = element.getFirstElementTextOrNull("SubAmount")?.let { parseBigDecimal(it) },
            subDiscountPercent = element.getFirstElementTextOrNull("SubDiscountPercent")?.let { parseBigDecimal(it) },
            subDiscountAmount = element.getFirstElementTextOrNull("SubDiscountAmount")?.let { parseBigDecimal(it) }
        )
    }

    private fun parseEpiDetails(element: Element): EpiDetails {
        return EpiDetails(
            epiIdentificationDetails = element.getFirstElement("EpiIdentificationDetails").let { ident ->
                EpiIdentificationDetails(
                    epiDate = parseDate(ident.getFirstElementText("EpiDate")),
                    epiReference = ident.getFirstElementText("EpiReference"),
                    epiUrl = ident.getFirstElementTextOrNull("EpiUrl")
                )
            },
            epiPartyDetails = element.getFirstElement("EpiPartyDetails").let { party ->
                EpiPartyDetails(
                    epiBfiPartyDetails = party.getFirstElement("EpiBfiPartyDetails").let { bfi ->
                        EpiBfiPartyDetails(
                            epiBfiIdentifier = bfi.getFirstElementText("EpiBfiIdentifier"),
                            epiBfiIdentifierType = bfi.getFirstElementTextOrNull("EpiBfiIdentifierType")
                        )
                    },
                    epiBeneficiaryPartyDetails = party.getFirstElement("EpiBeneficiaryPartyDetails").let { beneficiary ->
                        EpiBeneficiaryPartyDetails(
                            epiNameAddressDetails = beneficiary.getFirstElementText("EpiNameAddressDetails"),
                            epiBei = beneficiary.getFirstElementTextOrNull("EpiBei"),
                            epiAccountID = beneficiary.getFirstElement("EpiAccountID").let { account ->
                                EpiAccountID(
                                    value = account.textContent,
                                    identificationSchemeName = account.getAttribute("IdentificationSchemeName")
                                )
                            }
                        )
                    }
                )
            },
            epiPaymentInstructionDetails = element.getFirstElement("EpiPaymentInstructionDetails").let { payment ->
                EpiPaymentInstructionDetails(
                    epiRemittanceInfoIdentifier = payment.getFirstElementText("EpiRemittanceInfoIdentifier"),
                    epiInstructedAmount = parseBigDecimal(payment.getFirstElementText("EpiInstructedAmount")),
                    epiCharge = payment.getFirstElement("EpiCharge").getAttribute("ChargeOption"),
                    epiDateOptionDate = parseDate(payment.getFirstElementText("EpiDateOptionDate")),
                    epiPaymentMeansText = payment.getFirstElementTextOrNull("EpiPaymentMeansText"),
                    epiPaymentMeansCode = payment.getFirstElementTextOrNull("EpiPaymentMeansCode")
                )
            }
        )
    }

    private fun parseVatSpecificationDetails(element: Element): VatSpecificationDetails {
        return VatSpecificationDetails(
            vatBaseAmount = parseBigDecimal(element.getFirstElementText("VatBaseAmount")),
            vatRatePercent = parseBigDecimal(element.getFirstElementText("VatRatePercent")),
            vatRateAmount = parseBigDecimal(element.getFirstElementText("VatRateAmount")),
            vatCode = element.getFirstElementTextOrNull("VatCode"),
            vatFreeText = element.getFirstElementTextOrNull("VatFreeText"),
            vatFreeTextSubjectCode = element.getFirstElementTextOrNull("VatFreeTextSubjectCode")
        )
    }

    private fun parsePaymentTermsDetails(element: Element): PaymentTermsDetails {
        return PaymentTermsDetails(
            paymentTermsFreeText = element.getFirstElementTextOrNull("PaymentTermsFreeText"),
            invoiceDueDate = element.getFirstElementTextOrNull("InvoiceDueDate")?.let { parseDate(it) },
            cashDiscountDate = element.getFirstElementTextOrNull("CashDiscountDate")?.let { parseDate(it) },
            cashDiscountBaseAmount = element.getFirstElementTextOrNull("CashDiscountBaseAmount")?.let { parseBigDecimal(it) },
            cashDiscountPercent = element.getFirstElementTextOrNull("CashDiscountPercent")?.let { parseBigDecimal(it) },
            cashDiscountAmount = element.getFirstElementTextOrNull("CashDiscountAmount")?.let { parseBigDecimal(it) },
            cashDiscountVatDetails = element.getElements("CashDiscountVatDetails").map { parseCashDiscountVatDetails(it) }.takeIf { it.isNotEmpty() },
            paymentOverDueFineDetails = element.getFirstElementOrNull("PaymentOverDueFineDetails")?.let { parsePaymentOverDueFineDetails(it) }
        )
    }

    private fun parseCashDiscountVatDetails(element: Element): CashDiscountVatDetails {
        return CashDiscountVatDetails(
            cashDiscountVatPercent = element.getFirstElementTextOrNull("CashDiscountVatPercent")?.let { parseBigDecimal(it) },
            cashDiscountVatAmount = element.getFirstElementTextOrNull("CashDiscountVatAmount")?.let { parseBigDecimal(it) }
        )
    }

    private fun parsePaymentOverDueFineDetails(element: Element): PaymentOverDueFineDetails {
        return PaymentOverDueFineDetails(
            paymentOverDueFineFreeText = element.getFirstElementTextOrNull("PaymentOverDueFineFreeText"),
            paymentOverDueFinePercent = element.getFirstElementTextOrNull("PaymentOverDueFinePercent")?.let { parseBigDecimal(it) }
        )
    }

    private fun parseDiscountDetails(element: Element): DiscountDetails {
        return DiscountDetails(
            freeText = element.getFirstElementTextOrNull("FreeText"),
            amount = element.getFirstElementTextOrNull("Amount")?.let { parseBigDecimal(it) },
            baseAmount = element.getFirstElementTextOrNull("BaseAmount")?.let { parseBigDecimal(it) },
            percent = element.getFirstElementTextOrNull("Percent")?.let { parseBigDecimal(it) },
            vatDetails = element.getElements("DiscountVatDetails").map { parseDiscountVatDetails(it) }.takeIf { it.isNotEmpty() }
        )
    }

    private fun parseDiscountVatDetails(element: Element): DiscountVatDetails {
        return DiscountVatDetails(
            discountVatPercent = element.getFirstElementTextOrNull("DiscountVatPercent")?.let { parseBigDecimal(it) },
            discountVatAmount = element.getFirstElementTextOrNull("DiscountVatAmount")?.let { parseBigDecimal(it) }
        )
    }

    private fun parseAttachmentMessageDetails(element: Element): AttachmentMessageDetails {
        return AttachmentMessageDetails(
            attachmentMessageIdentifier = element.getFirstElementTextOrNull("AttachmentMessageIdentifier"),
            attachmentMessageHeaderText = element.getFirstElementTextOrNull("AttachmentMessageHeaderText"),
            attachmentMessageSubjectText = element.getFirstElementTextOrNull("AttachmentMessageSubjectText"),
            attachmentMessageFreeText = element.getElementsText("AttachmentMessageFreeText").takeIf { it.isNotEmpty() },
            attachmentMessageFilename = element.getFirstElementText("AttachmentMessageFilename"),
            attachmentMessageCode = element.getFirstElementTextOrNull("AttachmentMessageCode"),
            attachmentMessageDescription = element.getFirstElementTextOrNull("AttachmentMessageDescription"),
            attachmentMessageCharacterSet = element.getFirstElementTextOrNull("AttachmentMessageCharacterSet"),
            attachmentMessageAuthenticator = element.getFirstElementTextOrNull("AttachmentMessageAuthenticator"),
            attachmentMessageProposedFilename = element.getFirstElementTextOrNull("AttachmentMessageProposedFilename"),
            attachmentMessageVersionIdentifier = element.getFirstElementTextOrNull("AttachmentMessageVersionIdentifier"),
            attachmentMessageDate = element.getFirstElementTextOrNull("AttachmentMessageDate")?.let { parseDate(it) }
        )
    }

    private fun parseDate(text: String): LocalDate {
        return LocalDate.parse(text, dateFormatter)
    }

    private fun parseBigDecimal(text: String): BigDecimal {
        return BigDecimal(text)
    }

    // Extension functions for easier XML navigation
    private fun Element.getFirstElement(name: String): Element {
        return getElementsByTagName(name).item(0) as Element
    }

    private fun Element.getFirstElementOrNull(name: String): Element? {
        val nodeList = getElementsByTagName(name)
        return if (nodeList.length > 0) nodeList.item(0) as Element else null
    }

    private fun Element.getFirstElementText(name: String): String {
        return getFirstElement(name).textContent
    }

    private fun Element.getFirstElementTextOrNull(name: String): String? {
        return getFirstElementOrNull(name)?.textContent
    }

    private fun Element.getElements(name: String): List<Element> {
        val nodeList = getElementsByTagName(name)
        val result = mutableListOf<Element>()
        for (i in 0 until nodeList.length) {
            val node = nodeList.item(i)
            if (node.nodeType == Node.ELEMENT_NODE && node.parentNode == this) {
                result.add(node as Element)
            }
        }
        return result
    }

    private fun Element.getElementsText(name: String): List<String> {
        return getElements(name).map { it.textContent }
    }
}
