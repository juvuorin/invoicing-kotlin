package com.invoicing.finvoice

import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.StringWriter
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.OutputKeys
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult

/**
 * Generates Finvoice 3.0 XML according to the XSD specification
 */
class FinvoiceXmlGenerator {

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd")
    private val dateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    fun generate(finvoice: Finvoice, currency: String = "EUR", prettyPrint: Boolean = true, includeSchemaLocation: Boolean = true): String {
        val docFactory = DocumentBuilderFactory.newInstance()
        val docBuilder = docFactory.newDocumentBuilder()
        val doc = docBuilder.newDocument()
        doc.xmlStandalone = true

        // Root element with version attribute
        val rootElement = doc.createElement("Finvoice")
        rootElement.setAttribute("Version", finvoice.version)

        if (includeSchemaLocation) {
            rootElement.setAttribute("xmlns:xsi", "http://www.w3.org/2001/XMLSchema-instance")
            rootElement.setAttribute("xsi:noNamespaceSchemaLocation", "Finvoice3.0.xsd")
        }

        doc.appendChild(rootElement)

        // Add all elements in XSD order
        finvoice.messageTransmissionDetails?.let {
            addMessageTransmissionDetails(doc, rootElement, it)
        }

        addSellerPartyDetails(doc, rootElement, finvoice.sellerPartyDetails)
        finvoice.sellerOrganisationUnitNumber?.let {
            addElement(doc, rootElement, "SellerOrganisationUnitNumber", it)
        }
        finvoice.sellerSiteCode?.let {
            addElement(doc, rootElement, "SellerSiteCode", it)
        }
        finvoice.sellerContactPersonName?.let {
            addElement(doc, rootElement, "SellerContactPersonName", it)
        }
        finvoice.sellerContactPersonFunction?.forEach {
            addElement(doc, rootElement, "SellerContactPersonFunction", it)
        }
        finvoice.sellerContactPersonDepartment?.forEach {
            addElement(doc, rootElement, "SellerContactPersonDepartment", it)
        }
        finvoice.sellerCommunicationDetails?.let {
            addSellerCommunicationDetails(doc, rootElement, it)
        }
        finvoice.sellerInformationDetails?.let {
            addSellerInformationDetails(doc, rootElement, it)
        }
        finvoice.invoiceSenderPartyDetails?.let {
            addInvoiceSenderPartyDetails(doc, rootElement, it)
        }
        finvoice.invoiceRecipientPartyDetails?.let {
            addInvoiceRecipientPartyDetails(doc, rootElement, it)
        }
        finvoice.invoiceRecipientOrganisationUnitNumber?.let {
            addElement(doc, rootElement, "InvoiceRecipientOrganisationUnitNumber", it)
        }
        finvoice.invoiceRecipientSiteCode?.let {
            addElement(doc, rootElement, "InvoiceRecipientSiteCode", it)
        }
        finvoice.invoiceRecipientContactPersonName?.let {
            addElement(doc, rootElement, "InvoiceRecipientContactPersonName", it)
        }
        finvoice.invoiceRecipientContactPersonFunction?.forEach {
            addElement(doc, rootElement, "InvoiceRecipientContactPersonFunction", it)
        }
        finvoice.invoiceRecipientContactPersonDepartment?.forEach {
            addElement(doc, rootElement, "InvoiceRecipientContactPersonDepartment", it)
        }
        finvoice.invoiceRecipientLanguageCode?.let {
            addElement(doc, rootElement, "InvoiceRecipientLanguageCode", it)
        }
        finvoice.invoiceRecipientCommunicationDetails?.let {
            addInvoiceRecipientCommunicationDetails(doc, rootElement, it)
        }

        addBuyerPartyDetails(doc, rootElement, finvoice.buyerPartyDetails)
        finvoice.buyerOrganisationUnitNumber?.let {
            addElement(doc, rootElement, "BuyerOrganisationUnitNumber", it)
        }
        finvoice.buyerSiteCode?.let {
            addElement(doc, rootElement, "BuyerSiteCode", it)
        }
        finvoice.buyerContactPersonName?.let {
            addElement(doc, rootElement, "BuyerContactPersonName", it)
        }
        finvoice.buyerContactPersonFunction?.forEach {
            addElement(doc, rootElement, "BuyerContactPersonFunction", it)
        }
        finvoice.buyerContactPersonDepartment?.forEach {
            addElement(doc, rootElement, "BuyerContactPersonDepartment", it)
        }
        finvoice.buyerCommunicationDetails?.let {
            addBuyerCommunicationDetails(doc, rootElement, it)
        }

        finvoice.deliveryPartyDetails?.let {
            addDeliveryPartyDetails(doc, rootElement, it)
        }
        finvoice.deliveryOrganisationUnitNumber?.let {
            addElement(doc, rootElement, "DeliveryOrganisationUnitNumber", it)
        }
        finvoice.deliverySiteCode?.let {
            addElement(doc, rootElement, "DeliverySiteCode", it)
        }
        finvoice.deliveryContactPersonName?.let {
            addElement(doc, rootElement, "DeliveryContactPersonName", it)
        }
        finvoice.deliveryContactPersonFunction?.forEach {
            addElement(doc, rootElement, "DeliveryContactPersonFunction", it)
        }
        finvoice.deliveryContactPersonDepartment?.forEach {
            addElement(doc, rootElement, "DeliveryContactPersonDepartment", it)
        }
        finvoice.deliveryCommunicationDetails?.let {
            addDeliveryCommunicationDetails(doc, rootElement, it)
        }
        finvoice.deliveryDetails?.let {
            addDeliveryDetails(doc, rootElement, it)
        }

        finvoice.anyPartyDetails?.forEach {
            addAnyPartyDetails(doc, rootElement, it)
        }

        addInvoiceDetails(doc, rootElement, finvoice.invoiceDetails, currency)

        finvoice.paymentCardInfo?.let {
            addPaymentCardInfo(doc, rootElement, it)
        }
        finvoice.directDebitInfo?.let {
            addDirectDebitInfo(doc, rootElement, it)
        }
        finvoice.paymentStatusDetails?.let {
            addPaymentStatusDetails(doc, rootElement, it)
        }
        finvoice.partialPaymentDetails?.forEach {
            addPartialPaymentDetails(doc, rootElement, it, currency)
        }
        finvoice.factoringAgreementDetails?.let {
            addFactoringAgreementDetails(doc, rootElement, it)
        }
        finvoice.virtualBankBarcode?.let {
            addElement(doc, rootElement, "VirtualBankBarcode", it)
        }

        finvoice.invoiceRows.forEach {
            addInvoiceRow(doc, rootElement, it, currency)
        }

        finvoice.specificationDetails?.let {
            addSpecificationDetails(doc, rootElement, it, currency)
        }

        addEpiDetails(doc, rootElement, finvoice.epiDetails, currency)

        finvoice.invoiceUrlNameText?.forEach {
            addElement(doc, rootElement, "InvoiceUrlNameText", it)
        }
        finvoice.invoiceUrlText?.forEach {
            addElement(doc, rootElement, "InvoiceUrlText", it)
        }
        finvoice.storageUrlText?.let {
            addElement(doc, rootElement, "StorageUrlText", it)
        }
        finvoice.layOutIdentifier?.let {
            addElement(doc, rootElement, "LayOutIdentifier", it)
        }
        finvoice.invoiceSegmentIdentifier?.let {
            addElement(doc, rootElement, "InvoiceSegmentIdentifier", it)
        }
        finvoice.controlChecksum?.let {
            addElement(doc, rootElement, "ControlChecksum", it)
        }
        finvoice.messageChecksum?.let {
            addElement(doc, rootElement, "MessageChecksum", it)
        }
        finvoice.controlStampText?.let {
            addElement(doc, rootElement, "ControlStampText", it)
        }
        finvoice.acceptanceStampText?.let {
            addElement(doc, rootElement, "AcceptanceStampText", it)
        }
        finvoice.originalInvoiceFormat?.let {
            addElement(doc, rootElement, "OriginalInvoiceFormat", it)
        }
        finvoice.attachmentMessageDetails?.let {
            addAttachmentMessageDetails(doc, rootElement, it)
        }

        return documentToString(doc, prettyPrint)
    }

    private fun addMessageTransmissionDetails(doc: Document, parent: Element, details: MessageTransmissionDetails) {
        val element = doc.createElement("MessageTransmissionDetails")
        parent.appendChild(element)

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
        addElement(doc, messageDetailsElement, "MessageIdentifier", details.messageDetails.messageIdentifier)
        addDateTimeElement(doc, messageDetailsElement, "MessageTimeStamp", details.messageDetails.messageTimeStamp)
        details.messageDetails.refToMessageIdentifier?.let {
            addElement(doc, messageDetailsElement, "RefToMessageIdentifier", it)
        }
        details.messageDetails.implementationCode?.let {
            addElement(doc, messageDetailsElement, "ImplementationCode", it)
        }
    }

    private fun addSellerPartyDetails(doc: Document, parent: Element, details: SellerPartyDetails) {
        val element = doc.createElement("SellerPartyDetails")
        parent.appendChild(element)

        addElement(doc, element, "SellerPartyIdentifier", details.sellerPartyIdentifier)
        details.sellerOrganisationName?.forEach {
            addElement(doc, element, "SellerOrganisationName", it)
        }
        details.sellerOrganisationTradingName?.let {
            addElement(doc, element, "SellerOrganisationTradingName", it)
        }
        details.sellerOrganisationDepartment?.forEach {
            addElement(doc, element, "SellerOrganisationDepartment", it)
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

        details.sellerStreetName?.forEach {
            addElement(doc, element, "SellerStreetName", it)
        }
        details.sellerTownName?.let {
            addElement(doc, element, "SellerTownName", it)
        }
        details.sellerPostCodeIdentifier?.let {
            addElement(doc, element, "SellerPostCodeIdentifier", it)
        }
        details.sellerCountryCode?.let {
            addElement(doc, element, "CountryCode", it)
        }
        details.sellerCountryName?.let {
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
        details.sellerFaxNumberIdentifier?.let {
            addElement(doc, element, "SellerFaxNumberIdentifier", it)
        }
        details.sellerEmailaddressIdentifier?.let {
            addElement(doc, element, "SellerEmailaddressIdentifier", it)
        }
        details.sellerWebaddressIdentifier?.let {
            addElement(doc, element, "SellerWebaddressIdentifier", it)
        }
    }

    private fun addSellerInformationDetails(doc: Document, parent: Element, details: SellerInformationDetails) {
        val element = doc.createElement("SellerInformationDetails")
        parent.appendChild(element)

        details.sellerOfficialPostalAddressDetails?.let {
            addSellerOfficialPostalAddressDetails(doc, element, it)
        }
        details.sellerHomeTownName?.let {
            addElement(doc, element, "SellerHomeTownName", it)
        }
        details.sellerVatRegistrationText?.let {
            addElement(doc, element, "SellerVatRegistrationText", it)
        }
        details.sellerVatRegistrationDate?.let {
            addDateElement(doc, element, "SellerVatRegistrationDate", it)
        }
        details.sellerTaxRegistrationText?.let {
            addElement(doc, element, "SellerTaxRegistrationText", it)
        }
        details.sellerPhoneNumber?.let {
            addElement(doc, element, "SellerPhoneNumber", it)
        }
        details.sellerFaxNumber?.let {
            addElement(doc, element, "SellerFaxNumber", it)
        }
        details.sellerCommonEmailaddressIdentifier?.let {
            addElement(doc, element, "SellerCommonEmailaddressIdentifier", it)
        }
        details.sellerWebaddressIdentifier?.let {
            addElement(doc, element, "SellerWebaddressIdentifier", it)
        }
        details.sellerFreeText?.forEach {
            addElement(doc, element, "SellerFreeText", it)
        }
        details.sellerAccountDetails?.forEach {
            addSellerAccountDetails(doc, element, it)
        }
    }

    private fun addSellerOfficialPostalAddressDetails(doc: Document, parent: Element, details: SellerOfficialPostalAddressDetails) {
        val element = doc.createElement("SellerOfficialPostalAddressDetails")
        parent.appendChild(element)

        details.sellerOfficialStreetName?.forEach {
            addElement(doc, element, "SellerOfficialStreetName", it)
        }
        details.sellerOfficialTownName?.let {
            addElement(doc, element, "SellerOfficialTownName", it)
        }
        details.sellerOfficialPostCodeIdentifier?.let {
            addElement(doc, element, "SellerOfficialPostCodeIdentifier", it)
        }
        details.sellerOfficialCountryCode?.let {
            addElement(doc, element, "SellerOfficialCountryCode", it)
        }
        details.sellerOfficialCountryName?.let {
            addElement(doc, element, "SellerOfficialCountryName", it)
        }
        details.sellerOfficialPostOfficeBoxIdentifier?.let {
            addElement(doc, element, "SellerOfficialPostOfficeBoxIdentifier", it)
        }
    }

    private fun addSellerAccountDetails(doc: Document, parent: Element, details: SellerAccountDetails) {
        val element = doc.createElement("SellerAccountDetails")
        parent.appendChild(element)

        val accountIdElement = doc.createElement("SellerAccountID")
        accountIdElement.setAttribute("IdentificationSchemeName", details.sellerAccountID.identificationSchemeName)
        accountIdElement.textContent = details.sellerAccountID.value
        element.appendChild(accountIdElement)

        details.sellerBic?.let {
            addElement(doc, element, "SellerBic", it)
        }
    }

    private fun addInvoiceSenderPartyDetails(doc: Document, parent: Element, details: InvoiceSenderPartyDetails) {
        val element = doc.createElement("InvoiceSenderPartyDetails")
        parent.appendChild(element)

        addElement(doc, element, "InvoiceSenderPartyIdentifier", details.invoiceSenderPartyIdentifier)
        details.invoiceSenderOrganisationName?.forEach {
            addElement(doc, element, "InvoiceSenderOrganisationName", it)
        }
        details.invoiceSenderCode?.let {
            addElement(doc, element, "InvoiceSenderCode", it)
        }
    }

    private fun addInvoiceRecipientPartyDetails(doc: Document, parent: Element, details: InvoiceRecipientPartyDetails) {
        val element = doc.createElement("InvoiceRecipientPartyDetails")
        parent.appendChild(element)

        addElement(doc, element, "InvoiceRecipientPartyIdentifier", details.invoiceRecipientPartyIdentifier)
        details.invoiceRecipientOrganisationName?.forEach {
            addElement(doc, element, "InvoiceRecipientOrganisationName", it)
        }
        details.invoiceRecipientDepartment?.forEach {
            addElement(doc, element, "InvoiceRecipientDepartment", it)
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

        details.invoiceRecipientStreetName?.forEach {
            addElement(doc, element, "InvoiceRecipientStreetName", it)
        }
        details.invoiceRecipientTownName?.let {
            addElement(doc, element, "InvoiceRecipientTownName", it)
        }
        details.invoiceRecipientPostCodeIdentifier?.let {
            addElement(doc, element, "InvoiceRecipientPostCodeIdentifier", it)
        }
        details.invoiceRecipientCountryCode?.let {
            addElement(doc, element, "InvoiceRecipientCountryCode", it)
        }
        details.invoiceRecipientCountryName?.let {
            addElement(doc, element, "InvoiceRecipientCountryName", it)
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
        details.invoiceRecipientFaxNumberIdentifier?.let {
            addElement(doc, element, "InvoiceRecipientFaxNumberIdentifier", it)
        }
        details.invoiceRecipientEmailaddressIdentifier?.let {
            addElement(doc, element, "InvoiceRecipientEmailaddressIdentifier", it)
        }
        details.invoiceRecipientWebaddressIdentifier?.let {
            addElement(doc, element, "InvoiceRecipientWebaddressIdentifier", it)
        }
    }

    private fun addBuyerPartyDetails(doc: Document, parent: Element, details: BuyerPartyDetails) {
        val element = doc.createElement("BuyerPartyDetails")
        parent.appendChild(element)

        addElement(doc, element, "BuyerPartyIdentifier", details.buyerPartyIdentifier)
        details.buyerOrganisationName?.forEach {
            addElement(doc, element, "BuyerOrganisationName", it)
        }
        details.buyerOrganisationTradingName?.let {
            addElement(doc, element, "BuyerOrganisationTradingName", it)
        }
        details.buyerOrganisationDepartment?.forEach {
            addElement(doc, element, "BuyerOrganisationDepartment", it)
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

        details.buyerStreetName?.forEach {
            addElement(doc, element, "BuyerStreetName", it)
        }
        details.buyerTownName?.let {
            addElement(doc, element, "BuyerTownName", it)
        }
        details.buyerPostCodeIdentifier?.let {
            addElement(doc, element, "BuyerPostCodeIdentifier", it)
        }
        details.buyerCountryCode?.let {
            addElement(doc, element, "CountryCode", it)
        }
        details.buyerCountryName?.let {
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
        details.buyerFaxNumberIdentifier?.let {
            addElement(doc, element, "BuyerFaxNumberIdentifier", it)
        }
        details.buyerEmailaddressIdentifier?.let {
            addElement(doc, element, "BuyerEmailaddressIdentifier", it)
        }
        details.buyerWebaddressIdentifier?.let {
            addElement(doc, element, "BuyerWebaddressIdentifier", it)
        }
    }

    private fun addDeliveryPartyDetails(doc: Document, parent: Element, details: DeliveryPartyDetails) {
        val element = doc.createElement("DeliveryPartyDetails")
        parent.appendChild(element)

        addElement(doc, element, "DeliveryPartyIdentifier", details.deliveryPartyIdentifier)
        details.deliveryOrganisationName?.forEach {
            addElement(doc, element, "DeliveryOrganisationName", it)
        }
        details.deliveryOrganisationDepartment?.forEach {
            addElement(doc, element, "DeliveryOrganisationDepartment", it)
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

        details.deliveryStreetName?.forEach {
            addElement(doc, element, "DeliveryStreetName", it)
        }
        details.deliveryTownName?.let {
            addElement(doc, element, "DeliveryTownName", it)
        }
        details.deliveryPostCodeIdentifier?.let {
            addElement(doc, element, "DeliveryPostCodeIdentifier", it)
        }
        details.deliveryCountryCode?.let {
            addElement(doc, element, "CountryCode", it)
        }
        details.deliveryCountryName?.let {
            addElement(doc, element, "CountryName", it)
        }
        details.deliveryPostOfficeBoxIdentifier?.let {
            addElement(doc, element, "DeliveryPostOfficeBoxIdentifier", it)
        }
    }

    private fun addDeliveryCommunicationDetails(doc: Document, parent: Element, details: DeliveryCommunicationDetails) {
        val element = doc.createElement("DeliveryCommunicationDetails")
        parent.appendChild(element)

        details.deliveryPhoneNumberIdentifier?.let {
            addElement(doc, element, "DeliveryPhoneNumberIdentifier", it)
        }
        details.deliveryFaxNumberIdentifier?.let {
            addElement(doc, element, "DeliveryFaxNumberIdentifier", it)
        }
        details.deliveryEmailaddressIdentifier?.let {
            addElement(doc, element, "DeliveryEmailaddressIdentifier", it)
        }
        details.deliveryWebaddressIdentifier?.let {
            addElement(doc, element, "DeliveryWebaddressIdentifier", it)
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
        details.deliveryNoteIdentifier?.let {
            addElement(doc, element, "DeliveryNoteIdentifier", it)
        }
        details.modeOfTransportIdentifier?.let {
            addElement(doc, element, "ModeOfTransportIdentifier", it)
        }
        details.carrierName?.let {
            addElement(doc, element, "CarrierName", it)
        }
        details.vesselName?.let {
            addElement(doc, element, "VesselName", it)
        }
        details.locationIdentifier?.let {
            addElement(doc, element, "LocationIdentifier", it)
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
        details.manufacturerPartyDetails?.let {
            addManufacturerPartyDetails(doc, element, it)
        }
        details.manufacturerArticleIdentifier?.let {
            addElement(doc, element, "ManufacturerArticleIdentifier", it)
        }
        details.manufacturerOrderIdentifier?.let {
            addElement(doc, element, "ManufacturerOrderIdentifier", it)
        }
        details.packageDetails?.let {
            addPackageDetails(doc, element, it)
        }
    }

    private fun addDeliveryPeriodDetails(doc: Document, parent: Element, details: DeliveryPeriodDetails) {
        val element = doc.createElement("DeliveryPeriodDetails")
        parent.appendChild(element)

        addDateElement(doc, element, "StartDate", details.startDate)
        addDateElement(doc, element, "EndDate", details.endDate)
    }

    private fun addShipmentPartyDetails(doc: Document, parent: Element, details: ShipmentPartyDetails) {
        val element = doc.createElement("ShipmentPartyDetails")
        parent.appendChild(element)

        details.shipmentPartyIdentifier?.let {
            addElement(doc, element, "ShipmentPartyIdentifier", it)
        }
        details.shipmentPartyName?.let {
            addElement(doc, element, "ShipmentPartyName", it)
        }
    }

    private fun addManufacturerPartyDetails(doc: Document, parent: Element, details: ManufacturerPartyDetails) {
        val element = doc.createElement("ManufacturerPartyDetails")
        parent.appendChild(element)

        details.manufacturerIdentifier?.let {
            addElement(doc, element, "ManufacturerIdentifier", it)
        }
        details.manufacturerName?.let {
            addElement(doc, element, "ManufacturerName", it)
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
        details.packageWeight?.let {
            addElement(doc, element, "PackageWeight", it.toPlainString())
        }
        details.packageNetWeight?.let {
            addElement(doc, element, "PackageNetWeight", it.toPlainString())
        }
        details.packageVolume?.let {
            addElement(doc, element, "PackageVolume", it.toPlainString())
        }
    }

    private fun addAnyPartyDetails(doc: Document, parent: Element, details: AnyPartyDetails) {
        val element = doc.createElement("AnyPartyDetails")
        parent.appendChild(element)

        addElement(doc, element, "AnyPartyText", details.anyPartyText)
        details.anyPartyIdentifier?.let {
            addElement(doc, element, "AnyPartyIdentifier", it)
        }
        details.anyPartyOrganisationName?.forEach {
            addElement(doc, element, "AnyPartyOrganisationName", it)
        }
        details.anyPartyOrganisationDepartment?.forEach {
            addElement(doc, element, "AnyPartyOrganisationDepartment", it)
        }
        details.anyPartyCode?.let {
            addElement(doc, element, "AnyPartyCode", it)
        }
        details.anyPartyPostalAddressDetails?.let {
            addAnyPartyPostalAddressDetails(doc, element, it)
        }
    }

    private fun addAnyPartyPostalAddressDetails(doc: Document, parent: Element, details: AnyPartyPostalAddressDetails) {
        val element = doc.createElement("AnyPartyPostalAddressDetails")
        parent.appendChild(element)

        details.anyPartyStreetName?.forEach {
            addElement(doc, element, "AnyPartyStreetName", it)
        }
        details.anyPartyTownName?.let {
            addElement(doc, element, "AnyPartyTownName", it)
        }
        details.anyPartyPostCodeIdentifier?.let {
            addElement(doc, element, "AnyPartyPostCodeIdentifier", it)
        }
        details.anyPartyCountryCode?.let {
            addElement(doc, element, "AnyPartyCountryCode", it)
        }
        details.anyPartyCountryName?.let {
            addElement(doc, element, "AnyPartyCountryName", it)
        }
    }

    private fun addInvoiceDetails(doc: Document, parent: Element, details: InvoiceDetails, currency: String) {
        val element = doc.createElement("InvoiceDetails")
        parent.appendChild(element)

        // XSD strict order
        addElement(doc, element, "InvoiceTypeCode", details.invoiceTypeCode)
        details.invoiceTypeCodeUN?.let {
            addElement(doc, element, "InvoiceTypeCodeUN", it)
        }
        addElement(doc, element, "InvoiceTypeText", details.invoiceTypeText)
        details.invoiceClassification?.let {
            addElement(doc, element, "InvoiceClassification", it)
        }
        addElement(doc, element, "OriginCode", details.originCode)
        details.originText?.let {
            addElement(doc, element, "OriginText", it)
        }
        details.invoicedObjectID?.let {
            addElement(doc, element, "InvoicedObjectID", it)
        }
        addElement(doc, element, "InvoiceNumber", details.invoiceNumber)
        addDateElement(doc, element, "InvoiceDate", details.invoiceDate)
        details.originalInvoiceNumber?.let {
            addElement(doc, element, "OriginalInvoiceNumber", it)
        }
        details.originalInvoiceDate?.let {
            addDateElement(doc, element, "OriginalInvoiceDate", it)
        }
        details.originalInvoiceReference?.forEach {
            addOriginalInvoiceReference(doc, element, it)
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
        details.orderDate?.let {
            addDateElement(doc, element, "OrderDate", it)
        }
        details.ordererName?.let {
            addElement(doc, element, "OrdererName", it)
        }
        details.salesPersonName?.let {
            addElement(doc, element, "SalesPersonName", it)
        }
        details.orderConfirmationIdentifier?.let {
            addElement(doc, element, "OrderConfirmationIdentifier", it)
        }
        details.orderConfirmationDate?.let {
            addDateElement(doc, element, "OrderConfirmationDate", it)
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
        details.definitionDetails?.forEach {
            addDefinitionDetails(doc, element, it)
        }
        details.rowsTotalVatExcludedAmount?.let {
            addAmountElement(doc, element, "RowsTotalVatExcludedAmount", it.toPlainString(), currency)
        }
        details.discountsTotalVatExcludedAmount?.let {
            addAmountElement(doc, element, "DiscountsTotalVatExcludedAmount", it.toPlainString(), currency)
        }
        details.chargesTotalVatExcludedAmount?.let {
            addAmountElement(doc, element, "ChargesTotalVatExcludedAmount", it.toPlainString(), currency)
        }
        details.invoiceTotalVatExcludedAmount?.let {
            addAmountElement(doc, element, "InvoiceTotalVatExcludedAmount", it.toPlainString(), currency)
        }
        details.invoiceTotalVatAmount?.let {
            addAmountElement(doc, element, "InvoiceTotalVatAmount", it.toPlainString(), currency)
        }
        details.invoiceTotalVatAccountingAmount?.let {
            addAmountElement(doc, element, "InvoiceTotalVatAccountingAmount", it.toPlainString(), currency)
        }
        addAmountElement(doc, element, "InvoiceTotalVatIncludedAmount", details.invoiceTotalVatIncludedAmount.toPlainString(), currency)
        details.invoiceTotalRoundoffAmount?.let {
            addAmountElement(doc, element, "InvoiceTotalRoundoffAmount", it.toPlainString(), currency)
        }
        details.invoicePaidAmount?.let {
            addAmountElement(doc, element, "InvoicePaidAmount", it.toPlainString(), currency)
        }
        details.exchangeRate?.let {
            addElement(doc, element, "ExchangeRate", it.toPlainString())
        }
        details.otherCurrencyAmountVatExcludedAmount?.let {
            addAmountElement(doc, element, "OtherCurrencyAmountVatExcludedAmount", it.toPlainString(), currency)
        }
        details.otherCurrencyAmountVatIncludedAmount?.let {
            addAmountElement(doc, element, "OtherCurrencyAmountVatIncludedAmount", it.toPlainString(), currency)
        }
        details.creditLimitAmount?.let {
            addAmountElement(doc, element, "CreditLimitAmount", it.toPlainString(), currency)
        }
        details.creditInterestPercent?.let {
            addPercentageElement(doc, element, "CreditInterestPercent", it.toPlainString())
        }
        details.operationLimitAmount?.let {
            addAmountElement(doc, element, "OperationLimitAmount", it.toPlainString(), currency)
        }
        details.monthlyAmount?.let {
            addAmountElement(doc, element, "MonthlyAmount", it.toPlainString(), currency)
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
        details.vatSpecificationDetails?.forEach {
            addVatSpecificationDetails(doc, element, it, currency)
        }
        details.invoiceFreeText?.forEach {
            addElement(doc, element, "InvoiceFreeText", it)
        }
        details.invoiceVatFreeText?.let {
            addElement(doc, element, "InvoiceVatFreeText", it)
        }
        details.paymentTermsDetails?.forEach {
            addPaymentTermsDetails(doc, element, it, currency)
        }
        details.discountDetails?.forEach {
            addDiscountDetails(doc, element, it, currency)
        }
        details.chargeDetails?.forEach {
            addChargeDetails(doc, element, it, currency)
        }
        details.tenderReference?.let {
            addElement(doc, element, "TenderReference", it)
        }
    }

    private fun addOriginalInvoiceReference(doc: Document, parent: Element, details: OriginalInvoiceReference) {
        val element = doc.createElement("OriginalInvoiceReference")
        parent.appendChild(element)

        details.invoiceNumber?.let {
            addElement(doc, element, "InvoiceNumber", it)
        }
        details.invoiceDate?.let {
            addDateElement(doc, element, "InvoiceDate", it)
        }
    }

    private fun addDefinitionDetails(doc: Document, parent: Element, details: DefinitionDetails) {
        val element = doc.createElement("DefinitionDetails")
        parent.appendChild(element)

        val headerElement = doc.createElement("DefinitionHeaderText")
        headerElement.setAttribute("DefinitionCode", details.definitionCode)
        headerElement.textContent = details.definitionHeaderText
        element.appendChild(headerElement)

        details.definitionValue?.let {
            addElement(doc, element, "DefinitionValue", it)
        }
    }

    private fun addVatSpecificationDetails(doc: Document, parent: Element, details: VatSpecificationDetails, currency: String) {
        val element = doc.createElement("VatSpecificationDetails")
        parent.appendChild(element)

        addAmountElement(doc, element, "VatBaseAmount", details.vatBaseAmount.toPlainString(), currency)
        addPercentageElement(doc, element, "VatRatePercent", details.vatRatePercent.toPlainString())
        addAmountElement(doc, element, "VatRateAmount", details.vatRateAmount.toPlainString(), currency)
        details.vatFreeText?.let {
            addElement(doc, element, "VatFreeText", it)
        }
        details.vatCode?.let {
            addElement(doc, element, "VatCode", it)
        }
    }

    private fun addPaymentTermsDetails(doc: Document, parent: Element, details: PaymentTermsDetails, currency: String) {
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
            addAmountElement(doc, element, "CashDiscountBaseAmount", it.toPlainString(), currency)
        }
        details.cashDiscountPercent?.let {
            addPercentageElement(doc, element, "CashDiscountPercent", it.toPlainString())
        }
        details.cashDiscountAmount?.let {
            addAmountElement(doc, element, "CashDiscountAmount", it.toPlainString(), currency)
        }
        details.cashDiscountVatAmount?.let {
            addAmountElement(doc, element, "CashDiscountVatAmount", it.toPlainString(), currency)
        }
        details.cashDiscountIncludingVatAmount?.let {
            addAmountElement(doc, element, "CashDiscountIncludingVatAmount", it.toPlainString(), currency)
        }
        details.paymentOverDueFineDetails?.forEach {
            addPaymentOverDueFineDetails(doc, element, it, currency)
        }
    }

    private fun addPaymentOverDueFineDetails(doc: Document, parent: Element, details: PaymentOverDueFineDetails, currency: String) {
        val element = doc.createElement("PaymentOverDueFineDetails")
        parent.appendChild(element)

        details.paymentOverDueFineFreeText?.let {
            addElement(doc, element, "PaymentOverDueFineFreeText", it)
        }
        details.paymentOverDueFinePercent?.let {
            addPercentageElement(doc, element, "PaymentOverDueFinePercent", it.toPlainString())
        }
        details.paymentOverDueFineAmount?.let {
            addAmountElement(doc, element, "PaymentOverDueFineAmount", it.toPlainString(), currency)
        }
    }

    private fun addDiscountDetails(doc: Document, parent: Element, details: DiscountDetails, currency: String) {
        val element = doc.createElement("DiscountDetails")
        parent.appendChild(element)

        details.freeText?.let {
            addElement(doc, element, "FreeText", it)
        }
        details.baseAmount?.let {
            addAmountElement(doc, element, "BaseAmount", it.toPlainString(), currency)
        }
        details.percent?.let {
            addPercentageElement(doc, element, "Percent", it.toPlainString())
        }
        details.amount?.let {
            addAmountElement(doc, element, "Amount", it.toPlainString(), currency)
        }
        details.vatPercent?.let {
            addPercentageElement(doc, element, "VatPercent", it.toPlainString())
        }
        details.vatAmount?.let {
            addAmountElement(doc, element, "VatAmount", it.toPlainString(), currency)
        }
        details.amountIncludingVat?.let {
            addAmountElement(doc, element, "AmountIncludingVat", it.toPlainString(), currency)
        }
    }

    private fun addChargeDetails(doc: Document, parent: Element, details: ChargeDetails, currency: String) {
        val element = doc.createElement("ChargeDetails")
        parent.appendChild(element)

        details.freeText?.let {
            addElement(doc, element, "FreeText", it)
        }
        details.baseAmount?.let {
            addAmountElement(doc, element, "BaseAmount", it.toPlainString(), currency)
        }
        details.percent?.let {
            addPercentageElement(doc, element, "Percent", it.toPlainString())
        }
        details.amount?.let {
            addAmountElement(doc, element, "Amount", it.toPlainString(), currency)
        }
        details.vatPercent?.let {
            addPercentageElement(doc, element, "VatPercent", it.toPlainString())
        }
        details.vatAmount?.let {
            addAmountElement(doc, element, "VatAmount", it.toPlainString(), currency)
        }
        details.amountIncludingVat?.let {
            addAmountElement(doc, element, "AmountIncludingVat", it.toPlainString(), currency)
        }
    }

    private fun addPaymentCardInfo(doc: Document, parent: Element, details: PaymentCardInfo) {
        val element = doc.createElement("PaymentCardInfo")
        parent.appendChild(element)

        addElement(doc, element, "PrimaryAccountNumber", details.primaryAccountNumber)
        details.cardHolderName?.let {
            addElement(doc, element, "CardHolderName", it)
        }
    }

    private fun addDirectDebitInfo(doc: Document, parent: Element, details: DirectDebitInfo) {
        val element = doc.createElement("DirectDebitInfo")
        parent.appendChild(element)

        addElement(doc, element, "DirectDebitServiceReference", details.directDebitServiceReference)
        addDateElement(doc, element, "DirectDebitDate", details.directDebitDate)
    }

    private fun addPaymentStatusDetails(doc: Document, parent: Element, details: PaymentStatusDetails) {
        val element = doc.createElement("PaymentStatusDetails")
        parent.appendChild(element)

        addElement(doc, element, "PaymentStatusCode", details.paymentStatusCode)
    }

    private fun addPartialPaymentDetails(doc: Document, parent: Element, details: PartialPaymentDetails, currency: String) {
        val element = doc.createElement("PartialPaymentDetails")
        parent.appendChild(element)

        addAmountElement(doc, element, "PaidAmount", details.paidAmount.toPlainString(), currency)
        details.paidVatExcludedAmount?.let {
            addAmountElement(doc, element, "PaidVatExcludedAmount", it.toPlainString(), currency)
        }
        details.unPaidAmount?.let {
            addAmountElement(doc, element, "UnPaidAmount", it.toPlainString(), currency)
        }
        details.unPaidVatExcludedAmount?.let {
            addAmountElement(doc, element, "UnPaidVatExcludedAmount", it.toPlainString(), currency)
        }
        details.interestPercent?.let {
            addPercentageElement(doc, element, "InterestPercent", it.toPlainString())
        }
        details.invoiceDueDate?.let {
            addDateElement(doc, element, "InvoiceDueDate", it)
        }
        details.paymentDate?.let {
            addDateElement(doc, element, "PaymentDate", it)
        }
    }

    private fun addFactoringAgreementDetails(doc: Document, parent: Element, details: FactoringAgreementDetails) {
        val element = doc.createElement("FactoringAgreementDetails")
        parent.appendChild(element)

        addElement(doc, element, "FactoringAgreementIdentifier", details.factoringAgreementIdentifier)
        details.transmitterPartyIdentifier?.let {
            addElement(doc, element, "TransmitterPartyIdentifier", it)
        }
        details.transmitterContactPersonName?.let {
            addElement(doc, element, "TransmitterContactPersonName", it)
        }
        details.transmitterContactPersonFunction?.let {
            addElement(doc, element, "TransmitterContactPersonFunction", it)
        }
        details.transmitterContactPersonDepartment?.let {
            addElement(doc, element, "TransmitterContactPersonDepartment", it)
        }
        details.factoringFreeText?.let {
            addElement(doc, element, "FactoringFreeText", it)
        }
        details.factoringTypeCode?.let {
            addElement(doc, element, "FactoringTypeCode", it)
        }
        details.factoringTypeText?.let {
            addElement(doc, element, "FactoringTypeText", it)
        }
    }

    // Continue with InvoiceRow in next part...
    private fun addInvoiceRow(doc: Document, parent: Element, row: InvoiceRow, currency: String) {
        val element = doc.createElement("InvoiceRow")
        parent.appendChild(element)

        row.articleIdentifier?.let {
            addElement(doc, element, "ArticleIdentifier", it)
        }
        row.articleGroupIdentifier?.let {
            addElement(doc, element, "ArticleGroupIdentifier", it)
        }
        addElement(doc, element, "ArticleName", row.articleName)
        row.articleDescription?.forEach {
            addElement(doc, element, "ArticleDescription", it)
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
        row.discountedUnitPrice?.let {
            addElement(doc, element, "DiscountedUnitPrice", it)
        }
        row.unitCode?.let {
            addElement(doc, element, "UnitCode", it)
        }
        row.orderedQuantity?.let {
            addElement(doc, element, "OrderedQuantity", it.toPlainString())
        }
        addElement(doc, element, "DeliveredQuantity", row.deliveredQuantity.toPlainString())
        row.confirmedQuantity?.let {
            addElement(doc, element, "ConfirmedQuantity", it.toPlainString())
        }
        row.packagedQuantity?.let {
            addElement(doc, element, "PackagedQuantity", it.toPlainString())
        }
        row.materialAmount?.let {
            addAmountElement(doc, element, "MaterialAmount", it.toPlainString(), currency)
        }
        row.operationAmount?.let {
            addAmountElement(doc, element, "OperationAmount", it.toPlainString(), currency)
        }
        row.transportAmount?.let {
            addAmountElement(doc, element, "TransportAmount", it.toPlainString(), currency)
        }
        addAmountElement(doc, element, "UnitPriceAmount", row.unitPriceAmount.toPlainString(), currency)
        row.unitPriceDiscountAmount?.let {
            addAmountElement(doc, element, "UnitPriceDiscountAmount", it.toPlainString(), currency)
        }
        row.unitPriceNetAmount?.let {
            addAmountElement(doc, element, "UnitPriceNetAmount", it.toPlainString(), currency)
        }
        row.unitPriceVatIncludedAmount?.let {
            addAmountElement(doc, element, "UnitPriceVatIncludedAmount", it.toPlainString(), currency)
        }
        row.unitPriceBaseQuantity?.let {
            addElement(doc, element, "UnitPriceBaseQuantity", it.toPlainString())
        }

        // Add all other row fields following XSD order...
        row.rowIdentifier?.let {
            addElement(doc, element, "RowIdentifier", it)
        }
        row.rowIdentifierUrlText?.let {
            addElement(doc, element, "RowIdentifierUrlText", it)
        }
        row.rowIdentifierDate?.let {
            addDateElement(doc, element, "RowIdentifierDate", it)
        }
        row.rowOrderPositionIdentifier?.let {
            addElement(doc, element, "RowOrderPositionIdentifier", it)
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
        row.rowBuyerReferenceIdentifier?.let {
            addElement(doc, element, "RowBuyerReferenceIdentifier", it)
        }
        row.rowProjectReferenceIdentifier?.let {
            addElement(doc, element, "RowProjectReferenceIdentifier", it)
        }
        row.rowOriginalInvoiceIdentifier?.let {
            addElement(doc, element, "RowOriginalInvoiceIdentifier", it)
        }
        row.rowOriginalInvoiceDate?.let {
            addDateElement(doc, element, "RowOriginalInvoiceDate", it)
        }
        row.rowActionCode?.let {
            addElement(doc, element, "RowActionCode", it)
        }
        row.rowDefinitionDetails?.forEach {
            addRowDefinitionDetails(doc, element, it)
        }
        row.rowSellerAccountText?.let {
            addElement(doc, element, "RowSellerAccountText", it)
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
        row.rowDeliveryDate?.let {
            addDateElement(doc, element, "RowDeliveryDate", it)
        }
        row.rowQuotationReference?.let {
            addElement(doc, element, "RowQuotationReference", it)
        }
        row.rowAgreementIdentifier?.let {
            addElement(doc, element, "RowAgreementIdentifier", it)
        }
        row.rowRequestOfQuotationIdentifier?.let {
            addElement(doc, element, "RowRequestOfQuotationIdentifier", it)
        }
        row.rowAgreementDate?.let {
            addDateElement(doc, element, "RowAgreementDate", it)
        }

        // Manufacturing and delivery fields
        row.rowManufacturerIdentifier?.let {
            addElement(doc, element, "RowManufacturerIdentifier", it)
        }
        row.rowManufacturerArticleIdentifier?.let {
            addElement(doc, element, "RowManufacturerArticleIdentifier", it)
        }
        row.rowManufacturerOrderIdentifier?.let {
            addElement(doc, element, "RowManufacturerOrderIdentifier", it)
        }
        row.rowManufacturerSerialNumberIdentifier?.let {
            addElement(doc, element, "RowManufacturerSerialNumberIdentifier", it)
        }
        row.rowManufacturerGoodsReceiptIdentifier?.let {
            addElement(doc, element, "RowManufacturerGoodsReceiptIdentifier", it)
        }
        row.rowManufacturerGoodsReceiptDate?.let {
            addDateElement(doc, element, "RowManufacturerGoodsReceiptDate", it)
        }
        row.rowCountryOfOrigin?.let {
            addElement(doc, element, "RowCountryOfOrigin", it)
        }
        row.rowCustomsInfoText?.let {
            addElement(doc, element, "RowCustomsInfoText", it)
        }
        row.rowCountryOfDestinationName?.let {
            addElement(doc, element, "RowCountryOfDestinationName", it)
        }
        row.rowPlaceOfDischarge?.let {
            addElement(doc, element, "RowPlaceOfDischarge", it)
        }
        row.rowFinalDestinationName?.let {
            addElement(doc, element, "RowFinalDestinationName", it)
        }
        row.rowTerminalAddressText?.let {
            addElement(doc, element, "RowTerminalAddressText", it)
        }
        row.rowWaybillIdentifier?.let {
            addElement(doc, element, "RowWaybillIdentifier", it)
        }
        row.rowWaybillTypeCode?.let {
            addElement(doc, element, "RowWaybillTypeCode", it)
        }
        row.rowClearanceIdentifier?.let {
            addElement(doc, element, "RowClearanceIdentifier", it)
        }
        row.rowDeliveryNoteIdentifier?.let {
            addElement(doc, element, "RowDeliveryNoteIdentifier", it)
        }
        row.rowRegistrationNumberIdentifier?.let {
            addElement(doc, element, "RowRegistrationNumberIdentifier", it)
        }
        row.rowControllerIdentifier?.let {
            addElement(doc, element, "RowControllerIdentifier", it)
        }
        row.rowControllerName?.let {
            addElement(doc, element, "RowControllerName", it)
        }
        row.rowControlDate?.let {
            addDateElement(doc, element, "RowControlDate", it)
        }

        // Pricing and VAT fields
        row.rowAveragePrice?.let {
            addAmountElement(doc, element, "RowAveragePriceAmount", it.toPlainString(), currency)
        }
        row.rowDiscountPercent?.let {
            addPercentageElement(doc, element, "RowDiscountPercent", it.toPlainString())
        }
        row.rowDiscountAmount?.let {
            addAmountElement(doc, element, "RowDiscountAmount", it.toPlainString(), currency)
        }
        row.rowDiscountBaseAmount?.let {
            addAmountElement(doc, element, "RowDiscountBaseAmount", it.toPlainString(), currency)
        }
        row.rowDiscountTypeCode?.let {
            addElement(doc, element, "RowDiscountTypeCode", it)
        }
        row.rowDiscountTypeText?.let {
            addElement(doc, element, "RowDiscountTypeText", it)
        }
        row.rowProgressiveDiscountDetails?.forEach {
            addRowProgressiveDiscountDetails(doc, element, it, currency)
        }
        row.rowChargePercent?.let {
            addPercentageElement(doc, element, "RowChargePercent", it.toPlainString())
        }
        row.rowChargeAmount?.let {
            addAmountElement(doc, element, "RowChargeAmount", it.toPlainString(), currency)
        }
        row.rowChargeBaseAmount?.let {
            addAmountElement(doc, element, "RowChargeBaseAmount", it.toPlainString(), currency)
        }
        row.rowChargeTypeCode?.let {
            addElement(doc, element, "RowChargeTypeCode", it)
        }
        row.rowChargeTypeText?.let {
            addElement(doc, element, "RowChargeTypeText", it)
        }

        addPercentageElement(doc, element, "RowVatRatePercent", row.rowVatRatePercent.toPlainString())
        addAmountElement(doc, element, "RowVatAmount", row.rowVatAmount.toPlainString(), currency)
        row.rowVatCode?.let {
            addElement(doc, element, "RowVatCode", it)
        }
        addAmountElement(doc, element, "RowVatExcludedAmount", row.rowVatExcludedAmount.toPlainString(), currency)
        addAmountElement(doc, element, "RowAmount", row.rowAmount.toPlainString(), currency)

        row.rowTransactionReasonCode?.let {
            addElement(doc, element, "RowTransactionReasonCode", it)
        }
        row.rowTransactionReasonText?.let {
            addElement(doc, element, "RowTransactionReasonText", it)
        }
        // RowTransactionDetails would go here if implemented
        row.rowFreeText?.forEach {
            addElement(doc, element, "RowFreeText", it)
        }
        row.rowPositionIdentifier?.let {
            addElement(doc, element, "RowPositionIdentifier", it)
        }
        row.rowDeliveryIdentifierText?.let {
            addElement(doc, element, "RowDeliveryIdentifierText", it)
        }
        row.rowDeliveryIdentifierDate?.let {
            addDateElement(doc, element, "RowDeliveryIdentifierDate", it)
        }

        row.rowOverDuePaymentDetails?.let {
            addRowOverDuePaymentDetails(doc, element, it, currency)
        }
        row.rowAnyPartyDetails?.forEach {
            addRowAnyPartyDetails(doc, element, it)
        }
        row.rowDeliveryDetails?.let {
            addRowDeliveryDetails(doc, element, it)
        }
        row.rowShortProposedAccountIdentifier?.let {
            addElement(doc, element, "RowShortProposedAccountIdentifier", it)
        }
        row.rowNormalProposedAccountText?.let {
            addElement(doc, element, "RowNormalProposedAccountText", it)
        }
        row.rowAccountingObjectCode?.let {
            addElement(doc, element, "RowAccountingObjectCode", it)
        }
        row.rowVatFreeText?.let {
            addElement(doc, element, "RowVatFreeText", it)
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
        row.rowMeasuredQuantity?.let {
            addElement(doc, element, "RowMeasuredQuantity", it.toPlainString())
        }

        row.subInvoiceRow?.forEach {
            addSubInvoiceRow(doc, element, it, currency)
        }
    }

    private fun addRowDefinitionDetails(doc: Document, parent: Element, details: RowDefinitionDetails) {
        val element = doc.createElement("RowDefinitionDetails")
        parent.appendChild(element)

        val headerElement = doc.createElement("RowDefinitionHeaderText")
        headerElement.setAttribute("RowDefinitionCode", details.rowDefinitionCode)
        headerElement.textContent = details.rowDefinitionHeaderText
        element.appendChild(headerElement)

        details.rowDefinitionValue?.let {
            addElement(doc, element, "RowDefinitionValue", it)
        }
    }

    private fun addRowProgressiveDiscountDetails(doc: Document, parent: Element, details: RowProgressiveDiscountDetails, currency: String) {
        val element = doc.createElement("RowProgressiveDiscountDetails")
        parent.appendChild(element)

        details.rowProgressiveDiscountBase?.let {
            addElement(doc, element, "RowProgressiveDiscountBase", it.toPlainString())
        }
        details.rowProgressiveDiscountPercent?.let {
            addPercentageElement(doc, element, "RowProgressiveDiscountPercent", it.toPlainString())
        }
        details.rowProgressiveDiscountAmount?.let {
            addAmountElement(doc, element, "RowProgressiveDiscountAmount", it.toPlainString(), currency)
        }
        details.rowProgressiveDiscountBaseAmount?.let {
            addAmountElement(doc, element, "RowProgressiveDiscountBaseAmount", it.toPlainString(), currency)
        }
    }

    private fun addRowOverDuePaymentDetails(doc: Document, parent: Element, details: RowOverDuePaymentDetails, currency: String) {
        val element = doc.createElement("RowOverDuePaymentDetails")
        parent.appendChild(element)

        details.rowOriginalInvoiceIdentifier?.let {
            addElement(doc, element, "RowOriginalInvoiceIdentifier", it)
        }
        details.rowOriginalInvoiceDate?.let {
            addDateElement(doc, element, "RowOriginalInvoiceDate", it)
        }
        details.rowOriginalDueDate?.let {
            addDateElement(doc, element, "RowOriginalDueDate", it)
        }
        details.rowOriginalInvoiceTotalAmount?.let {
            addAmountElement(doc, element, "RowOriginalInvoiceTotalAmount", it.toPlainString(), currency)
        }
        details.rowOriginalEpiRemittanceInfoIdentifier?.let {
            addElement(doc, element, "RowOriginalEpiRemittanceInfoIdentifier", it)
        }
        details.rowPaidAmount?.let {
            addAmountElement(doc, element, "RowPaidAmount", it.toPlainString(), currency)
        }
        details.rowPaidVatExcludedAmount?.let {
            addAmountElement(doc, element, "RowPaidVatExcludedAmount", it.toPlainString(), currency)
        }
        details.rowUnPaidAmount?.let {
            addAmountElement(doc, element, "RowUnPaidAmount", it.toPlainString(), currency)
        }
        details.rowUnPaidVatExcludedAmount?.let {
            addAmountElement(doc, element, "RowUnPaidVatExcludedAmount", it.toPlainString(), currency)
        }
        details.rowInterestRate?.let {
            addPercentageElement(doc, element, "RowInterestRate", it.toPlainString())
        }
        details.rowInterestPeriodStartDate?.let {
            addDateElement(doc, element, "RowInterestPeriodStartDate", it)
        }
        details.rowInterestPeriodEndDate?.let {
            addDateElement(doc, element, "RowInterestPeriodEndDate", it)
        }
        details.rowInterestPeriodText?.let {
            addElement(doc, element, "RowInterestPeriodText", it)
        }
        details.rowInterestChargeAmount?.let {
            addAmountElement(doc, element, "RowInterestChargeAmount", it.toPlainString(), currency)
        }
        details.rowInterestChargeVatAmount?.let {
            addAmountElement(doc, element, "RowInterestChargeVatAmount", it.toPlainString(), currency)
        }
    }

    private fun addRowAnyPartyDetails(doc: Document, parent: Element, details: RowAnyPartyDetails) {
        val element = doc.createElement("RowAnyPartyDetails")
        parent.appendChild(element)

        addElement(doc, element, "RowAnyPartyText", details.rowAnyPartyText)
        details.rowAnyPartyIdentifier?.let {
            addElement(doc, element, "RowAnyPartyIdentifier", it)
        }
        details.rowAnyPartyOrganisationName?.forEach {
            addElement(doc, element, "RowAnyPartyOrganisationName", it)
        }
        details.rowAnyPartyOrganisationDepartment?.forEach {
            addElement(doc, element, "RowAnyPartyOrganisationDepartment", it)
        }
        details.rowAnyPartyCode?.let {
            addElement(doc, element, "RowAnyPartyCode", it)
        }
    }

    private fun addRowDeliveryDetails(doc: Document, parent: Element, details: RowDeliveryDetails) {
        val element = doc.createElement("RowDeliveryDetails")
        parent.appendChild(element)

        details.rowDeliveryDate?.let {
            addDateElement(doc, element, "RowDeliveryDate", it)
        }
        details.rowDeliveryPeriodDetails?.let {
            addRowDeliveryPeriodDetails(doc, element, it)
        }
        details.rowShipmentPartyDetails?.let {
            addRowShipmentPartyDetails(doc, element, it)
        }
        details.rowDeliveryMethodText?.let {
            addElement(doc, element, "RowDeliveryMethodText", it)
        }
        details.rowDeliveryTermsText?.let {
            addElement(doc, element, "RowDeliveryTermsText", it)
        }
        details.rowDeliveryTermsCode?.let {
            addElement(doc, element, "RowDeliveryTermsCode", it)
        }
        details.rowTerminalAddressText?.let {
            addElement(doc, element, "RowTerminalAddressText", it)
        }
    }

    private fun addRowDeliveryPeriodDetails(doc: Document, parent: Element, details: RowDeliveryPeriodDetails) {
        val element = doc.createElement("RowDeliveryPeriodDetails")
        parent.appendChild(element)

        addDateElement(doc, element, "RowDeliveryPeriodStartDate", details.rowDeliveryPeriodStartDate)
        addDateElement(doc, element, "RowDeliveryPeriodEndDate", details.rowDeliveryPeriodEndDate)
    }

    private fun addRowShipmentPartyDetails(doc: Document, parent: Element, details: RowShipmentPartyDetails) {
        val element = doc.createElement("RowShipmentPartyDetails")
        parent.appendChild(element)

        details.rowShipmentPartyIdentifier?.let {
            addElement(doc, element, "RowShipmentPartyIdentifier", it)
        }
        details.rowShipmentPartyName?.let {
            addElement(doc, element, "RowShipmentPartyName", it)
        }
    }

    private fun addSubInvoiceRow(doc: Document, parent: Element, row: SubInvoiceRow, currency: String) {
        val element = doc.createElement("SubInvoiceRow")
        parent.appendChild(element)

        row.subArticleIdentifier?.let {
            addElement(doc, element, "SubArticleIdentifier", it)
        }
        addElement(doc, element, "SubArticleName", row.subArticleName)
        row.subArticleDescription?.forEach {
            addElement(doc, element, "SubArticleDescription", it)
        }
        row.subUnitCode?.let {
            addElement(doc, element, "SubUnitCode", it)
        }
        addElement(doc, element, "SubDeliveredQuantity", row.subDeliveredQuantity.toPlainString())
        addAmountElement(doc, element, "SubUnitPriceAmount", row.subUnitPriceAmount.toPlainString(), currency)
        row.subRowIdentifier?.let {
            addElement(doc, element, "SubRowIdentifier", it)
        }
        row.subRowPositionIdentifier?.let {
            addElement(doc, element, "SubRowPositionIdentifier", it)
        }
        row.subRowDefinitionDetails?.forEach {
            addSubRowDefinitionDetails(doc, element, it)
        }
        row.subRowDeliveryDate?.let {
            addDateElement(doc, element, "SubRowDeliveryDate", it)
        }
        addPercentageElement(doc, element, "SubRowVatRatePercent", row.subRowVatRatePercent.toPlainString())
        addAmountElement(doc, element, "SubRowVatAmount", row.subRowVatAmount.toPlainString(), currency)
        row.subRowVatCode?.let {
            addElement(doc, element, "SubRowVatCode", it)
        }
        addAmountElement(doc, element, "SubRowVatExcludedAmount", row.subRowVatExcludedAmount.toPlainString(), currency)
        addAmountElement(doc, element, "SubRowAmount", row.subRowAmount.toPlainString(), currency)
        row.subRowDeliveryDetails?.let {
            addSubRowDeliveryDetails(doc, element, it)
        }
        row.subRowFreeText?.forEach {
            addElement(doc, element, "SubRowFreeText", it)
        }
    }

    private fun addSubRowDefinitionDetails(doc: Document, parent: Element, details: SubRowDefinitionDetails) {
        val element = doc.createElement("SubRowDefinitionDetails")
        parent.appendChild(element)

        val headerElement = doc.createElement("SubRowDefinitionHeaderText")
        headerElement.setAttribute("SubRowDefinitionCode", details.subRowDefinitionCode)
        headerElement.textContent = details.subRowDefinitionHeaderText
        element.appendChild(headerElement)

        details.subRowDefinitionValue?.let {
            addElement(doc, element, "SubRowDefinitionValue", it)
        }
    }

    private fun addSubRowDeliveryDetails(doc: Document, parent: Element, details: SubRowDeliveryDetails) {
        val element = doc.createElement("SubRowDeliveryDetails")
        parent.appendChild(element)

        details.subRowDeliveryDate?.let {
            addDateElement(doc, element, "SubRowDeliveryDate", it)
        }
        details.subRowDeliveryPeriodDetails?.let {
            addSubRowDeliveryPeriodDetails(doc, element, it)
        }
    }

    private fun addSubRowDeliveryPeriodDetails(doc: Document, parent: Element, details: SubRowDeliveryPeriodDetails) {
        val element = doc.createElement("SubRowDeliveryPeriodDetails")
        parent.appendChild(element)

        addDateElement(doc, element, "SubRowDeliveryPeriodStartDate", details.subRowDeliveryPeriodStartDate)
        addDateElement(doc, element, "SubRowDeliveryPeriodEndDate", details.subRowDeliveryPeriodEndDate)
    }

    private fun addSpecificationDetails(doc: Document, parent: Element, details: SpecificationDetails, currency: String) {
        val element = doc.createElement("SpecificationDetails")
        parent.appendChild(element)

        details.specificationFreeText?.let {
            addElement(doc, element, "SpecificationFreeText", it)
        }
        details.specificationAmount?.let {
            addAmountElement(doc, element, "SpecificationAmount", it.toPlainString(), currency)
        }
    }

    private fun addEpiDetails(doc: Document, parent: Element, details: EpiDetails, currency: String) {
        val element = doc.createElement("EpiDetails")
        parent.appendChild(element)

        addEpiIdentificationDetails(doc, element, details.epiIdentificationDetails)
        addEpiPartyDetails(doc, element, details.epiPartyDetails)
        addEpiPaymentInstructionDetails(doc, element, details.epiPaymentInstructionDetails, currency)
    }

    private fun addEpiIdentificationDetails(doc: Document, parent: Element, details: EpiIdentificationDetails) {
        val element = doc.createElement("EpiIdentificationDetails")
        parent.appendChild(element)

        addDateElement(doc, element, "EpiDate", details.epiDate)
        addElement(doc, element, "EpiReference", details.epiReference)
        details.epiUrl?.let {
            addElement(doc, element, "EpiUrl", it)
        }
    }

    private fun addEpiPartyDetails(doc: Document, parent: Element, details: EpiPartyDetails) {
        val element = doc.createElement("EpiPartyDetails")
        parent.appendChild(element)

        addEpiBfiPartyDetails(doc, element, details.epiBfiPartyDetails)
        addEpiBeneficiaryPartyDetails(doc, element, details.epiBeneficiaryPartyDetails)
    }

    private fun addEpiBfiPartyDetails(doc: Document, parent: Element, details: EpiBfiPartyDetails) {
        val element = doc.createElement("EpiBfiPartyDetails")
        parent.appendChild(element)

        val bfiElement = doc.createElement("EpiBfiIdentifier")
        bfiElement.setAttribute("IdentificationSchemeName", "BIC")
        bfiElement.textContent = details.epiBfiIdentifier
        element.appendChild(bfiElement)
    }

    private fun addEpiBeneficiaryPartyDetails(doc: Document, parent: Element, details: EpiBeneficiaryPartyDetails) {
        val element = doc.createElement("EpiBeneficiaryPartyDetails")
        parent.appendChild(element)

        addElement(doc, element, "EpiNameAddressDetails", details.epiNameAddressDetails)

        val accountIdElement = doc.createElement("EpiAccountID")
        accountIdElement.setAttribute("IdentificationSchemeName", details.epiAccountID.identificationSchemeName)
        accountIdElement.textContent = details.epiAccountID.value
        element.appendChild(accountIdElement)
    }

    private fun addEpiPaymentInstructionDetails(doc: Document, parent: Element, details: EpiPaymentInstructionDetails, currency: String) {
        val element = doc.createElement("EpiPaymentInstructionDetails")
        parent.appendChild(element)

        addElement(doc, element, "EpiRemittanceInfoIdentifier", details.epiRemittanceInfoIdentifier)
        addAmountElement(doc, element, "EpiInstructedAmount", details.epiInstructedAmount.toPlainString(), currency)

        val chargeElement = doc.createElement("EpiCharge")
        chargeElement.setAttribute("ChargeOption", details.epiCharge)
        element.appendChild(chargeElement)

        addDateElement(doc, element, "EpiDateOptionDate", details.epiDateOptionDate)
        details.epiPaymentMeanCode?.let {
            addElement(doc, element, "EpiPaymentMeanCode", it)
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
        details.attachmentMessageFilename?.let {
            addElement(doc, element, "AttachmentMessageFilename", it)
        }
        details.attachmentMessageContentText?.let {
            addElement(doc, element, "AttachmentMessageContentText", it)
        }
        details.attachmentMessageDetails?.let {
            addElement(doc, element, "AttachmentMessageDetails", it)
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

    // Helper methods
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

    private fun addDateTimeElement(doc: Document, parent: Element, name: String, dateTime: LocalDateTime) {
        val element = doc.createElement(name)
        // xs:dateTime format (ISO 8601)
        element.textContent = dateTime.format(dateTimeFormatter)
        parent.appendChild(element)
    }

    private fun addAmountElement(doc: Document, parent: Element, name: String, value: String, currency: String) {
        val element = doc.createElement(name)
        element.setAttribute("AmountCurrencyIdentifier", currency)
        // Use comma as decimal separator per XSD monetaryAmount pattern
        element.textContent = value.replace(".", ",")
        parent.appendChild(element)
    }

    private fun addPercentageElement(doc: Document, parent: Element, name: String, value: String) {
        val element = doc.createElement(name)
        // XSD percentage pattern: [1-9]?[0-9]{1,2}(,[0-9]{1,3})?
        // Use comma as decimal separator
        element.textContent = value.replace(".", ",")
        parent.appendChild(element)
    }

    private fun documentToString(doc: Document, prettyPrint: Boolean = true): String {
        val transformerFactory = TransformerFactory.newInstance()
        val transformer = transformerFactory.newTransformer()

        if (prettyPrint) {
            transformer.setOutputProperty(OutputKeys.INDENT, "yes")
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2")
        } else {
            transformer.setOutputProperty(OutputKeys.INDENT, "no")
        }

        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8")

        val stringWriter = StringWriter()
        val domSource = DOMSource(doc)
        val streamResult = StreamResult(stringWriter)
        transformer.transform(domSource, streamResult)

        return stringWriter.toString()
    }
}
