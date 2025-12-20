package com.invoicing.finvoice

import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.StringWriter
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.OutputKeys
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult

/**
 * Generates Finvoice 3.0 XML from data models
 */
class FinvoiceXmlGenerator {

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd")

    fun generate(finvoice: Finvoice): String {
        val docFactory = DocumentBuilderFactory.newInstance()
        val docBuilder = docFactory.newDocumentBuilder()
        val doc = docBuilder.newDocument()

        // Root element with namespace
        val rootElement = doc.createElement("Finvoice")
        rootElement.setAttribute("Version", finvoice.version)
        rootElement.setAttribute("xmlns:xsi", "http://www.w3.org/2001/XMLSchema-instance")
        rootElement.setAttribute("xsi:noNamespaceSchemaLocation", "Finvoice3.0.xsd")
        doc.appendChild(rootElement)

        // Add elements in XSD order
        addMessageTransmissionDetails(doc, rootElement, finvoice.messageTransmissionDetails)
        addSellerPartyDetails(doc, rootElement, finvoice.sellerPartyDetails)

        // SellerCommunicationDetails is a top-level element (not nested)
        finvoice.sellerCommunicationDetails?.let {
            addSellerCommunicationDetails(doc, rootElement, it)
        }

        finvoice.sellerInformationDetails?.let {
            addSellerInformationDetails(doc, rootElement, it)
        }

        finvoice.sellerOrganisationUnitNumber?.let {
            addElement(doc, rootElement, "SellerOrganisationUnitNumber", it)
        }

        finvoice.sellerSiteCode?.let {
            addElement(doc, rootElement, "SellerSiteCode", it)
        }

        addInvoiceDetails(doc, rootElement, finvoice.invoiceDetails)
        addBuyerPartyDetails(doc, rootElement, finvoice.buyerPartyDetails)

        // BuyerCommunicationDetails is a top-level element (not nested)
        finvoice.buyerCommunicationDetails?.let {
            addBuyerCommunicationDetails(doc, rootElement, it)
        }

        finvoice.buyerInformationDetails?.let {
            addBuyerInformationDetails(doc, rootElement, it)
        }

        finvoice.buyerOrganisationUnitNumber?.let {
            addElement(doc, rootElement, "BuyerOrganisationUnitNumber", it)
        }

        finvoice.deliveryDetails?.let {
            addDeliveryDetails(doc, rootElement, it)
        }

        finvoice.deliveryPartyDetails?.let {
            addDeliveryPartyDetails(doc, rootElement, it)
        }

        finvoice.invoiceRecipientDetails?.let {
            addInvoiceRecipientDetails(doc, rootElement, it)
        }

        finvoice.invoiceRecipientCommunicationDetails?.let {
            addInvoiceRecipientCommunicationDetails(doc, rootElement, it)
        }

        // Invoice rows
        finvoice.invoiceRows.forEach { row ->
            addInvoiceRow(doc, rootElement, row)
        }

        // EPI details
        addEpiDetails(doc, rootElement, finvoice.epiDetails)

        // VAT specification (if present at root level)
        finvoice.vatSpecificationDetails?.forEach { vat ->
            addVatSpecificationDetails(doc, rootElement, vat)
        }

        // PaymentTermsDetails comes AFTER VatSpecificationDetails
        finvoice.paymentTermsDetails?.let {
            addPaymentTermsDetails(doc, rootElement, it)
        }

        // Attachments
        finvoice.attachmentMessageDetails?.forEach { attachment ->
            addAttachmentMessageDetails(doc, rootElement, attachment)
        }

        // Convert to string
        return documentToString(doc)
    }

    private fun addMessageTransmissionDetails(doc: Document, parent: Element, details: MessageTransmissionDetails) {
        val element = doc.createElement("MessageTransmissionDetails")
        parent.appendChild(element)

        // XSD order: MessageSenderDetails, MessageReceiverDetails, MessageDetails, MessageIdentifier
        val senderElement = doc.createElement("MessageSenderDetails")
        element.appendChild(senderElement)
        addElement(doc, senderElement, "FromIdentifier", details.messageSenderDetails.fromIdentifier)
        addElement(doc, senderElement, "FromIntermediator", details.messageSenderDetails.fromIntermediator)

        val receiverElement = doc.createElement("MessageReceiverDetails")
        element.appendChild(receiverElement)
        addElement(doc, receiverElement, "ToIdentifier", details.messageReceiverDetails.toIdentifier)
        addElement(doc, receiverElement, "ToIntermediator", details.messageReceiverDetails.toIntermediator)

        val messageDetailsElement = doc.createElement("MessageDetails")
        element.appendChild(messageDetailsElement)
        addDateElement(doc, messageDetailsElement, "MessageTimeStamp", details.messageDetails.messageTimeStamp)
        details.messageDetails.implementationCode?.let {
            addElement(doc, messageDetailsElement, "ImplementationCode", it)
        }
        details.messageDetails.refToMessageIdentifier?.let {
            addElement(doc, messageDetailsElement, "RefToMessageIdentifier", it)
        }

        addElement(doc, element, "MessageIdentifier", details.messageIdentifier)
    }

    private fun addSellerPartyDetails(doc: Document, parent: Element, details: SellerPartyDetails) {
        val element = doc.createElement("SellerPartyDetails")
        parent.appendChild(element)

        addElement(doc, element, "SellerPartyIdentifier", details.sellerPartyIdentifier)
        details.sellerPartyIdentifierUrlText?.let {
            addElement(doc, element, "SellerPartyIdentifierUrlText", it)
        }
        details.sellerOrganisationName.forEach { name ->
            addElement(doc, element, "SellerOrganisationName", name)
        }
        details.sellerOrganisationTradingName?.let {
            addElement(doc, element, "SellerOrganisationTradingName", it)
        }
        details.sellerOrganisationDepartment?.forEach { dept ->
            addElement(doc, element, "SellerOrganisationDepartment", dept)
        }
        details.sellerCode?.let {
            addElement(doc, element, "SellerCode", it)
        }
        details.sellerPostalAddressDetails?.let {
            addSellerPostalAddressDetails(doc, element, it)
        }
    }

    private fun addSellerPostalAddressDetails(doc: Document, parent: Element, details: SellerPostalAddressDetails) {
        val element = doc.createElement("SellerPostalAddressDetails")
        parent.appendChild(element)

        details.sellerStreetName?.forEach { street ->
            addElement(doc, element, "SellerStreetName", street)
        }
        details.sellerTownName?.let {
            addElement(doc, element, "SellerTownName", it)
        }
        details.sellerPostCodeIdentifier?.let {
            addElement(doc, element, "SellerPostCodeIdentifier", it)
        }
        details.sellerCountrySubdivision?.let {
            addElement(doc, element, "SellerCountrySubdivision", it)
        }
        details.countryCode?.let {
            addElement(doc, element, "CountryCode", it)
        }
        details.countryName?.let {
            addElement(doc, element, "CountryName", it)
        }
        details.sellerPostOfficeBoxIdentifier?.let {
            addElement(doc, element, "SellerPostOfficeBoxIdentifier", it)
        }
    }

    private fun addSellerCommunicationDetails(doc: Document, parent: Element, details: SellerCommunicationDetails) {
        val element = doc.createElement("SellerCommunicationDetails")
        parent.appendChild(element)

        details.sellerPhoneNumberIdentifier?.let {
            addElement(doc, element, "SellerPhoneNumberIdentifier", it)
        }
        details.sellerEmailaddressIdentifier?.let {
            addElement(doc, element, "SellerEmailaddressIdentifier", it)
        }
    }

    private fun addSellerInformationDetails(doc: Document, parent: Element, details: SellerInformationDetails) {
        val element = doc.createElement("SellerInformationDetails")
        parent.appendChild(element)

        details.sellerVatIdentifier?.let {
            addElement(doc, element, "SellerVatIdentifier", it)
        }
        details.sellerTaxRegistrationText?.let {
            addElement(doc, element, "SellerTaxRegistrationText", it)
        }
        details.sellerOfficialPostalAddressDetails?.let {
            addSellerOfficialPostalAddressDetails(doc, element, it)
        }
        details.sellerCommonTaxRegistrationText?.let {
            addElement(doc, element, "SellerCommonTaxRegistrationText", it)
        }
        details.sellerOrganisationUnitNumber?.let {
            addElement(doc, element, "SellerOrganisationUnitNumber", it)
        }
        details.sellerHomeStateIdentifier?.let {
            addElement(doc, element, "SellerHomeStateIdentifier", it)
        }
        details.sellerVatRegistrationText?.let {
            addElement(doc, element, "SellerVatRegistrationText", it)
        }
        details.sellerVatRegistrationDate?.let {
            addDateElement(doc, element, "SellerVatRegistrationDate", it)
        }
        details.sellerAdditionalIdentifiers?.forEach { id ->
            addElement(doc, element, "SellerAdditionalIdentifier", id)
        }
    }

    private fun addSellerOfficialPostalAddressDetails(doc: Document, parent: Element, details: SellerOfficialPostalAddressDetails) {
        val element = doc.createElement("SellerOfficialPostalAddressDetails")
        parent.appendChild(element)

        details.sellerOfficialStreetName?.forEach { street ->
            addElement(doc, element, "SellerOfficialStreetName", street)
        }
        details.sellerOfficialTownName?.let {
            addElement(doc, element, "SellerOfficialTownName", it)
        }
        details.sellerOfficialPostCodeIdentifier?.let {
            addElement(doc, element, "SellerOfficialPostCodeIdentifier", it)
        }
        details.sellerOfficialCountrySubdivision?.let {
            addElement(doc, element, "SellerOfficialCountrySubdivision", it)
        }
        details.countryCode?.let {
            addElement(doc, element, "CountryCode", it)
        }
        details.countryName?.let {
            addElement(doc, element, "CountryName", it)
        }
    }

    private fun addInvoiceDetails(doc: Document, parent: Element, details: InvoiceDetails) {
        val element = doc.createElement("InvoiceDetails")
        parent.appendChild(element)

        addElement(doc, element, "InvoiceTypeCode", details.invoiceTypeCode)
        details.invoiceTypeText?.let {
            addElement(doc, element, "InvoiceTypeText", it)
        }
        details.originCode?.let {
            addElement(doc, element, "OriginCode", it)
        }
        details.originText?.let {
            addElement(doc, element, "OriginText", it)
        }
        addElement(doc, element, "InvoiceNumber", details.invoiceNumber)
        addDateElement(doc, element, "InvoiceDate", details.invoiceDate)
        details.originalInvoiceNumber?.let {
            addElement(doc, element, "OriginalInvoiceNumber", it)
        }
        details.originalInvoiceDate?.let {
            addDateElement(doc, element, "OriginalInvoiceDate", it)
        }
        details.invoicingPeriodStartDate?.let {
            addDateElement(doc, element, "InvoicingPeriodStartDate", it)
        }
        details.invoicingPeriodEndDate?.let {
            addDateElement(doc, element, "InvoicingPeriodEndDate", it)
        }
        details.sellerReferenceIdentifier?.let {
            addElement(doc, element, "SellerReferenceIdentifier", it)
        }
        details.sellerReferenceIdentifierUrlText?.let {
            addElement(doc, element, "SellerReferenceIdentifierUrlText", it)
        }
        details.buyersSellerIdentifier?.let {
            addElement(doc, element, "BuyersSellerIdentifier", it)
        }
        details.sellersBuyerIdentifier?.let {
            addElement(doc, element, "SellersBuyerIdentifier", it)
        }
        details.orderIdentifier?.let {
            addElement(doc, element, "OrderIdentifier", it)
        }
        details.orderIdentifierUrlText?.let {
            addElement(doc, element, "OrderIdentifierUrlText", it)
        }
        details.ordererName?.let {
            addElement(doc, element, "OrdererName", it)
        }
        details.orderDate?.let {
            addDateElement(doc, element, "OrderDate", it)
        }
        details.agreementIdentifier?.let {
            addElement(doc, element, "AgreementIdentifier", it)
        }
        details.agreementIdentifierUrlText?.let {
            addElement(doc, element, "AgreementIdentifierUrlText", it)
        }
        details.agreementTypeText?.let {
            addElement(doc, element, "AgreementTypeText", it)
        }
        details.agreementTypeCode?.let {
            addElement(doc, element, "AgreementTypeCode", it)
        }
        details.agreementDate?.let {
            addDateElement(doc, element, "AgreementDate", it)
        }
        details.notificationIdentifier?.let {
            addElement(doc, element, "NotificationIdentifier", it)
        }
        details.notificationDate?.let {
            addDateElement(doc, element, "NotificationDate", it)
        }
        details.registrationNumberIdentifier?.let {
            addElement(doc, element, "RegistrationNumberIdentifier", it)
        }
        details.controllerIdentifier?.let {
            addElement(doc, element, "ControllerIdentifier", it)
        }
        details.controllerName?.let {
            addElement(doc, element, "ControllerName", it)
        }
        details.controlDate?.let {
            addDateElement(doc, element, "ControlDate", it)
        }
        details.buyerReferenceIdentifier?.let {
            addElement(doc, element, "BuyerReferenceIdentifier", it)
        }
        details.projectReferenceIdentifier?.let {
            addElement(doc, element, "ProjectReferenceIdentifier", it)
        }
        details.definitionDetails?.forEach { def ->
            addDefinitionDetails(doc, element, def)
        }
        details.invoiceFreeText?.forEach { text ->
            addElement(doc, element, "InvoiceFreeText", text)
        }
        addElement(doc, element, "InvoiceTotalVatExcludedAmount", details.invoiceTotalVatExcludedAmount.toPlainString())
        addElement(doc, element, "InvoiceTotalVatAmount", details.invoiceTotalVatAmount.toPlainString())
        addElement(doc, element, "InvoiceTotalVatIncludedAmount", details.invoiceTotalVatIncludedAmount.toPlainString())
        details.invoiceTotalRoundoffAmount?.let {
            addElement(doc, element, "InvoiceTotalRoundoffAmount", it.toPlainString())
        }
        details.creditLimitAmount?.let {
            addElement(doc, element, "CreditLimitAmount", it.toPlainString())
        }
        details.operationLimitAmount?.let {
            addElement(doc, element, "OperationLimitAmount", it.toPlainString())
        }
        details.monthlyAmount?.let {
            addElement(doc, element, "MonthlyAmount", it.toPlainString())
        }
        details.shortProposedAccountIdentifier?.let {
            addElement(doc, element, "ShortProposedAccountIdentifier", it)
        }
        details.normalProposedAccountIdentifier?.let {
            addElement(doc, element, "NormalProposedAccountIdentifier", it)
        }
        details.proposedAccountText?.let {
            addElement(doc, element, "ProposedAccountText", it)
        }
        details.accountDimensionText?.let {
            addElement(doc, element, "AccountDimensionText", it)
        }
        details.sellerAccountText?.let {
            addElement(doc, element, "SellerAccountText", it)
        }
        details.vatPoint?.let {
            addDateElement(doc, element, "VatPoint", it)
        }
        details.vatSpecificationDetails?.forEach { vat ->
            addVatSpecificationDetails(doc, element, vat)
        }
        details.invoiceTotalVatAccountingAmount?.let {
            addElement(doc, element, "InvoiceTotalVatAccountingAmount", it.toPlainString())
        }
        details.paymentTermsDetails?.let {
            addPaymentTermsDetails(doc, element, it)
        }
        details.discountDetails?.forEach { discount ->
            addDiscountDetails(doc, element, discount)
        }
        details.rowsTotalVatExcludedAmount?.let {
            addElement(doc, element, "RowsTotalVatExcludedAmount", it.toPlainString())
        }
        details.totalWeightGross?.let {
            addElement(doc, element, "TotalWeightGross", it.toPlainString())
        }
        details.waybillIdentifier?.let {
            addElement(doc, element, "WaybillIdentifier", it)
        }
        details.waybillTypeCode?.let {
            addElement(doc, element, "WaybillTypeCode", it)
        }
        details.clearanceIdentifier?.let {
            addElement(doc, element, "ClearanceIdentifier", it)
        }
        details.deliveryNoteIdentifier?.let {
            addElement(doc, element, "DeliveryNoteIdentifier", it)
        }
        details.deliveryPeriodDetails?.let {
            addDeliveryPeriodDetails(doc, element, it)
        }
        details.modeOfTransportIdentifier?.let {
            addElement(doc, element, "ModeOfTransportIdentifier", it)
        }
        details.carrierName?.let {
            addElement(doc, element, "CarrierName", it)
        }
        details.containerIdentifier?.let {
            addElement(doc, element, "ContainerIdentifier", it)
        }
        details.shipName?.let {
            addElement(doc, element, "ShipName", it)
        }
        details.transportInformationDate?.let {
            addDateElement(doc, element, "TransportInformationDate", it)
        }
        details.countryOfOrigin?.let {
            addElement(doc, element, "CountryOfOrigin", it)
        }
        details.countryOfDestinationName?.let {
            addElement(doc, element, "CountryOfDestinationName", it)
        }
        details.placeOfDischarge?.let {
            addElement(doc, element, "PlaceOfDischarge", it)
        }
        details.finalDestinationName?.let {
            addElement(doc, element, "FinalDestinationName", it)
        }
        details.manufacturerArticleIdentifier?.let {
            addElement(doc, element, "ManufacturerArticleIdentifier", it)
        }
        details.manufacturerIdentifier?.let {
            addElement(doc, element, "ManufacturerIdentifier", it)
        }
        details.manufacturerName?.let {
            addElement(doc, element, "ManufacturerName", it)
        }
        details.manufacturerCountryCode?.let {
            addElement(doc, element, "ManufacturerCountryCode", it)
        }
        details.manufacturerCountryName?.let {
            addElement(doc, element, "ManufacturerCountryName", it)
        }
        details.manufacturerOrderIdentifier?.let {
            addElement(doc, element, "ManufacturerOrderIdentifier", it)
        }
        details.packageDetails?.let {
            addPackageDetails(doc, element, it)
        }
    }

    private fun addDefinitionDetails(doc: Document, parent: Element, details: DefinitionDetails) {
        val element = doc.createElement("DefinitionDetails")
        parent.appendChild(element)

        addElement(doc, element, "DefinitionHeaderText", details.definitionHeaderText)
        addElement(doc, element, "DefinitionValue", details.definitionValue)
    }

    private fun addDeliveryPeriodDetails(doc: Document, parent: Element, details: DeliveryPeriodDetails) {
        val element = doc.createElement("DeliveryPeriodDetails")
        parent.appendChild(element)

        details.startDate?.let {
            addDateElement(doc, element, "StartDate", it)
        }
        details.endDate?.let {
            addDateElement(doc, element, "EndDate", it)
        }
    }

    private fun addPackageDetails(doc: Document, parent: Element, details: PackageDetails) {
        val element = doc.createElement("PackageDetails")
        parent.appendChild(element)

        details.packageLength?.let {
            addElement(doc, element, "PackageLength", it.toPlainString())
        }
        details.packageWidth?.let {
            addElement(doc, element, "PackageWidth", it.toPlainString())
        }
        details.packageHeight?.let {
            addElement(doc, element, "PackageHeight", it.toPlainString())
        }
        details.packageNetWeight?.let {
            addElement(doc, element, "PackageNetWeight", it.toPlainString())
        }
        details.packageGrossWeight?.let {
            addElement(doc, element, "PackageGrossWeight", it.toPlainString())
        }
        details.packageVolume?.let {
            addElement(doc, element, "PackageVolume", it.toPlainString())
        }
    }

    private fun addBuyerPartyDetails(doc: Document, parent: Element, details: BuyerPartyDetails) {
        val element = doc.createElement("BuyerPartyDetails")
        parent.appendChild(element)

        addElement(doc, element, "BuyerPartyIdentifier", details.buyerPartyIdentifier)
        details.buyerPartyIdentifierUrlText?.let {
            addElement(doc, element, "BuyerPartyIdentifierUrlText", it)
        }
        details.buyerOrganisationName.forEach { name ->
            addElement(doc, element, "BuyerOrganisationName", name)
        }
        details.buyerOrganisationTradingName?.let {
            addElement(doc, element, "BuyerOrganisationTradingName", it)
        }
        details.buyerOrganisationDepartment?.forEach { dept ->
            addElement(doc, element, "BuyerOrganisationDepartment", dept)
        }
        details.buyerCode?.let {
            addElement(doc, element, "BuyerCode", it)
        }
        details.buyerPostalAddressDetails?.let {
            addBuyerPostalAddressDetails(doc, element, it)
        }
    }

    private fun addBuyerPostalAddressDetails(doc: Document, parent: Element, details: BuyerPostalAddressDetails) {
        val element = doc.createElement("BuyerPostalAddressDetails")
        parent.appendChild(element)

        details.buyerStreetName?.forEach { street ->
            addElement(doc, element, "BuyerStreetName", street)
        }
        details.buyerTownName?.let {
            addElement(doc, element, "BuyerTownName", it)
        }
        details.buyerPostCodeIdentifier?.let {
            addElement(doc, element, "BuyerPostCodeIdentifier", it)
        }
        details.buyerCountrySubdivision?.let {
            addElement(doc, element, "BuyerCountrySubdivision", it)
        }
        details.countryCode?.let {
            addElement(doc, element, "CountryCode", it)
        }
        details.countryName?.let {
            addElement(doc, element, "CountryName", it)
        }
        details.buyerPostOfficeBoxIdentifier?.let {
            addElement(doc, element, "BuyerPostOfficeBoxIdentifier", it)
        }
    }

    private fun addBuyerCommunicationDetails(doc: Document, parent: Element, details: BuyerCommunicationDetails) {
        val element = doc.createElement("BuyerCommunicationDetails")
        parent.appendChild(element)

        details.buyerPhoneNumberIdentifier?.let {
            addElement(doc, element, "BuyerPhoneNumberIdentifier", it)
        }
        details.buyerEmailaddressIdentifier?.let {
            addElement(doc, element, "BuyerEmailaddressIdentifier", it)
        }
    }

    private fun addBuyerInformationDetails(doc: Document, parent: Element, details: BuyerInformationDetails) {
        val element = doc.createElement("BuyerInformationDetails")
        parent.appendChild(element)

        details.buyerVatIdentifier?.let {
            addElement(doc, element, "BuyerVatIdentifier", it)
        }
        details.buyerTaxRegistrationText?.let {
            addElement(doc, element, "BuyerTaxRegistrationText", it)
        }
        details.buyerOfficialPostalAddressDetails?.let {
            addBuyerOfficialPostalAddressDetails(doc, element, it)
        }
        details.buyerCommonTaxRegistrationText?.let {
            addElement(doc, element, "BuyerCommonTaxRegistrationText", it)
        }
        details.buyerOrganisationUnitNumber?.let {
            addElement(doc, element, "BuyerOrganisationUnitNumber", it)
        }
        details.buyerHomeStateIdentifier?.let {
            addElement(doc, element, "BuyerHomeStateIdentifier", it)
        }
        details.buyerVatRegistrationText?.let {
            addElement(doc, element, "BuyerVatRegistrationText", it)
        }
        details.buyerVatRegistrationDate?.let {
            addDateElement(doc, element, "BuyerVatRegistrationDate", it)
        }
    }

    private fun addBuyerOfficialPostalAddressDetails(doc: Document, parent: Element, details: BuyerOfficialPostalAddressDetails) {
        val element = doc.createElement("BuyerOfficialPostalAddressDetails")
        parent.appendChild(element)

        details.buyerOfficialStreetName?.forEach { street ->
            addElement(doc, element, "BuyerOfficialStreetName", street)
        }
        details.buyerOfficialTownName?.let {
            addElement(doc, element, "BuyerOfficialTownName", it)
        }
        details.buyerOfficialPostCodeIdentifier?.let {
            addElement(doc, element, "BuyerOfficialPostCodeIdentifier", it)
        }
        details.buyerOfficialCountrySubdivision?.let {
            addElement(doc, element, "BuyerOfficialCountrySubdivision", it)
        }
        details.countryCode?.let {
            addElement(doc, element, "CountryCode", it)
        }
        details.countryName?.let {
            addElement(doc, element, "CountryName", it)
        }
    }

    private fun addDeliveryDetails(doc: Document, parent: Element, details: DeliveryDetails) {
        val element = doc.createElement("DeliveryDetails")
        parent.appendChild(element)

        details.deliveryDate?.let {
            addDateElement(doc, element, "DeliveryDate", it)
        }
        details.deliveryPeriodDetails?.let {
            addDeliveryPeriodDetails(doc, element, it)
        }
        details.shipmentPartyDetails?.let {
            addShipmentPartyDetails(doc, element, it)
        }
        details.deliveryMethodText?.let {
            addElement(doc, element, "DeliveryMethodText", it)
        }
        details.deliveryTermsText?.let {
            addElement(doc, element, "DeliveryTermsText", it)
        }
        details.deliveryTermsCode?.let {
            addElement(doc, element, "DeliveryTermsCode", it)
        }
        details.terminalAddressText?.let {
            addElement(doc, element, "TerminalAddressText", it)
        }
        details.waybillIdentifier?.let {
            addElement(doc, element, "WaybillIdentifier", it)
        }
        details.waybillTypeCode?.let {
            addElement(doc, element, "WaybillTypeCode", it)
        }
        details.clearanceIdentifier?.let {
            addElement(doc, element, "ClearanceIdentifier", it)
        }
        details.modeOfTransportIdentifier?.let {
            addElement(doc, element, "ModeOfTransportIdentifier", it)
        }
        details.carrierName?.let {
            addElement(doc, element, "CarrierName", it)
        }
        details.transportInformationDate?.let {
            addDateElement(doc, element, "TransportInformationDate", it)
        }
        details.countryOfOrigin?.let {
            addElement(doc, element, "CountryOfOrigin", it)
        }
        details.countryOfDestinationName?.let {
            addElement(doc, element, "CountryOfDestinationName", it)
        }
        details.placeOfDischarge?.let {
            addElement(doc, element, "PlaceOfDischarge", it)
        }
        details.finalDestinationName?.let {
            addElement(doc, element, "FinalDestinationName", it)
        }
        details.manufacturerIdentifier?.let {
            addElement(doc, element, "ManufacturerIdentifier", it)
        }
        details.manufacturerName?.let {
            addElement(doc, element, "ManufacturerName", it)
        }
        details.manufacturerCountryCode?.let {
            addElement(doc, element, "ManufacturerCountryCode", it)
        }
        details.manufacturerCountryName?.let {
            addElement(doc, element, "ManufacturerCountryName", it)
        }
    }

    private fun addShipmentPartyDetails(doc: Document, parent: Element, details: ShipmentPartyDetails) {
        val element = doc.createElement("ShipmentPartyDetails")
        parent.appendChild(element)

        details.shipmentPartyIdentifier?.let {
            addElement(doc, element, "ShipmentPartyIdentifier", it)
        }
        details.shipmentPartyIdentifierUrlText?.let {
            addElement(doc, element, "ShipmentPartyIdentifierUrlText", it)
        }
        details.shipmentOrganisationName?.forEach { name ->
            addElement(doc, element, "ShipmentOrganisationName", name)
        }
        details.shipmentOrganisationDepartment?.forEach { dept ->
            addElement(doc, element, "ShipmentOrganisationDepartment", dept)
        }
        details.shipmentCode?.let {
            addElement(doc, element, "ShipmentCode", it)
        }
        details.shipmentSiteCode?.let {
            addElement(doc, element, "ShipmentSiteCode", it)
        }
        details.shipmentPostalAddressDetails?.let {
            addShipmentPostalAddressDetails(doc, element, it)
        }
    }

    private fun addShipmentPostalAddressDetails(doc: Document, parent: Element, details: ShipmentPostalAddressDetails) {
        val element = doc.createElement("ShipmentPostalAddressDetails")
        parent.appendChild(element)

        details.shipmentStreetName?.forEach { street ->
            addElement(doc, element, "ShipmentStreetName", street)
        }
        details.shipmentTownName?.let {
            addElement(doc, element, "ShipmentTownName", it)
        }
        details.shipmentPostCodeIdentifier?.let {
            addElement(doc, element, "ShipmentPostCodeIdentifier", it)
        }
        details.shipmentCountrySubdivision?.let {
            addElement(doc, element, "ShipmentCountrySubdivision", it)
        }
        details.countryCode?.let {
            addElement(doc, element, "CountryCode", it)
        }
        details.countryName?.let {
            addElement(doc, element, "CountryName", it)
        }
    }

    private fun addDeliveryPartyDetails(doc: Document, parent: Element, details: DeliveryPartyDetails) {
        val element = doc.createElement("DeliveryPartyDetails")
        parent.appendChild(element)

        addElement(doc, element, "DeliveryPartyIdentifier", details.deliveryPartyIdentifier)
        details.deliveryPartyIdentifierUrlText?.let {
            addElement(doc, element, "DeliveryPartyIdentifierUrlText", it)
        }
        details.deliveryOrganisationName.forEach { name ->
            addElement(doc, element, "DeliveryOrganisationName", name)
        }
        details.deliveryOrganisationTradingName?.let {
            addElement(doc, element, "DeliveryOrganisationTradingName", it)
        }
        details.deliveryOrganisationDepartment?.forEach { dept ->
            addElement(doc, element, "DeliveryOrganisationDepartment", dept)
        }
        details.deliveryCode?.let {
            addElement(doc, element, "DeliveryCode", it)
        }
        details.deliveryPostalAddressDetails?.let {
            addDeliveryPostalAddressDetails(doc, element, it)
        }
    }

    private fun addDeliveryPostalAddressDetails(doc: Document, parent: Element, details: DeliveryPostalAddressDetails) {
        val element = doc.createElement("DeliveryPostalAddressDetails")
        parent.appendChild(element)

        details.deliveryStreetName?.forEach { street ->
            addElement(doc, element, "DeliveryStreetName", street)
        }
        details.deliveryTownName?.let {
            addElement(doc, element, "DeliveryTownName", it)
        }
        details.deliveryPostCodeIdentifier?.let {
            addElement(doc, element, "DeliveryPostCodeIdentifier", it)
        }
        details.deliveryCountrySubdivision?.let {
            addElement(doc, element, "DeliveryCountrySubdivision", it)
        }
        details.countryCode?.let {
            addElement(doc, element, "CountryCode", it)
        }
        details.countryName?.let {
            addElement(doc, element, "CountryName", it)
        }
        details.deliveryPostOfficeBoxIdentifier?.let {
            addElement(doc, element, "DeliveryPostOfficeBoxIdentifier", it)
        }
    }

    private fun addInvoiceRecipientDetails(doc: Document, parent: Element, details: InvoiceRecipientDetails) {
        val element = doc.createElement("InvoiceRecipientDetails")
        parent.appendChild(element)

        addElement(doc, element, "InvoiceRecipientPartyIdentifier", details.invoiceRecipientPartyIdentifier)
        details.invoiceRecipientOrganisationName.forEach { name ->
            addElement(doc, element, "InvoiceRecipientOrganisationName", name)
        }
        details.invoiceRecipientOrganisationTradingName?.let {
            addElement(doc, element, "InvoiceRecipientOrganisationTradingName", it)
        }
        details.invoiceRecipientDepartment?.forEach { dept ->
            addElement(doc, element, "InvoiceRecipientDepartment", dept)
        }
        details.invoiceRecipientCode?.let {
            addElement(doc, element, "InvoiceRecipientCode", it)
        }
        details.invoiceRecipientPostalAddressDetails?.let {
            addInvoiceRecipientPostalAddressDetails(doc, element, it)
        }
    }

    private fun addInvoiceRecipientPostalAddressDetails(doc: Document, parent: Element, details: InvoiceRecipientPostalAddressDetails) {
        val element = doc.createElement("InvoiceRecipientPostalAddressDetails")
        parent.appendChild(element)

        details.invoiceRecipientStreetName?.forEach { street ->
            addElement(doc, element, "InvoiceRecipientStreetName", street)
        }
        details.invoiceRecipientTownName?.let {
            addElement(doc, element, "InvoiceRecipientTownName", it)
        }
        details.invoiceRecipientPostCodeIdentifier?.let {
            addElement(doc, element, "InvoiceRecipientPostCodeIdentifier", it)
        }
        details.invoiceRecipientCountrySubdivision?.let {
            addElement(doc, element, "InvoiceRecipientCountrySubdivision", it)
        }
        details.countryCode?.let {
            addElement(doc, element, "CountryCode", it)
        }
        details.countryName?.let {
            addElement(doc, element, "CountryName", it)
        }
        details.invoiceRecipientPostOfficeBoxIdentifier?.let {
            addElement(doc, element, "InvoiceRecipientPostOfficeBoxIdentifier", it)
        }
    }

    private fun addInvoiceRecipientCommunicationDetails(doc: Document, parent: Element, details: InvoiceRecipientCommunicationDetails) {
        val element = doc.createElement("InvoiceRecipientCommunicationDetails")
        parent.appendChild(element)

        details.invoiceRecipientPhoneNumberIdentifier?.let {
            addElement(doc, element, "InvoiceRecipientPhoneNumberIdentifier", it)
        }
        details.invoiceRecipientEmailaddressIdentifier?.let {
            addElement(doc, element, "InvoiceRecipientEmailaddressIdentifier", it)
        }
    }

    private fun addInvoiceRow(doc: Document, parent: Element, row: InvoiceRow) {
        val element = doc.createElement("InvoiceRow")
        parent.appendChild(element)

        row.articleIdentifier?.let {
            addElement(doc, element, "ArticleIdentifier", it)
        }
        row.articleGroupIdentifier?.let {
            addElement(doc, element, "ArticleGroupIdentifier", it)
        }
        row.articleName?.let {
            addElement(doc, element, "ArticleName", it)
        }
        row.articleDescription?.forEach { desc ->
            addElement(doc, element, "ArticleDescription", desc)
        }
        row.articleInfoUrlText?.let {
            addElement(doc, element, "ArticleInfoUrlText", it)
        }
        row.buyerArticleIdentifier?.let {
            addElement(doc, element, "BuyerArticleIdentifier", it)
        }
        row.eanCode?.let {
            addElement(doc, element, "EanCode", it)
        }
        row.registrationNumberIdentifier?.let {
            addElement(doc, element, "RegistrationNumberIdentifier", it)
        }
        row.serialNumberIdentifier?.let {
            addElement(doc, element, "SerialNumberIdentifier", it)
        }
        row.rowIdentifier?.let {
            addElement(doc, element, "RowIdentifier", it)
        }
        row.rowIdentifierUrlText?.let {
            addElement(doc, element, "RowIdentifierUrlText", it)
        }
        row.rowIdentifierDate?.let {
            addDateElement(doc, element, "RowIdentifierDate", it)
        }
        row.rowOrdererName?.let {
            addElement(doc, element, "RowOrdererName", it)
        }
        row.rowSalesPersonName?.let {
            addElement(doc, element, "RowSalesPersonName", it)
        }
        row.rowOrderConfirmationIdentifier?.let {
            addElement(doc, element, "RowOrderConfirmationIdentifier", it)
        }
        row.rowOrderConfirmationDate?.let {
            addDateElement(doc, element, "RowOrderConfirmationDate", it)
        }
        row.originalInvoiceNumber?.let {
            addElement(doc, element, "OriginalInvoiceNumber", it)
        }
        row.rowActionCode?.let {
            addElement(doc, element, "RowActionCode", it)
        }
        row.rowDefinitionDetails?.forEach { def ->
            addRowDefinitionDetails(doc, element, def)
        }
        row.offeredQuantity?.let {
            addElement(doc, element, "OfferedQuantity", it.toPlainString())
        }
        addElement(doc, element, "DeliveredQuantity", row.deliveredQuantity.toPlainString())
        row.orderedQuantity?.let {
            addElement(doc, element, "OrderedQuantity", it.toPlainString())
        }
        row.confirmedQuantity?.let {
            addElement(doc, element, "ConfirmedQuantity", it.toPlainString())
        }
        row.postDeliveredQuantity?.let {
            addElement(doc, element, "PostDeliveredQuantity", it.toPlainString())
        }
        row.invoicedQuantity?.let {
            addElement(doc, element, "InvoicedQuantity", it.toPlainString())
        }
        row.creditRequestedQuantity?.let {
            addElement(doc, element, "CreditRequestedQuantity", it.toPlainString())
        }
        row.returnedQuantity?.let {
            addElement(doc, element, "ReturnedQuantity", it.toPlainString())
        }
        row.startDate?.let {
            addDateElement(doc, element, "StartDate", it)
        }
        row.endDate?.let {
            addDateElement(doc, element, "EndDate", it)
        }
        addElement(doc, element, "UnitPriceAmount", row.unitPriceAmount.toPlainString())
        row.unitPriceDiscountAmount?.let {
            addElement(doc, element, "UnitPriceDiscountAmount", it.toPlainString())
        }
        row.unitPriceNetAmount?.let {
            addElement(doc, element, "UnitPriceNetAmount", it.toPlainString())
        }
        row.unitPriceVatIncludedAmount?.let {
            addElement(doc, element, "UnitPriceVatIncludedAmount", it.toPlainString())
        }
        row.unitPriceBaseQuantity?.let {
            addElement(doc, element, "UnitPriceBaseQuantity", it.toPlainString())
        }
        row.rowIdentifierText?.let {
            addElement(doc, element, "RowIdentifierText", it)
        }
        row.rowPositionIdentifier?.let {
            addElement(doc, element, "RowPositionIdentifier", it)
        }
        row.rowDeliveryDate?.let {
            addDateElement(doc, element, "RowDeliveryDate", it)
        }
        row.rowDeliveryPeriodDetails?.let {
            addRowDeliveryPeriodDetails(doc, element, it)
        }
        row.originalRowPrice?.let {
            addElement(doc, element, "OriginalRowPrice", it.toPlainString())
        }
        row.rowFreeText?.forEach { text ->
            addElement(doc, element, "RowFreeText", text)
        }
        row.rowUsedQuantity?.let {
            addElement(doc, element, "RowUsedQuantity", it.toPlainString())
        }
        row.rowPreviousMeterReadingDate?.let {
            addDateElement(doc, element, "RowPreviousMeterReadingDate", it)
        }
        row.rowLatestMeterReadingDate?.let {
            addDateElement(doc, element, "RowLatestMeterReadingDate", it)
        }
        row.rowCalculatedQuantity?.let {
            addElement(doc, element, "RowCalculatedQuantity", it.toPlainString())
        }
        row.rowAveragePriceAmount?.let {
            addElement(doc, element, "RowAveragePriceAmount", it.toPlainString())
        }
        row.rowDiscountPercent?.let {
            addElement(doc, element, "RowDiscountPercent", it.toPlainString())
        }
        row.rowDiscountAmount?.let {
            addElement(doc, element, "RowDiscountAmount", it.toPlainString())
        }
        row.rowDiscountBaseAmount?.let {
            addElement(doc, element, "RowDiscountBaseAmount", it.toPlainString())
        }
        row.rowDiscountTypeCode?.let {
            addElement(doc, element, "RowDiscountTypeCode", it)
        }
        row.rowDiscountTypeText?.let {
            addElement(doc, element, "RowDiscountTypeText", it)
        }
        row.rowProgressiveDiscountDetails?.forEach { discount ->
            addRowProgressiveDiscountDetails(doc, element, discount)
        }
        row.rowChargeDetails?.forEach { charge ->
            addRowChargeDetails(doc, element, charge)
        }
        addElement(doc, element, "RowVatRatePercent", row.rowVatRatePercent.toPlainString())
        row.rowVatCode?.let {
            addElement(doc, element, "RowVatCode", it)
        }
        addElement(doc, element, "RowVatAmount", row.rowVatAmount.toPlainString())
        addElement(doc, element, "RowVatExcludedAmount", row.rowVatExcludedAmount.toPlainString())
        addElement(doc, element, "RowAmount", row.rowAmount.toPlainString())
        row.rowTransactionDetails?.let {
            addRowTransactionDetails(doc, element, it)
        }
        row.rowShortProposedAccountIdentifier?.let {
            addElement(doc, element, "RowShortProposedAccountIdentifier", it)
        }
        row.rowNormalProposedAccountIdentifier?.let {
            addElement(doc, element, "RowNormalProposedAccountIdentifier", it)
        }
        row.rowProposedAccountText?.let {
            addElement(doc, element, "RowProposedAccountText", it)
        }
        row.rowAccountDimensionText?.let {
            addElement(doc, element, "RowAccountDimensionText", it)
        }
        row.rowSellerAccountText?.let {
            addElement(doc, element, "RowSellerAccountText", it)
        }
        row.sellerReferenceIdentifier?.let {
            addElement(doc, element, "SellerReferenceIdentifier", it)
        }
        row.buyerReferenceIdentifier?.let {
            addElement(doc, element, "BuyerReferenceIdentifier", it)
        }
        row.projectReferenceIdentifier?.let {
            addElement(doc, element, "ProjectReferenceIdentifier", it)
        }
        row.overDuePaymentDetails?.let {
            addOverDuePaymentDetails(doc, element, it)
        }
        row.rowAgreementDetails?.let {
            addRowAgreementDetails(doc, element, it)
        }
        row.rowDeliveryDetails?.let {
            addRowDeliveryDetails(doc, element, it)
        }
        row.subInvoiceRows?.forEach { subRow ->
            addSubInvoiceRow(doc, element, subRow)
        }
    }

    private fun addRowDefinitionDetails(doc: Document, parent: Element, details: RowDefinitionDetails) {
        val element = doc.createElement("RowDefinitionDetails")
        parent.appendChild(element)

        addElement(doc, element, "DefinitionHeaderText", details.definitionHeaderText)
        addElement(doc, element, "DefinitionValue", details.definitionValue)
    }

    private fun addRowDeliveryPeriodDetails(doc: Document, parent: Element, details: DeliveryPeriodDetails) {
        val element = doc.createElement("RowDeliveryPeriodDetails")
        parent.appendChild(element)

        details.startDate?.let {
            addDateElement(doc, element, "StartDate", it)
        }
        details.endDate?.let {
            addDateElement(doc, element, "EndDate", it)
        }
    }

    private fun addRowProgressiveDiscountDetails(doc: Document, parent: Element, details: RowProgressiveDiscountDetails) {
        val element = doc.createElement("RowProgressiveDiscountDetails")
        parent.appendChild(element)

        details.progressiveDiscountBase?.let {
            addElement(doc, element, "ProgressiveDiscountBase", it.toPlainString())
        }
        details.progressiveDiscountPercent?.let {
            addElement(doc, element, "ProgressiveDiscountPercent", it.toPlainString())
        }
        details.progressiveDiscountAmount?.let {
            addElement(doc, element, "ProgressiveDiscountAmount", it.toPlainString())
        }
    }

    private fun addRowChargeDetails(doc: Document, parent: Element, details: RowChargeDetails) {
        val element = doc.createElement("RowChargeDetails")
        parent.appendChild(element)

        details.chargeTypeCode?.let {
            addElement(doc, element, "ChargeTypeCode", it)
        }
        details.chargeTypeText?.let {
            addElement(doc, element, "ChargeTypeText", it)
        }
        details.chargeBaseAmount?.let {
            addElement(doc, element, "ChargeBaseAmount", it.toPlainString())
        }
        details.chargePercent?.let {
            addElement(doc, element, "ChargePercent", it.toPlainString())
        }
        details.chargeAmount?.let {
            addElement(doc, element, "ChargeAmount", it.toPlainString())
        }
        details.chargeVatRatePercent?.let {
            addElement(doc, element, "ChargeVatRatePercent", it.toPlainString())
        }
        details.chargeVatAmount?.let {
            addElement(doc, element, "ChargeVatAmount", it.toPlainString())
        }
    }

    private fun addRowTransactionDetails(doc: Document, parent: Element, details: RowTransactionDetails) {
        val element = doc.createElement("RowTransactionDetails")
        parent.appendChild(element)

        details.rowTransactionDate?.let {
            addDateElement(doc, element, "RowTransactionDate", it)
        }
        details.rowTransactionAmount?.let {
            addElement(doc, element, "RowTransactionAmount", it.toPlainString())
        }
        details.rowTransactionVatAmount?.let {
            addElement(doc, element, "RowTransactionVatAmount", it.toPlainString())
        }
    }

    private fun addOverDuePaymentDetails(doc: Document, parent: Element, details: OverDuePaymentDetails) {
        val element = doc.createElement("OverDuePaymentDetails")
        parent.appendChild(element)

        details.originalInvoiceNumber?.let {
            addElement(doc, element, "OriginalInvoiceNumber", it)
        }
        details.originalInvoiceDate?.let {
            addDateElement(doc, element, "OriginalInvoiceDate", it)
        }
        details.originalDueDate?.let {
            addDateElement(doc, element, "OriginalDueDate", it)
        }
        details.originalInvoiceTotalAmount?.let {
            addElement(doc, element, "OriginalInvoiceTotalAmount", it.toPlainString())
        }
        details.originalEpiRemittanceInfoIdentifier?.let {
            addElement(doc, element, "OriginalEpiRemittanceInfoIdentifier", it)
        }
        details.originalEpiPaymentInstructionIdentifier?.let {
            addElement(doc, element, "OriginalEpiPaymentInstructionIdentifier", it)
        }
        details.paidAmount?.let {
            addElement(doc, element, "PaidAmount", it.toPlainString())
        }
        details.paidVatExcludedAmount?.let {
            addElement(doc, element, "PaidVatExcludedAmount", it.toPlainString())
        }
        details.unPaidAmount?.let {
            addElement(doc, element, "UnPaidAmount", it.toPlainString())
        }
        details.unPaidVatExcludedAmount?.let {
            addElement(doc, element, "UnPaidVatExcludedAmount", it.toPlainString())
        }
        details.interestRate?.let {
            addElement(doc, element, "InterestRate", it.toPlainString())
        }
        details.interestPeriodStartDate?.let {
            addDateElement(doc, element, "InterestPeriodStartDate", it)
        }
        details.interestPeriodEndDate?.let {
            addDateElement(doc, element, "InterestPeriodEndDate", it)
        }
        details.interestDays?.let {
            addElement(doc, element, "InterestDays", it.toString())
        }
        details.interestChargePeriodText?.let {
            addElement(doc, element, "InterestChargePeriodText", it)
        }
        details.interestChargeAmount?.let {
            addElement(doc, element, "InterestChargeAmount", it.toPlainString())
        }
        details.interestChargeVatAmount?.let {
            addElement(doc, element, "InterestChargeVatAmount", it.toPlainString())
        }
    }

    private fun addRowAgreementDetails(doc: Document, parent: Element, details: RowAgreementDetails) {
        val element = doc.createElement("RowAgreementDetails")
        parent.appendChild(element)

        details.rowAgreementIdentifier?.let {
            addElement(doc, element, "RowAgreementIdentifier", it)
        }
        details.rowAgreementDate?.let {
            addDateElement(doc, element, "RowAgreementDate", it)
        }
        details.rowAgreementType?.let {
            addElement(doc, element, "RowAgreementType", it)
        }
        details.rowAgreementTypeCode?.let {
            addElement(doc, element, "RowAgreementTypeCode", it)
        }
    }

    private fun addRowDeliveryDetails(doc: Document, parent: Element, details: RowDeliveryDetails) {
        val element = doc.createElement("RowDeliveryDetails")
        parent.appendChild(element)

        details.rowDeliveryDate?.let {
            addDateElement(doc, element, "RowDeliveryDate", it)
        }
        details.rowDeliveryPeriodDetails?.let {
            val periodElement = doc.createElement("RowDeliveryPeriodDetails")
            element.appendChild(periodElement)
            it.startDate?.let { date ->
                addDateElement(doc, periodElement, "StartDate", date)
            }
            it.endDate?.let { date ->
                addDateElement(doc, periodElement, "EndDate", date)
            }
        }
        details.rowTerminalAddressText?.let {
            addElement(doc, element, "RowTerminalAddressText", it)
        }
        details.rowWaybillIdentifier?.let {
            addElement(doc, element, "RowWaybillIdentifier", it)
        }
        details.rowWaybillTypeCode?.let {
            addElement(doc, element, "RowWaybillTypeCode", it)
        }
        details.rowClearanceIdentifier?.let {
            addElement(doc, element, "RowClearanceIdentifier", it)
        }
        details.rowDeliveryNoteIdentifier?.let {
            addElement(doc, element, "RowDeliveryNoteIdentifier", it)
        }
        details.rowPackageDetails?.let {
            addRowPackageDetails(doc, element, it)
        }
    }

    private fun addRowPackageDetails(doc: Document, parent: Element, details: PackageDetails) {
        val element = doc.createElement("RowPackageDetails")
        parent.appendChild(element)

        details.packageLength?.let {
            addElement(doc, element, "PackageLength", it.toPlainString())
        }
        details.packageWidth?.let {
            addElement(doc, element, "PackageWidth", it.toPlainString())
        }
        details.packageHeight?.let {
            addElement(doc, element, "PackageHeight", it.toPlainString())
        }
        details.packageNetWeight?.let {
            addElement(doc, element, "PackageNetWeight", it.toPlainString())
        }
        details.packageGrossWeight?.let {
            addElement(doc, element, "PackageGrossWeight", it.toPlainString())
        }
        details.packageVolume?.let {
            addElement(doc, element, "PackageVolume", it.toPlainString())
        }
    }

    private fun addSubInvoiceRow(doc: Document, parent: Element, row: SubInvoiceRow) {
        val element = doc.createElement("SubInvoiceRow")
        parent.appendChild(element)

        row.subArticleIdentifier?.let {
            addElement(doc, element, "SubArticleIdentifier", it)
        }
        row.subArticleName?.let {
            addElement(doc, element, "SubArticleName", it)
        }
        row.subArticleDescription?.forEach { desc ->
            addElement(doc, element, "SubArticleDescription", desc)
        }
        row.subEanCode?.let {
            addElement(doc, element, "SubEanCode", it)
        }
        row.subQuantity?.let {
            addElement(doc, element, "SubQuantity", it.toPlainString())
        }
        row.subUnitCode?.let {
            addElement(doc, element, "SubUnitCode", it)
        }
        row.subUnitPriceAmount?.let {
            addElement(doc, element, "SubUnitPriceAmount", it.toPlainString())
        }
        row.subUnitPriceVatIncludedAmount?.let {
            addElement(doc, element, "SubUnitPriceVatIncludedAmount", it.toPlainString())
        }
        row.subUnitPriceBaseQuantity?.let {
            addElement(doc, element, "SubUnitPriceBaseQuantity", it.toPlainString())
        }
        row.subRowPositionIdentifier?.let {
            addElement(doc, element, "SubRowPositionIdentifier", it)
        }
        row.subRowDefinitionDetails?.forEach { def ->
            addSubRowDefinitionDetails(doc, element, def)
        }
        row.subFreeText?.forEach { text ->
            addElement(doc, element, "SubFreeText", text)
        }
        row.subVatRatePercent?.let {
            addElement(doc, element, "SubVatRatePercent", it.toPlainString())
        }
        row.subVatCode?.let {
            addElement(doc, element, "SubVatCode", it)
        }
        row.subVatAmount?.let {
            addElement(doc, element, "SubVatAmount", it.toPlainString())
        }
        row.subVatExcludedAmount?.let {
            addElement(doc, element, "SubVatExcludedAmount", it.toPlainString())
        }
        row.subAmount?.let {
            addElement(doc, element, "SubAmount", it.toPlainString())
        }
        row.subDiscountPercent?.let {
            addElement(doc, element, "SubDiscountPercent", it.toPlainString())
        }
        row.subDiscountAmount?.let {
            addElement(doc, element, "SubDiscountAmount", it.toPlainString())
        }
    }

    private fun addSubRowDefinitionDetails(doc: Document, parent: Element, details: RowDefinitionDetails) {
        val element = doc.createElement("SubRowDefinitionDetails")
        parent.appendChild(element)

        addElement(doc, element, "DefinitionHeaderText", details.definitionHeaderText)
        addElement(doc, element, "DefinitionValue", details.definitionValue)
    }

    private fun addEpiDetails(doc: Document, parent: Element, details: EpiDetails) {
        val element = doc.createElement("EpiDetails")
        parent.appendChild(element)

        // EpiIdentificationDetails
        val identElement = doc.createElement("EpiIdentificationDetails")
        element.appendChild(identElement)
        addDateElement(doc, identElement, "EpiDate", details.epiIdentificationDetails.epiDate)
        addElement(doc, identElement, "EpiReference", details.epiIdentificationDetails.epiReference)
        details.epiIdentificationDetails.epiUrl?.let {
            addElement(doc, identElement, "EpiUrl", it)
        }

        // EpiPartyDetails
        val partyElement = doc.createElement("EpiPartyDetails")
        element.appendChild(partyElement)

        // EpiBfiPartyDetails
        val bfiElement = doc.createElement("EpiBfiPartyDetails")
        partyElement.appendChild(bfiElement)
        addElement(doc, bfiElement, "EpiBfiIdentifier", details.epiPartyDetails.epiBfiPartyDetails.epiBfiIdentifier)
        details.epiPartyDetails.epiBfiPartyDetails.epiBfiIdentifierType?.let {
            addElement(doc, bfiElement, "EpiBfiIdentifierType", it)
        }

        // EpiBeneficiaryPartyDetails
        val beneficiaryElement = doc.createElement("EpiBeneficiaryPartyDetails")
        partyElement.appendChild(beneficiaryElement)
        addElement(doc, beneficiaryElement, "EpiNameAddressDetails", details.epiPartyDetails.epiBeneficiaryPartyDetails.epiNameAddressDetails)
        details.epiPartyDetails.epiBeneficiaryPartyDetails.epiBei?.let {
            addElement(doc, beneficiaryElement, "EpiBei", it)
        }

        // EpiAccountID with IdentificationSchemeName attribute
        val accountIdElement = doc.createElement("EpiAccountID")
        accountIdElement.setAttribute("IdentificationSchemeName", details.epiPartyDetails.epiBeneficiaryPartyDetails.epiAccountID.identificationSchemeName)
        accountIdElement.textContent = details.epiPartyDetails.epiBeneficiaryPartyDetails.epiAccountID.value
        beneficiaryElement.appendChild(accountIdElement)

        // EpiPaymentInstructionDetails
        val paymentElement = doc.createElement("EpiPaymentInstructionDetails")
        element.appendChild(paymentElement)
        addElement(doc, paymentElement, "EpiRemittanceInfoIdentifier", details.epiPaymentInstructionDetails.epiRemittanceInfoIdentifier)
        addElement(doc, paymentElement, "EpiInstructedAmount", details.epiPaymentInstructionDetails.epiInstructedAmount.toPlainString())

        // EpiCharge with ChargeOption attribute
        val epiChargeElement = doc.createElement("EpiCharge")
        epiChargeElement.setAttribute("ChargeOption", details.epiPaymentInstructionDetails.epiCharge)
        paymentElement.appendChild(epiChargeElement)

        addDateElement(doc, paymentElement, "EpiDateOptionDate", details.epiPaymentInstructionDetails.epiDateOptionDate)
        details.epiPaymentInstructionDetails.epiPaymentMeansText?.let {
            addElement(doc, paymentElement, "EpiPaymentMeansText", it)
        }
        details.epiPaymentInstructionDetails.epiPaymentMeansCode?.let {
            addElement(doc, paymentElement, "EpiPaymentMeansCode", it)
        }
    }

    private fun addVatSpecificationDetails(doc: Document, parent: Element, details: VatSpecificationDetails) {
        val element = doc.createElement("VatSpecificationDetails")
        parent.appendChild(element)

        addElement(doc, element, "VatBaseAmount", details.vatBaseAmount.toPlainString())
        addElement(doc, element, "VatRatePercent", details.vatRatePercent.toPlainString())
        addElement(doc, element, "VatRateAmount", details.vatRateAmount.toPlainString())
        details.vatCode?.let {
            addElement(doc, element, "VatCode", it)
        }
        details.vatFreeText?.let {
            addElement(doc, element, "VatFreeText", it)
        }
        details.vatFreeTextSubjectCode?.let {
            addElement(doc, element, "VatFreeTextSubjectCode", it)
        }
    }

    private fun addPaymentTermsDetails(doc: Document, parent: Element, details: PaymentTermsDetails) {
        val element = doc.createElement("PaymentTermsDetails")
        parent.appendChild(element)

        details.paymentTermsFreeText?.let {
            addElement(doc, element, "PaymentTermsFreeText", it)
        }
        details.invoiceDueDate?.let {
            addDateElement(doc, element, "InvoiceDueDate", it)
        }
        details.cashDiscountDate?.let {
            addDateElement(doc, element, "CashDiscountDate", it)
        }
        details.cashDiscountBaseAmount?.let {
            addElement(doc, element, "CashDiscountBaseAmount", it.toPlainString())
        }
        details.cashDiscountPercent?.let {
            addElement(doc, element, "CashDiscountPercent", it.toPlainString())
        }
        details.cashDiscountAmount?.let {
            addElement(doc, element, "CashDiscountAmount", it.toPlainString())
        }
        details.cashDiscountVatDetails?.forEach { vat ->
            addCashDiscountVatDetails(doc, element, vat)
        }
        details.paymentOverDueFineDetails?.let {
            addPaymentOverDueFineDetails(doc, element, it)
        }
    }

    private fun addCashDiscountVatDetails(doc: Document, parent: Element, details: CashDiscountVatDetails) {
        val element = doc.createElement("CashDiscountVatDetails")
        parent.appendChild(element)

        details.cashDiscountVatPercent?.let {
            addElement(doc, element, "CashDiscountVatPercent", it.toPlainString())
        }
        details.cashDiscountVatAmount?.let {
            addElement(doc, element, "CashDiscountVatAmount", it.toPlainString())
        }
    }

    private fun addPaymentOverDueFineDetails(doc: Document, parent: Element, details: PaymentOverDueFineDetails) {
        val element = doc.createElement("PaymentOverDueFineDetails")
        parent.appendChild(element)

        details.paymentOverDueFineFreeText?.let {
            addElement(doc, element, "PaymentOverDueFineFreeText", it)
        }
        details.paymentOverDueFinePercent?.let {
            addElement(doc, element, "PaymentOverDueFinePercent", it.toPlainString())
        }
    }

    private fun addDiscountDetails(doc: Document, parent: Element, details: DiscountDetails) {
        val element = doc.createElement("DiscountDetails")
        parent.appendChild(element)

        details.freeText?.let {
            addElement(doc, element, "FreeText", it)
        }
        details.amount?.let {
            addElement(doc, element, "Amount", it.toPlainString())
        }
        details.baseAmount?.let {
            addElement(doc, element, "BaseAmount", it.toPlainString())
        }
        details.percent?.let {
            addElement(doc, element, "Percent", it.toPlainString())
        }
        details.vatDetails?.forEach { vat ->
            addDiscountVatDetails(doc, element, vat)
        }
    }

    private fun addDiscountVatDetails(doc: Document, parent: Element, details: DiscountVatDetails) {
        val element = doc.createElement("DiscountVatDetails")
        parent.appendChild(element)

        details.discountVatPercent?.let {
            addElement(doc, element, "DiscountVatPercent", it.toPlainString())
        }
        details.discountVatAmount?.let {
            addElement(doc, element, "DiscountVatAmount", it.toPlainString())
        }
    }

    private fun addAttachmentMessageDetails(doc: Document, parent: Element, details: AttachmentMessageDetails) {
        val element = doc.createElement("AttachmentMessageDetails")
        parent.appendChild(element)

        details.attachmentMessageIdentifier?.let {
            addElement(doc, element, "AttachmentMessageIdentifier", it)
        }
        details.attachmentMessageHeaderText?.let {
            addElement(doc, element, "AttachmentMessageHeaderText", it)
        }
        details.attachmentMessageSubjectText?.let {
            addElement(doc, element, "AttachmentMessageSubjectText", it)
        }
        details.attachmentMessageFreeText?.forEach { text ->
            addElement(doc, element, "AttachmentMessageFreeText", text)
        }
        addElement(doc, element, "AttachmentMessageFilename", details.attachmentMessageFilename)
        details.attachmentMessageCode?.let {
            addElement(doc, element, "AttachmentMessageCode", it)
        }
        details.attachmentMessageDescription?.let {
            addElement(doc, element, "AttachmentMessageDescription", it)
        }
        details.attachmentMessageCharacterSet?.let {
            addElement(doc, element, "AttachmentMessageCharacterSet", it)
        }
        details.attachmentMessageAuthenticator?.let {
            addElement(doc, element, "AttachmentMessageAuthenticator", it)
        }
        details.attachmentMessageProposedFilename?.let {
            addElement(doc, element, "AttachmentMessageProposedFilename", it)
        }
        details.attachmentMessageVersionIdentifier?.let {
            addElement(doc, element, "AttachmentMessageVersionIdentifier", it)
        }
        details.attachmentMessageDate?.let {
            addDateElement(doc, element, "AttachmentMessageDate", it)
        }
    }

    private fun addElement(doc: Document, parent: Element, name: String, value: String) {
        val element = doc.createElement(name)
        element.textContent = value
        parent.appendChild(element)
    }

    private fun addDateElement(doc: Document, parent: Element, name: String, date: LocalDate) {
        val element = doc.createElement(name)
        element.setAttribute("Format", "CCYYMMDD")
        element.textContent = date.format(dateFormatter)
        parent.appendChild(element)
    }

    private fun documentToString(doc: Document): String {
        val transformerFactory = TransformerFactory.newInstance()
        val transformer = transformerFactory.newTransformer()
        transformer.setOutputProperty(OutputKeys.INDENT, "yes")
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2")
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8")
        transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no")

        val writer = StringWriter()
        transformer.transform(DOMSource(doc), StreamResult(writer))
        return writer.toString()
    }
}
