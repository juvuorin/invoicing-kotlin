package com.invoicing.finvoice

import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node
import java.io.StringReader
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.xml.parsers.DocumentBuilderFactory
import org.xml.sax.InputSource

/**
 * Parses Finvoice 3.0 XML according to the XSD specification
 */
class FinvoiceXmlParser {

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd")

    fun parse(xml: String): Finvoice {
        val docFactory = DocumentBuilderFactory.newInstance()
        val docBuilder = docFactory.newDocumentBuilder()
        val doc = docBuilder.parse(InputSource(StringReader(xml)))
        doc.documentElement.normalize()

        val rootElement = doc.documentElement
        val version = rootElement.getAttribute("Version") ?: "3.0"

        return Finvoice(
            version = version,
            messageTransmissionDetails = parseOptional(rootElement, "MessageTransmissionDetails") { parseMessageTransmissionDetails(it) },
            sellerPartyDetails = parseRequired(rootElement, "SellerPartyDetails") { parseSellerPartyDetails(it) },
            sellerOrganisationUnitNumber = getOptionalText(rootElement, "SellerOrganisationUnitNumber"),
            sellerSiteCode = getOptionalText(rootElement, "SellerSiteCode"),
            sellerContactPersonName = getOptionalText(rootElement, "SellerContactPersonName"),
            sellerContactPersonFunction = getTextList(rootElement, "SellerContactPersonFunction"),
            sellerContactPersonDepartment = getTextList(rootElement, "SellerContactPersonDepartment"),
            sellerCommunicationDetails = parseOptional(rootElement, "SellerCommunicationDetails") { parseSellerCommunicationDetails(it) },
            sellerInformationDetails = parseOptional(rootElement, "SellerInformationDetails") { parseSellerInformationDetails(it) },
            invoiceSenderPartyDetails = parseOptional(rootElement, "InvoiceSenderPartyDetails") { parseInvoiceSenderPartyDetails(it) },
            invoiceRecipientPartyDetails = parseOptional(rootElement, "InvoiceRecipientPartyDetails") { parseInvoiceRecipientPartyDetails(it) },
            invoiceRecipientOrganisationUnitNumber = getOptionalText(rootElement, "InvoiceRecipientOrganisationUnitNumber"),
            invoiceRecipientSiteCode = getOptionalText(rootElement, "InvoiceRecipientSiteCode"),
            invoiceRecipientContactPersonName = getOptionalText(rootElement, "InvoiceRecipientContactPersonName"),
            invoiceRecipientContactPersonFunction = getTextList(rootElement, "InvoiceRecipientContactPersonFunction"),
            invoiceRecipientContactPersonDepartment = getTextList(rootElement, "InvoiceRecipientContactPersonDepartment"),
            invoiceRecipientLanguageCode = getOptionalText(rootElement, "InvoiceRecipientLanguageCode"),
            invoiceRecipientCommunicationDetails = parseOptional(rootElement, "InvoiceRecipientCommunicationDetails") { parseInvoiceRecipientCommunicationDetails(it) },
            buyerPartyDetails = parseRequired(rootElement, "BuyerPartyDetails") { parseBuyerPartyDetails(it) },
            buyerOrganisationUnitNumber = getOptionalText(rootElement, "BuyerOrganisationUnitNumber"),
            buyerSiteCode = getOptionalText(rootElement, "BuyerSiteCode"),
            buyerContactPersonName = getOptionalText(rootElement, "BuyerContactPersonName"),
            buyerContactPersonFunction = getTextList(rootElement, "BuyerContactPersonFunction"),
            buyerContactPersonDepartment = getTextList(rootElement, "BuyerContactPersonDepartment"),
            buyerCommunicationDetails = parseOptional(rootElement, "BuyerCommunicationDetails") { parseBuyerCommunicationDetails(it) },
            deliveryPartyDetails = parseOptional(rootElement, "DeliveryPartyDetails") { parseDeliveryPartyDetails(it) },
            deliveryOrganisationUnitNumber = getOptionalText(rootElement, "DeliveryOrganisationUnitNumber"),
            deliverySiteCode = getOptionalText(rootElement, "DeliverySiteCode"),
            deliveryContactPersonName = getOptionalText(rootElement, "DeliveryContactPersonName"),
            deliveryContactPersonFunction = getTextList(rootElement, "DeliveryContactPersonFunction"),
            deliveryContactPersonDepartment = getTextList(rootElement, "DeliveryContactPersonDepartment"),
            deliveryCommunicationDetails = parseOptional(rootElement, "DeliveryCommunicationDetails") { parseDeliveryCommunicationDetails(it) },
            deliveryDetails = parseOptional(rootElement, "DeliveryDetails") { parseDeliveryDetails(it) },
            anyPartyDetails = parseList(rootElement, "AnyPartyDetails") { parseAnyPartyDetails(it) },
            invoiceDetails = parseRequired(rootElement, "InvoiceDetails") { parseInvoiceDetails(it) },
            paymentCardInfo = parseOptional(rootElement, "PaymentCardInfo") { parsePaymentCardInfo(it) },
            directDebitInfo = parseOptional(rootElement, "DirectDebitInfo") { parseDirectDebitInfo(it) },
            paymentStatusDetails = parseOptional(rootElement, "PaymentStatusDetails") { parsePaymentStatusDetails(it) },
            partialPaymentDetails = parseList(rootElement, "PartialPaymentDetails") { parsePartialPaymentDetails(it) },
            factoringAgreementDetails = parseOptional(rootElement, "FactoringAgreementDetails") { parseFactoringAgreementDetails(it) },
            virtualBankBarcode = getOptionalText(rootElement, "VirtualBankBarcode"),
            invoiceRows = parseList(rootElement, "InvoiceRow") { parseInvoiceRow(it) } ?: emptyList(),
            specificationDetails = parseOptional(rootElement, "SpecificationDetails") { parseSpecificationDetails(it) },
            epiDetails = parseRequired(rootElement, "EpiDetails") { parseEpiDetails(it) },
            invoiceUrlNameText = getTextList(rootElement, "InvoiceUrlNameText"),
            invoiceUrlText = getTextList(rootElement, "InvoiceUrlText"),
            storageUrlText = getOptionalText(rootElement, "StorageUrlText"),
            layOutIdentifier = getOptionalText(rootElement, "LayOutIdentifier"),
            invoiceSegmentIdentifier = getOptionalText(rootElement, "InvoiceSegmentIdentifier"),
            controlChecksum = getOptionalText(rootElement, "ControlChecksum"),
            messageChecksum = getOptionalText(rootElement, "MessageChecksum"),
            controlStampText = getOptionalText(rootElement, "ControlStampText"),
            acceptanceStampText = getOptionalText(rootElement, "AcceptanceStampText"),
            originalInvoiceFormat = getOptionalText(rootElement, "OriginalInvoiceFormat"),
            attachmentMessageDetails = parseOptional(rootElement, "AttachmentMessageDetails") { parseAttachmentMessageDetails(it) }
        )
    }

    // Parsing methods for each complex type
    private fun parseMessageTransmissionDetails(element: Element): MessageTransmissionDetails {
        return MessageTransmissionDetails(
            messageSenderDetails = parseRequired(element, "MessageSenderDetails") {
                MessageSenderDetails(
                    fromIdentifier = getRequiredText(it, "FromIdentifier"),
                    fromIntermediator = getRequiredText(it, "FromIntermediator")
                )
            },
            messageReceiverDetails = parseRequired(element, "MessageReceiverDetails") {
                MessageReceiverDetails(
                    toIdentifier = getRequiredText(it, "ToIdentifier"),
                    toIntermediator = getRequiredText(it, "ToIntermediator")
                )
            },
            messageDetails = parseRequired(element, "MessageDetails") {
                MessageDetails(
                    messageIdentifier = getRequiredText(it, "MessageIdentifier"),
                    messageTimeStamp = parseDateTime(getRequiredText(it, "MessageTimeStamp")),
                    refToMessageIdentifier = getOptionalText(it, "RefToMessageIdentifier"),
                    implementationCode = getOptionalText(it, "ImplementationCode")
                )
            },
            specificationIdentifier = getOptionalText(element, "SpecificationIdentifier")
        )
    }

    private fun parseSellerPartyDetails(element: Element): SellerPartyDetails {
        return SellerPartyDetails(
            sellerPartyIdentifier = getRequiredText(element, "SellerPartyIdentifier"),
            sellerPartyIdentifierUrlText = getOptionalText(element, "SellerPartyIdentifierUrlText"),
            sellerOrganisationName = getTextList(element, "SellerOrganisationName"),
            sellerOrganisationTradingName = getOptionalText(element, "SellerOrganisationTradingName"),
            sellerOrganisationTaxCode = getOptionalText(element, "SellerOrganisationTaxCode"),
            sellerOrganisationTaxCodeUrlText = getOptionalText(element, "SellerOrganisationTaxCodeUrlText"),
            sellerOrganisationDepartment = getTextList(element, "SellerOrganisationDepartment"),
            sellerCode = getTextList(element, "SellerCode"),
            sellerPostalAddressDetails = parseOptional(element, "SellerPostalAddressDetails") { parseSellerPostalAddressDetails(it) }
        )
    }

    private fun parseSellerPostalAddressDetails(element: Element): SellerPostalAddressDetails {
        return SellerPostalAddressDetails(
            sellerStreetName = getTextList(element, "SellerStreetName"),
            sellerTownName = getOptionalText(element, "SellerTownName"),
            sellerPostCodeIdentifier = getOptionalText(element, "SellerPostCodeIdentifier"),
            sellerCountryCode = getOptionalText(element, "CountryCode"),
            sellerCountryName = getOptionalText(element, "CountryName"),
            sellerCountrySubdivision = getOptionalText(element, "CountrySubdivision"),
            sellerPostOfficeBoxIdentifier = getOptionalText(element, "SellerPostOfficeBoxIdentifier")
        )
    }

    private fun parseSellerCommunicationDetails(element: Element): SellerCommunicationDetails {
        return SellerCommunicationDetails(
            sellerPhoneNumberIdentifier = getOptionalText(element, "SellerPhoneNumberIdentifier"),
            sellerFaxNumberIdentifier = getOptionalText(element, "SellerFaxNumberIdentifier"),
            sellerEmailaddressIdentifier = getOptionalText(element, "SellerEmailaddressIdentifier"),
            sellerWebaddressIdentifier = getOptionalText(element, "SellerWebaddressIdentifier")
        )
    }

    private fun parseSellerInformationDetails(element: Element): SellerInformationDetails {
        return SellerInformationDetails(
            sellerOfficialPostalAddressDetails = parseOptional(element, "SellerOfficialPostalAddressDetails") { parseSellerOfficialPostalAddressDetails(it) },
            sellerHomeTownName = getOptionalText(element, "SellerHomeTownName"),
            sellerVatRegistrationText = getOptionalText(element, "SellerVatRegistrationText"),
            sellerVatRegistrationDate = getOptionalDate(element, "SellerVatRegistrationDate"),
            sellerTaxRegistrationText = getOptionalText(element, "SellerTaxRegistrationText"),
            sellerPhoneNumber = getOptionalText(element, "SellerPhoneNumber"),
            sellerFaxNumber = getOptionalText(element, "SellerFaxNumber"),
            sellerCommonEmailaddressIdentifier = getOptionalText(element, "SellerCommonEmailaddressIdentifier"),
            sellerWebaddressIdentifier = getOptionalText(element, "SellerWebaddressIdentifier"),
            sellerFreeText = getTextList(element, "SellerFreeText"),
            sellerAccountDetails = parseList(element, "SellerAccountDetails") { parseSellerAccountDetails(it) }
        )
    }

    private fun parseSellerOfficialPostalAddressDetails(element: Element): SellerOfficialPostalAddressDetails {
        return SellerOfficialPostalAddressDetails(
            sellerOfficialStreetName = getTextList(element, "SellerOfficialStreetName"),
            sellerOfficialTownName = getOptionalText(element, "SellerOfficialTownName"),
            sellerOfficialPostCodeIdentifier = getOptionalText(element, "SellerOfficialPostCodeIdentifier"),
            sellerOfficialCountryCode = getOptionalText(element, "SellerOfficialCountryCode"),
            sellerOfficialCountryName = getOptionalText(element, "SellerOfficialCountryName"),
            sellerOfficialPostOfficeBoxIdentifier = getOptionalText(element, "SellerOfficialPostOfficeBoxIdentifier")
        )
    }

    private fun parseSellerAccountDetails(element: Element): SellerAccountDetails {
        val accountIdElement = getElement(element, "SellerAccountID")!!
        return SellerAccountDetails(
            sellerAccountID = SellerAccountID(
                value = accountIdElement.textContent.trim(),
                identificationSchemeName = accountIdElement.getAttribute("IdentificationSchemeName")
            ),
            sellerBic = getOptionalText(element, "SellerBic")
        )
    }

    private fun parseInvoiceSenderPartyDetails(element: Element): InvoiceSenderPartyDetails {
        return InvoiceSenderPartyDetails(
            invoiceSenderPartyIdentifier = getRequiredText(element, "InvoiceSenderPartyIdentifier"),
            invoiceSenderOrganisationName = getTextList(element, "InvoiceSenderOrganisationName"),
            invoiceSenderCode = getOptionalText(element, "InvoiceSenderCode")
        )
    }

    private fun parseInvoiceRecipientPartyDetails(element: Element): InvoiceRecipientPartyDetails {
        return InvoiceRecipientPartyDetails(
            invoiceRecipientPartyIdentifier = getRequiredText(element, "InvoiceRecipientPartyIdentifier"),
            invoiceRecipientOrganisationName = getTextList(element, "InvoiceRecipientOrganisationName"),
            invoiceRecipientDepartment = getTextList(element, "InvoiceRecipientDepartment"),
            invoiceRecipientCode = getOptionalText(element, "InvoiceRecipientCode"),
            invoiceRecipientPostalAddressDetails = parseOptional(element, "InvoiceRecipientPostalAddressDetails") { parseInvoiceRecipientPostalAddressDetails(it) }
        )
    }

    private fun parseInvoiceRecipientPostalAddressDetails(element: Element): InvoiceRecipientPostalAddressDetails {
        return InvoiceRecipientPostalAddressDetails(
            invoiceRecipientStreetName = getTextList(element, "InvoiceRecipientStreetName"),
            invoiceRecipientTownName = getOptionalText(element, "InvoiceRecipientTownName"),
            invoiceRecipientPostCodeIdentifier = getOptionalText(element, "InvoiceRecipientPostCodeIdentifier"),
            invoiceRecipientCountryCode = getOptionalText(element, "InvoiceRecipientCountryCode"),
            invoiceRecipientCountryName = getOptionalText(element, "InvoiceRecipientCountryName"),
            invoiceRecipientPostOfficeBoxIdentifier = getOptionalText(element, "InvoiceRecipientPostOfficeBoxIdentifier")
        )
    }

    private fun parseInvoiceRecipientCommunicationDetails(element: Element): InvoiceRecipientCommunicationDetails {
        return InvoiceRecipientCommunicationDetails(
            invoiceRecipientPhoneNumberIdentifier = getOptionalText(element, "InvoiceRecipientPhoneNumberIdentifier"),
            invoiceRecipientFaxNumberIdentifier = getOptionalText(element, "InvoiceRecipientFaxNumberIdentifier"),
            invoiceRecipientEmailaddressIdentifier = getOptionalText(element, "InvoiceRecipientEmailaddressIdentifier"),
            invoiceRecipientWebaddressIdentifier = getOptionalText(element, "InvoiceRecipientWebaddressIdentifier")
        )
    }

    private fun parseBuyerPartyDetails(element: Element): BuyerPartyDetails {
        return BuyerPartyDetails(
            buyerPartyIdentifier = getRequiredText(element, "BuyerPartyIdentifier"),
            buyerOrganisationName = getTextList(element, "BuyerOrganisationName"),
            buyerOrganisationTradingName = getOptionalText(element, "BuyerOrganisationTradingName"),
            buyerOrganisationTaxCode = getOptionalText(element, "BuyerOrganisationTaxCode"),
            buyerOrganisationDepartment = getTextList(element, "BuyerOrganisationDepartment"),
            buyerCode = getOptionalText(element, "BuyerCode"),
            buyerPostalAddressDetails = parseOptional(element, "BuyerPostalAddressDetails") { parseBuyerPostalAddressDetails(it) }
        )
    }

    private fun parseBuyerPostalAddressDetails(element: Element): BuyerPostalAddressDetails {
        return BuyerPostalAddressDetails(
            buyerStreetName = getTextList(element, "BuyerStreetName"),
            buyerTownName = getOptionalText(element, "BuyerTownName"),
            buyerPostCodeIdentifier = getOptionalText(element, "BuyerPostCodeIdentifier"),
            buyerCountryCode = getOptionalText(element, "CountryCode"),
            buyerCountryName = getOptionalText(element, "CountryName"),
            buyerCountrySubdivision = getOptionalText(element, "CountrySubdivision"),
            buyerPostOfficeBoxIdentifier = getOptionalText(element, "BuyerPostOfficeBoxIdentifier")
        )
    }

    private fun parseBuyerCommunicationDetails(element: Element): BuyerCommunicationDetails {
        return BuyerCommunicationDetails(
            buyerPhoneNumberIdentifier = getOptionalText(element, "BuyerPhoneNumberIdentifier"),
            buyerFaxNumberIdentifier = getOptionalText(element, "BuyerFaxNumberIdentifier"),
            buyerEmailaddressIdentifier = getOptionalText(element, "BuyerEmailaddressIdentifier"),
            buyerWebaddressIdentifier = getOptionalText(element, "BuyerWebaddressIdentifier")
        )
    }

    private fun parseDeliveryPartyDetails(element: Element): DeliveryPartyDetails {
        return DeliveryPartyDetails(
            deliveryPartyIdentifier = getRequiredText(element, "DeliveryPartyIdentifier"),
            deliveryOrganisationName = getTextList(element, "DeliveryOrganisationName"),
            deliveryOrganisationTaxCode = getOptionalText(element, "DeliveryOrganisationTaxCode"),
            deliveryOrganisationDepartment = getTextList(element, "DeliveryOrganisationDepartment"),
            deliveryCode = getOptionalText(element, "DeliveryCode"),
            deliveryPostalAddressDetails = parseOptional(element, "DeliveryPostalAddressDetails") { parseDeliveryPostalAddressDetails(it) }
        )
    }

    private fun parseDeliveryPostalAddressDetails(element: Element): DeliveryPostalAddressDetails {
        return DeliveryPostalAddressDetails(
            deliveryStreetName = getTextList(element, "DeliveryStreetName"),
            deliveryTownName = getOptionalText(element, "DeliveryTownName"),
            deliveryPostCodeIdentifier = getOptionalText(element, "DeliveryPostCodeIdentifier"),
            deliveryCountryCode = getOptionalText(element, "CountryCode"),
            deliveryCountryName = getOptionalText(element, "CountryName"),
            deliveryCountrySubdivision = getOptionalText(element, "CountrySubdivision"),
            deliveryPostOfficeBoxIdentifier = getOptionalText(element, "DeliveryPostOfficeBoxIdentifier")
        )
    }

    private fun parseDeliveryCommunicationDetails(element: Element): DeliveryCommunicationDetails {
        return DeliveryCommunicationDetails(
            deliveryPhoneNumberIdentifier = getOptionalText(element, "DeliveryPhoneNumberIdentifier"),
            deliveryFaxNumberIdentifier = getOptionalText(element, "DeliveryFaxNumberIdentifier"),
            deliveryEmailaddressIdentifier = getOptionalText(element, "DeliveryEmailaddressIdentifier"),
            deliveryWebaddressIdentifier = getOptionalText(element, "DeliveryWebaddressIdentifier")
        )
    }

    private fun parseDeliveryDetails(element: Element): DeliveryDetails {
        return DeliveryDetails(
            deliveryDate = getOptionalDate(element, "DeliveryDate"),
            deliveryPeriodDetails = parseOptional(element, "DeliveryPeriodDetails") {
                DeliveryPeriodDetails(
                    startDate = getRequiredDate(it, "StartDate"),
                    endDate = getRequiredDate(it, "EndDate")
                )
            },
            shipmentPartyDetails = parseOptional(element, "ShipmentPartyDetails") {
                ShipmentPartyDetails(
                    shipmentOrganisationName = getTextList(it, "ShipmentOrganisationName"),
                    shipmentOrganisationDepartment = getTextList(it, "ShipmentOrganisationDepartment"),
                    shipmentOrganisationTaxCode = getOptionalText(it, "ShipmentOrganisationTaxCode"),
                    shipmentSiteCode = getOptionalText(it, "ShipmentSiteCode"),
                    shipmentCode = getOptionalText(it, "ShipmentCode"),
                    shipmentPostalAddressDetails = parseOptional(it, "ShipmentPostalAddressDetails") { addr ->
                        ShipmentPostalAddressDetails(
                            shipmentStreetName = getTextList(addr, "ShipmentStreetName"),
                            shipmentTownName = getOptionalText(addr, "ShipmentTownName"),
                            shipmentPostCodeIdentifier = getOptionalText(addr, "ShipmentPostCodeIdentifier"),
                            shipmentCountryCode = getOptionalText(addr, "CountryCode"),
                            shipmentCountryName = getOptionalText(addr, "CountryName")
                        )
                    }
                )
            },
            deliveryMethodText = getOptionalText(element, "DeliveryMethodText"),
            deliveryTermsText = getOptionalText(element, "DeliveryTermsText"),
            deliveryTermsCode = getOptionalText(element, "DeliveryTermsCode"),
            terminalAddressText = getOptionalText(element, "TerminalAddressText"),
            waybillIdentifier = getOptionalText(element, "WaybillIdentifier"),
            waybillTypeCode = getOptionalText(element, "WaybillTypeCode"),
            clearanceIdentifier = getOptionalText(element, "ClearanceIdentifier"),
            deliveryNoteIdentifier = getOptionalText(element, "DeliveryNoteIdentifier"),
            modeOfTransportIdentifier = getOptionalText(element, "ModeOfTransportIdentifier"),
            carrierName = getOptionalText(element, "CarrierName"),
            vesselName = getOptionalText(element, "VesselName"),
            locationIdentifier = getOptionalText(element, "LocationIdentifier"),
            transportInformationDate = getOptionalDate(element, "TransportInformationDate"),
            countryOfOrigin = getOptionalText(element, "CountryOfOrigin"),
            countryOfDestinationName = getOptionalText(element, "CountryOfDestinationName"),
            placeOfDischarge = getOptionalText(element, "PlaceOfDischarge"),
            finalDestinationName = getOptionalText(element, "FinalDestinationName"),
            manufacturerPartyDetails = parseOptional(element, "ManufacturerPartyDetails") {
                ManufacturerPartyDetails(
                    manufacturerIdentifier = getOptionalText(it, "ManufacturerIdentifier"),
                    manufacturerName = getOptionalText(it, "ManufacturerName")
                )
            },
            manufacturerArticleIdentifier = getOptionalText(element, "ManufacturerArticleIdentifier"),
            manufacturerOrderIdentifier = getOptionalText(element, "ManufacturerOrderIdentifier"),
            packageDetails = parseOptional(element, "PackageDetails") {
                PackageDetails(
                    packageLength = getOptionalBigDecimal(it, "PackageLength"),
                    packageWidth = getOptionalBigDecimal(it, "PackageWidth"),
                    packageHeight = getOptionalBigDecimal(it, "PackageHeight"),
                    packageWeight = getOptionalBigDecimal(it, "PackageWeight"),
                    packageNetWeight = getOptionalBigDecimal(it, "PackageNetWeight"),
                    packageVolume = getOptionalBigDecimal(it, "PackageVolume")
                )
            }
        )
    }

    private fun parseAnyPartyDetails(element: Element): AnyPartyDetails {
        return AnyPartyDetails(
            anyPartyText = getRequiredText(element, "AnyPartyText"),
            anyPartyIdentifier = getOptionalText(element, "AnyPartyIdentifier"),
            anyPartyOrganisationName = getTextList(element, "AnyPartyOrganisationName"),
            anyPartyOrganisationDepartment = getTextList(element, "AnyPartyOrganisationDepartment"),
            anyPartyCode = getOptionalText(element, "AnyPartyCode"),
            anyPartyPostalAddressDetails = parseOptional(element, "AnyPartyPostalAddressDetails") {
                AnyPartyPostalAddressDetails(
                    anyPartyStreetName = getTextList(it, "AnyPartyStreetName"),
                    anyPartyTownName = getOptionalText(it, "AnyPartyTownName"),
                    anyPartyPostCodeIdentifier = getOptionalText(it, "AnyPartyPostCodeIdentifier"),
                    anyPartyCountryCode = getOptionalText(it, "AnyPartyCountryCode"),
                    anyPartyCountryName = getOptionalText(it, "AnyPartyCountryName")
                )
            }
        )
    }

    private fun parseInvoiceDetails(element: Element): InvoiceDetails {
        return InvoiceDetails(
            invoiceTypeCode = getRequiredText(element, "InvoiceTypeCode"),
            invoiceTypeCodeUN = getOptionalText(element, "InvoiceTypeCodeUN"),
            invoiceTypeText = getRequiredText(element, "InvoiceTypeText"),
            invoiceClassification = getOptionalText(element, "InvoiceClassification"),
            originCode = getRequiredText(element, "OriginCode"),
            originText = getOptionalText(element, "OriginText"),
            invoicedObjectID = getOptionalText(element, "InvoicedObjectID"),
            invoiceNumber = getRequiredText(element, "InvoiceNumber"),
            invoiceDate = getRequiredDate(element, "InvoiceDate"),
            originalInvoiceNumber = getOptionalText(element, "OriginalInvoiceNumber"),
            originalInvoiceDate = getOptionalDate(element, "OriginalInvoiceDate"),
            originalInvoiceReference = parseList(element, "OriginalInvoiceReference") {
                OriginalInvoiceReference(
                    invoiceNumber = getOptionalText(it, "InvoiceNumber"),
                    invoiceDate = getOptionalDate(it, "InvoiceDate")
                )
            },
            invoicingPeriodStartDate = getOptionalDate(element, "InvoicingPeriodStartDate"),
            invoicingPeriodEndDate = getOptionalDate(element, "InvoicingPeriodEndDate"),
            sellerReferenceIdentifier = getOptionalText(element, "SellerReferenceIdentifier"),
            sellerReferenceIdentifierUrlText = getOptionalText(element, "SellerReferenceIdentifierUrlText"),
            buyersSellerIdentifier = getOptionalText(element, "BuyersSellerIdentifier"),
            sellersBuyerIdentifier = getOptionalText(element, "SellersBuyerIdentifier"),
            orderIdentifier = getOptionalText(element, "OrderIdentifier"),
            orderIdentifierUrlText = getOptionalText(element, "OrderIdentifierUrlText"),
            orderDate = getOptionalDate(element, "OrderDate"),
            ordererName = getOptionalText(element, "OrdererName"),
            salesPersonName = getOptionalText(element, "SalesPersonName"),
            orderConfirmationIdentifier = getOptionalText(element, "OrderConfirmationIdentifier"),
            orderConfirmationDate = getOptionalDate(element, "OrderConfirmationDate"),
            agreementIdentifier = getOptionalText(element, "AgreementIdentifier"),
            agreementIdentifierUrlText = getOptionalText(element, "AgreementIdentifierUrlText"),
            agreementTypeText = getOptionalText(element, "AgreementTypeText"),
            agreementTypeCode = getOptionalText(element, "AgreementTypeCode"),
            agreementDate = getOptionalDate(element, "AgreementDate"),
            notificationIdentifier = getOptionalText(element, "NotificationIdentifier"),
            notificationDate = getOptionalDate(element, "NotificationDate"),
            registrationNumberIdentifier = getOptionalText(element, "RegistrationNumberIdentifier"),
            controllerIdentifier = getOptionalText(element, "ControllerIdentifier"),
            controllerName = getOptionalText(element, "ControllerName"),
            controlDate = getOptionalDate(element, "ControlDate"),
            buyerReferenceIdentifier = getOptionalText(element, "BuyerReferenceIdentifier"),
            projectReferenceIdentifier = getOptionalText(element, "ProjectReferenceIdentifier"),
            definitionDetails = parseList(element, "DefinitionDetails") {
                val headerElement = getElement(it, "DefinitionHeaderText")!!
                DefinitionDetails(
                    definitionHeaderText = headerElement.textContent.trim(),
                    definitionCode = headerElement.getAttribute("DefinitionCode"),
                    definitionValue = getOptionalText(it, "DefinitionValue")
                )
            },
            rowsTotalVatExcludedAmount = getOptionalAmount(element, "RowsTotalVatExcludedAmount"),
            discountsTotalVatExcludedAmount = getOptionalAmount(element, "DiscountsTotalVatExcludedAmount"),
            chargesTotalVatExcludedAmount = getOptionalAmount(element, "ChargesTotalVatExcludedAmount"),
            invoiceTotalVatExcludedAmount = getOptionalAmount(element, "InvoiceTotalVatExcludedAmount"),
            invoiceTotalVatAmount = getOptionalAmount(element, "InvoiceTotalVatAmount"),
            invoiceTotalVatAccountingAmount = getOptionalAmount(element, "InvoiceTotalVatAccountingAmount"),
            invoiceTotalVatIncludedAmount = getRequiredAmount(element, "InvoiceTotalVatIncludedAmount"),
            invoiceTotalRoundoffAmount = getOptionalAmount(element, "InvoiceTotalRoundoffAmount"),
            invoicePaidAmount = getOptionalAmount(element, "InvoicePaidAmount"),
            exchangeRate = getOptionalBigDecimal(element, "ExchangeRate"),
            otherCurrencyAmountVatExcludedAmount = getOptionalAmount(element, "OtherCurrencyAmountVatExcludedAmount"),
            otherCurrencyAmountVatIncludedAmount = getOptionalAmount(element, "OtherCurrencyAmountVatIncludedAmount"),
            creditLimitAmount = getOptionalAmount(element, "CreditLimitAmount"),
            creditInterestPercent = getOptionalBigDecimal(element, "CreditInterestPercent"),
            operationLimitAmount = getOptionalAmount(element, "OperationLimitAmount"),
            monthlyAmount = getOptionalAmount(element, "MonthlyAmount"),
            shortProposedAccountIdentifier = getOptionalText(element, "ShortProposedAccountIdentifier"),
            normalProposedAccountIdentifier = getOptionalText(element, "NormalProposedAccountIdentifier"),
            proposedAccountText = getOptionalText(element, "ProposedAccountText"),
            accountDimensionText = getOptionalText(element, "AccountDimensionText"),
            sellerAccountText = getOptionalText(element, "SellerAccountText"),
            vatPoint = getOptionalDate(element, "VatPoint"),
            vatSpecificationDetails = parseList(element, "VatSpecificationDetails") {
                VatSpecificationDetails(
                    vatBaseAmount = getRequiredAmount(it, "VatBaseAmount"),
                    vatRatePercent = getRequiredBigDecimal(it, "VatRatePercent"),
                    vatRateAmount = getRequiredAmount(it, "VatRateAmount"),
                    vatFreeText = getOptionalText(it, "VatFreeText"),
                    vatCode = getOptionalText(it, "VatCode")
                )
            },
            invoiceFreeText = getTextList(element, "InvoiceFreeText"),
            invoiceVatFreeText = getOptionalText(element, "InvoiceVatFreeText"),
            paymentTermsDetails = parseList(element, "PaymentTermsDetails") { parsePaymentTermsDetails(it) },
            discountDetails = parseList(element, "DiscountDetails") { parseDiscountDetails(it) },
            chargeDetails = parseList(element, "ChargeDetails") { parseChargeDetails(it) },
            tenderReference = getOptionalText(element, "TenderReference")
        )
    }

    private fun parsePaymentTermsDetails(element: Element): PaymentTermsDetails {
        return PaymentTermsDetails(
            paymentTermsFreeText = getOptionalText(element, "PaymentTermsFreeText"),
            invoiceDueDate = getOptionalDate(element, "InvoiceDueDate"),
            cashDiscountDate = getOptionalDate(element, "CashDiscountDate"),
            cashDiscountBaseAmount = getOptionalAmount(element, "CashDiscountBaseAmount"),
            cashDiscountPercent = getOptionalBigDecimal(element, "CashDiscountPercent"),
            cashDiscountAmount = getOptionalAmount(element, "CashDiscountAmount"),
            cashDiscountVatAmount = getOptionalAmount(element, "CashDiscountVatAmount"),
            cashDiscountIncludingVatAmount = getOptionalAmount(element, "CashDiscountIncludingVatAmount"),
            paymentOverDueFineDetails = parseList(element, "PaymentOverDueFineDetails") {
                PaymentOverDueFineDetails(
                    paymentOverDueFineFreeText = getOptionalText(it, "PaymentOverDueFineFreeText"),
                    paymentOverDueFinePercent = getOptionalBigDecimal(it, "PaymentOverDueFinePercent"),
                    paymentOverDueFineAmount = getOptionalAmount(it, "PaymentOverDueFineAmount")
                )
            }
        )
    }

    private fun parseDiscountDetails(element: Element): DiscountDetails {
        return DiscountDetails(
            freeText = getOptionalText(element, "FreeText"),
            baseAmount = getOptionalAmount(element, "BaseAmount"),
            percent = getOptionalBigDecimal(element, "Percent"),
            amount = getOptionalAmount(element, "Amount"),
            vatPercent = getOptionalBigDecimal(element, "VatPercent"),
            vatAmount = getOptionalAmount(element, "VatAmount"),
            amountIncludingVat = getOptionalAmount(element, "AmountIncludingVat")
        )
    }

    private fun parseChargeDetails(element: Element): ChargeDetails {
        return ChargeDetails(
            freeText = getOptionalText(element, "FreeText"),
            baseAmount = getOptionalAmount(element, "BaseAmount"),
            percent = getOptionalBigDecimal(element, "Percent"),
            amount = getOptionalAmount(element, "Amount"),
            vatPercent = getOptionalBigDecimal(element, "VatPercent"),
            vatAmount = getOptionalAmount(element, "VatAmount"),
            amountIncludingVat = getOptionalAmount(element, "AmountIncludingVat")
        )
    }

    private fun parsePaymentCardInfo(element: Element): PaymentCardInfo {
        return PaymentCardInfo(
            primaryAccountNumber = getRequiredText(element, "PrimaryAccountNumber"),
            cardHolderName = getOptionalText(element, "CardHolderName")
        )
    }

    private fun parseDirectDebitInfo(element: Element): DirectDebitInfo {
        return DirectDebitInfo(
            directDebitServiceReference = getRequiredText(element, "DirectDebitServiceReference"),
            directDebitDate = getRequiredDate(element, "DirectDebitDate")
        )
    }

    private fun parsePaymentStatusDetails(element: Element): PaymentStatusDetails {
        return PaymentStatusDetails(
            paymentStatusCode = getRequiredText(element, "PaymentStatusCode")
        )
    }

    private fun parsePartialPaymentDetails(element: Element): PartialPaymentDetails {
        return PartialPaymentDetails(
            paidAmount = getRequiredAmount(element, "PaidAmount"),
            paidVatExcludedAmount = getOptionalAmount(element, "PaidVatExcludedAmount"),
            unPaidAmount = getRequiredAmount(element, "UnPaidAmount"),
            unPaidVatExcludedAmount = getOptionalAmount(element, "UnPaidVatExcludedAmount"),
            interestPercent = getOptionalBigDecimal(element, "InterestPercent"),
            partialPaymentVatIncludedAmount = getAmountList(element, "PartialPaymentVatIncludedAmount"),
            partialPaymentVatExcludedAmount = getAmountList(element, "PartialPaymentVatExcludedAmount"),
            partialPaymentDueDate = getDateList(element, "PartialPaymentDueDate"),
            partialPaymentReferenceIdentifier = getTextList(element, "PartialPaymentReferenceIdentifier"),
            prosessingCostsAmount = getOptionalAmount(element, "ProsessingCostsAmount")
        )
    }

    private fun parseFactoringAgreementDetails(element: Element): FactoringAgreementDetails {
        return FactoringAgreementDetails(
            factoringAgreementIdentifier = getRequiredText(element, "FactoringAgreementIdentifier"),
            transmitterPartyIdentifier = getOptionalText(element, "TransmitterPartyIdentifier"),
            transmitterContactPersonName = getOptionalText(element, "TransmitterContactPersonName"),
            transmitterContactPersonFunction = getOptionalText(element, "TransmitterContactPersonFunction"),
            transmitterContactPersonDepartment = getOptionalText(element, "TransmitterContactPersonDepartment"),
            factoringFreeText = getOptionalText(element, "FactoringFreeText"),
            factoringTypeCode = getOptionalText(element, "FactoringTypeCode"),
            factoringTypeText = getOptionalText(element, "FactoringTypeText")
        )
    }

    // Parser for InvoiceRow - simplified version
    private fun parseInvoiceRow(element: Element): InvoiceRow {
        return InvoiceRow(
            articleIdentifier = getOptionalText(element, "ArticleIdentifier"),
            articleGroupIdentifier = getTextList(element, "ArticleGroupIdentifier"),
            articleName = getOptionalText(element, "ArticleName"),  // XSD: minOccurs=0
            articleDescription = getOptionalText(element, "ArticleDescription"),
            deliveredQuantity = parseQuantityList(element, "DeliveredQuantity"),
            unitPriceAmount = getOptionalAmount(element, "UnitPriceAmount"),  // XSD: minOccurs=0
            rowVatRatePercent = getOptionalBigDecimal(element, "RowVatRatePercent"),  // XSD: minOccurs=0
            rowVatAmount = getOptionalAmount(element, "RowVatAmount"),  // XSD: minOccurs=0
            rowVatExcludedAmount = getOptionalAmount(element, "RowVatExcludedAmount"),  // XSD: minOccurs=0
            rowAmount = getOptionalAmount(element, "RowAmount"),  // XSD: minOccurs=0
            // Add other fields as needed...
            rowFreeText = getTextList(element, "RowFreeText")
        )
    }

    private fun parseSpecificationDetails(element: Element): SpecificationDetails {
        return SpecificationDetails(
            specificationFreeText = getOptionalText(element, "SpecificationFreeText"),
            specificationAmount = getOptionalAmount(element, "SpecificationAmount")
        )
    }

    private fun parseEpiDetails(element: Element): EpiDetails {
        return EpiDetails(
            epiIdentificationDetails = parseRequired(element, "EpiIdentificationDetails") {
                EpiIdentificationDetails(
                    epiDate = getRequiredDate(it, "EpiDate"),
                    epiReference = getRequiredText(it, "EpiReference"),
                    epiUrl = getOptionalText(it, "EpiUrl")
                )
            },
            epiPartyDetails = parseRequired(element, "EpiPartyDetails") {
                EpiPartyDetails(
                    epiBfiPartyDetails = parseRequired(it, "EpiBfiPartyDetails") {
                        EpiBfiPartyDetails(
                            epiBfiIdentifier = getRequiredText(it, "EpiBfiIdentifier")
                        )
                    },
                    epiBeneficiaryPartyDetails = parseRequired(it, "EpiBeneficiaryPartyDetails") {
                        val accountIdElement = getElement(it, "EpiAccountID")!!
                        EpiBeneficiaryPartyDetails(
                            epiNameAddressDetails = getRequiredText(it, "EpiNameAddressDetails"),
                            epiAccountID = EpiAccountID(
                                value = accountIdElement.textContent.trim(),
                                identificationSchemeName = accountIdElement.getAttribute("IdentificationSchemeName")
                            )
                        )
                    }
                )
            },
            epiPaymentInstructionDetails = parseRequired(element, "EpiPaymentInstructionDetails") {
                val chargeElement = getElement(it, "EpiCharge")!!
                EpiPaymentInstructionDetails(
                    epiRemittanceInfoIdentifier = getRequiredText(it, "EpiRemittanceInfoIdentifier"),
                    epiInstructedAmount = getRequiredAmount(it, "EpiInstructedAmount"),
                    epiCharge = chargeElement.getAttribute("ChargeOption"),
                    epiDateOptionDate = getRequiredDate(it, "EpiDateOptionDate"),
                    epiPaymentMeanCode = getOptionalText(it, "EpiPaymentMeanCode")
                )
            }
        )
    }

    private fun parseAttachmentMessageDetails(element: Element): AttachmentMessageDetails {
        return AttachmentMessageDetails(
            attachmentMessageIdentifier = getOptionalText(element, "AttachmentMessageIdentifier"),
            attachmentMessageHeaderText = getOptionalText(element, "AttachmentMessageHeaderText"),
            attachmentMessageFilename = getOptionalText(element, "AttachmentMessageFilename"),
            attachmentMessageContentText = getOptionalText(element, "AttachmentMessageContentText"),
            attachmentMessageDetails = getOptionalText(element, "AttachmentMessageDetails"),
            attachmentMessageProposedFilename = getOptionalText(element, "AttachmentMessageProposedFilename"),
            attachmentMessageVersionIdentifier = getOptionalText(element, "AttachmentMessageVersionIdentifier"),
            attachmentMessageDate = getOptionalDate(element, "AttachmentMessageDate")
        )
    }

    // Helper methods
    private fun<T> parseRequired(parent: Element, tagName: String, parser: (Element) -> T): T {
        val element = getElement(parent, tagName)
            ?: throw IllegalArgumentException("Required element $tagName not found")
        return parser(element)
    }

    private fun <T> parseOptional(parent: Element, tagName: String, parser: (Element) -> T): T? {
        val element = getElement(parent, tagName) ?: return null
        return parser(element)
    }

    private fun <T> parseList(parent: Element, tagName: String, parser: (Element) -> T): List<T>? {
        val elements = getElements(parent, tagName)
        return if (elements.isEmpty()) null else elements.map(parser)
    }

    private fun getElement(parent: Element, tagName: String): Element? {
        val nodeList = parent.getElementsByTagName(tagName)
        return if (nodeList.length > 0) nodeList.item(0) as Element else null
    }

    private fun getElements(parent: Element, tagName: String): List<Element> {
        val nodeList = parent.getElementsByTagName(tagName)
        return (0 until nodeList.length).map { nodeList.item(it) as Element }
    }

    private fun getRequiredText(parent: Element, tagName: String): String {
        return getElement(parent, tagName)?.textContent?.trim()
            ?: throw IllegalArgumentException("Required element $tagName not found")
    }

    private fun getOptionalText(parent: Element, tagName: String): String? {
        return getElement(parent, tagName)?.textContent?.trim()
    }

    private fun getTextList(parent: Element, tagName: String): List<String>? {
        val elements = getElements(parent, tagName)
        return if (elements.isEmpty()) null else elements.map { it.textContent.trim() }
    }

    private fun getRequiredDate(parent: Element, tagName: String): LocalDate {
        val text = getRequiredText(parent, tagName)
        return LocalDate.parse(text, dateFormatter)
    }

    private fun getOptionalDate(parent: Element, tagName: String): LocalDate? {
        val text = getOptionalText(parent, tagName) ?: return null
        return LocalDate.parse(text, dateFormatter)
    }

    private fun getRequiredBigDecimal(parent: Element, tagName: String): BigDecimal {
        val text = getRequiredText(parent, tagName).replace(",", ".")
        return BigDecimal(text)
    }

    private fun getOptionalBigDecimal(parent: Element, tagName: String): BigDecimal? {
        val text = getOptionalText(parent, tagName) ?: return null
        return BigDecimal(text.replace(",", "."))
    }

    private fun getRequiredAmount(parent: Element, tagName: String): BigDecimal {
        val text = getRequiredText(parent, tagName).replace(",", ".")
        return BigDecimal(text)
    }

    private fun getOptionalAmount(parent: Element, tagName: String): BigDecimal? {
        val text = getOptionalText(parent, tagName) ?: return null
        return BigDecimal(text.replace(",", "."))
    }

    private fun parseDateTime(text: String): LocalDateTime {
        return LocalDateTime.parse(text, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
    }

    private fun parseQuantityList(parent: Element, tagName: String): List<Quantity>? {
        val elements = getElements(parent, tagName)
        return if (elements.isEmpty()) null else elements.map {
            Quantity(
                amount = BigDecimal(it.textContent.trim().replace(",", ".")),
                quantityType = it.getAttribute("QuantityType").takeIf { attr -> attr.isNotEmpty() }
            )
        }
    }

    private fun getAmountList(parent: Element, tagName: String): List<BigDecimal>? {
        val elements = getElements(parent, tagName)
        return if (elements.isEmpty()) null else elements.map {
            BigDecimal(it.textContent.trim().replace(",", "."))
        }
    }

    private fun getDateList(parent: Element, tagName: String): List<LocalDate>? {
        val elements = getElements(parent, tagName)
        return if (elements.isEmpty()) null else elements.map {
            LocalDate.parse(it.textContent.trim(), dateFormatter)
        }
    }
}
