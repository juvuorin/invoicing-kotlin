package com.invoicing.finvoice

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import java.math.BigDecimal
import java.time.LocalDate

/**
 * Tests for FinvoiceXmlGenerator - 11 tests
 */
class FinvoiceXmlGeneratorTest {

    private val generator = FinvoiceXmlGenerator()

    @Test
    fun `should generate minimal valid Finvoice XML`() {
        val finvoice = createMinimalFinvoice()
        val xml = generator.generate(finvoice)

        assertTrue(xml.contains("<?xml version=\"1.0\" encoding=\"UTF-8\"?>"))
        assertTrue(xml.contains("<Finvoice"))
        assertTrue(xml.contains("Version=\"3.0\""))
        assertTrue(xml.contains("<MessageIdentifier>MSG123</MessageIdentifier>"))
        assertTrue(xml.contains("<InvoiceNumber>INV-001</InvoiceNumber>"))
    }

    @Test
    fun `should include XSD namespace and schema location`() {
        val finvoice = createMinimalFinvoice()
        val xml = generator.generate(finvoice)

        assertTrue(xml.contains("xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\""))
        assertTrue(xml.contains("xsi:noNamespaceSchemaLocation=\"Finvoice3.0.xsd\""))
    }

    @Test
    fun `should format dates with Format=CCYYMMDD attribute`() {
        val finvoice = createMinimalFinvoice()
        val xml = generator.generate(finvoice)

        assertTrue(xml.contains("<MessageTimeStamp Format=\"CCYYMMDD\">20240315</MessageTimeStamp>"))
        assertTrue(xml.contains("<InvoiceDate Format=\"CCYYMMDD\">20240315</InvoiceDate>"))
        assertTrue(xml.contains("<EpiDate Format=\"CCYYMMDD\">20240315</EpiDate>"))
        assertTrue(xml.contains("<EpiDateOptionDate Format=\"CCYYMMDD\">20240329</EpiDateOptionDate>"))
    }

    @Test
    fun `should generate EpiCharge with ChargeOption attribute`() {
        val finvoice = createMinimalFinvoice()
        val xml = generator.generate(finvoice)

        assertTrue(xml.contains("<EpiCharge ChargeOption=\"SHA\"/>"))
        assertFalse(xml.contains("<EpiCharge>SHA</EpiCharge>"))
    }

    @Test
    fun `should generate EpiAccountID with IdentificationSchemeName attribute`() {
        val finvoice = createMinimalFinvoice()
        val xml = generator.generate(finvoice)

        assertTrue(xml.contains("<EpiAccountID IdentificationSchemeName=\"IBAN\">FI2112345600000785</EpiAccountID>"))
    }

    @Test
    fun `should place SellerCommunicationDetails as top-level element`() {
        val finvoice = createMinimalFinvoice().copy(
            sellerCommunicationDetails = SellerCommunicationDetails(
                sellerPhoneNumberIdentifier = "+358401234567",
                sellerEmailaddressIdentifier = "seller@example.com"
            )
        )
        val xml = generator.generate(finvoice)

        // Should be after SellerPartyDetails but before SellerInformationDetails
        val sellerPartyEnd = xml.indexOf("</SellerPartyDetails>")
        val sellerCommStart = xml.indexOf("<SellerCommunicationDetails>")
        val sellerInfoStart = xml.indexOf("<SellerInformationDetails>")

        assertTrue(sellerPartyEnd > 0)
        assertTrue(sellerCommStart > sellerPartyEnd)
        assertTrue(sellerInfoStart < 0 || sellerCommStart < sellerInfoStart)
    }

    @Test
    fun `should place BuyerCommunicationDetails as top-level element`() {
        val finvoice = createMinimalFinvoice().copy(
            buyerCommunicationDetails = BuyerCommunicationDetails(
                buyerPhoneNumberIdentifier = "+358409876543",
                buyerEmailaddressIdentifier = "buyer@example.com"
            )
        )
        val xml = generator.generate(finvoice)

        // Should be after BuyerPartyDetails but before BuyerInformationDetails
        val buyerPartyEnd = xml.indexOf("</BuyerPartyDetails>")
        val buyerCommStart = xml.indexOf("<BuyerCommunicationDetails>")
        val buyerInfoStart = xml.indexOf("<BuyerInformationDetails>")

        assertTrue(buyerPartyEnd > 0)
        assertTrue(buyerCommStart > buyerPartyEnd)
        assertTrue(buyerInfoStart < 0 || buyerCommStart < buyerInfoStart)
    }

    @Test
    fun `should use CountryCode in postal address details`() {
        val finvoice = createMinimalFinvoice().copy(
            sellerPartyDetails = createMinimalFinvoice().sellerPartyDetails.copy(
                sellerPostalAddressDetails = SellerPostalAddressDetails(
                    sellerStreetName = listOf("Test Street 1"),
                    sellerTownName = "Helsinki",
                    sellerPostCodeIdentifier = "00100",
                    countryCode = "FI",
                    countryName = "Finland"
                )
            )
        )
        val xml = generator.generate(finvoice)

        assertTrue(xml.contains("<CountryCode>FI</CountryCode>"))
        assertFalse(xml.contains("<SellerCountryCode>"))
    }

    @Test
    fun `should place PaymentTermsDetails after VatSpecificationDetails`() {
        val finvoice = createMinimalFinvoice().copy(
            vatSpecificationDetails = listOf(
                VatSpecificationDetails(
                    vatBaseAmount = BigDecimal("100.00"),
                    vatRatePercent = BigDecimal("24.00"),
                    vatRateAmount = BigDecimal("24.00")
                )
            ),
            paymentTermsDetails = PaymentTermsDetails(
                invoiceDueDate = LocalDate.of(2024, 4, 14),
                paymentTermsFreeText = "Net 30 days"
            )
        )
        val xml = generator.generate(finvoice)

        val vatSpecEnd = xml.indexOf("</VatSpecificationDetails>")
        val paymentTermsStart = xml.indexOf("<PaymentTermsDetails>")

        assertTrue(vatSpecEnd > 0)
        assertTrue(paymentTermsStart > vatSpecEnd)
    }

    @Test
    fun `should format BigDecimal values using toPlainString`() {
        val finvoice = createMinimalFinvoice()
        val xml = generator.generate(finvoice)

        // Should not use scientific notation
        assertTrue(xml.contains("<InvoiceTotalVatExcludedAmount>100.00</InvoiceTotalVatExcludedAmount>"))
        assertTrue(xml.contains("<InvoiceTotalVatAmount>24.00</InvoiceTotalVatAmount>"))
        assertTrue(xml.contains("<InvoiceTotalVatIncludedAmount>124.00</InvoiceTotalVatIncludedAmount>"))
        assertFalse(xml.contains("E+"))
        assertFalse(xml.contains("e+"))
    }

    @Test
    fun `should generate complete invoice with all optional fields`() {
        val finvoice = createCompleteFinvoice()
        val xml = generator.generate(finvoice)

        assertTrue(xml.contains("<SellerOrganisationTradingName>"))
        assertTrue(xml.contains("<BuyerOrganisationDepartment>"))
        assertTrue(xml.contains("<InvoiceFreeText>"))
        assertTrue(xml.contains("<RowFreeText>"))
        assertTrue(xml.contains("<AttachmentMessageDetails>"))
    }

    // Helper functions
    private fun createMinimalFinvoice(): Finvoice {
        return Finvoice(
            messageTransmissionDetails = MessageTransmissionDetails(
                messageIdentifier = "MSG123",
                messageSenderDetails = MessageSenderDetails(
                    fromIdentifier = "003712345678",
                    fromIntermediator = "003723456789"
                ),
                messageReceiverDetails = MessageReceiverDetails(
                    toIdentifier = "003798765432",
                    toIntermediator = "003787654321"
                ),
                messageDetails = MessageDetails(
                    messageTimeStamp = LocalDate.of(2024, 3, 15)
                )
            ),
            sellerPartyDetails = SellerPartyDetails(
                sellerPartyIdentifier = "003712345678",
                sellerOrganisationName = listOf("Acme Corporation")
            ),
            invoiceDetails = InvoiceDetails(
                invoiceTypeCode = "INV01",
                invoiceNumber = "INV-001",
                invoiceDate = LocalDate.of(2024, 3, 15),
                invoiceTotalVatExcludedAmount = BigDecimal("100.00"),
                invoiceTotalVatAmount = BigDecimal("24.00"),
                invoiceTotalVatIncludedAmount = BigDecimal("124.00")
            ),
            buyerPartyDetails = BuyerPartyDetails(
                buyerPartyIdentifier = "003798765432",
                buyerOrganisationName = listOf("Customer Ltd")
            ),
            invoiceRows = listOf(
                InvoiceRow(
                    articleName = "Product A",
                    deliveredQuantity = BigDecimal("1"),
                    unitPriceAmount = BigDecimal("100.00"),
                    rowVatRatePercent = BigDecimal("24.00"),
                    rowVatAmount = BigDecimal("24.00"),
                    rowVatExcludedAmount = BigDecimal("100.00"),
                    rowAmount = BigDecimal("124.00")
                )
            ),
            epiDetails = EpiDetails(
                epiIdentificationDetails = EpiIdentificationDetails(
                    epiDate = LocalDate.of(2024, 3, 15),
                    epiReference = "12345"
                ),
                epiPartyDetails = EpiPartyDetails(
                    epiBfiPartyDetails = EpiBfiPartyDetails(
                        epiBfiIdentifier = "NDEAFIHH"
                    ),
                    epiBeneficiaryPartyDetails = EpiBeneficiaryPartyDetails(
                        epiNameAddressDetails = "Acme Corporation",
                        epiAccountID = EpiAccountID(
                            value = "FI2112345600000785",
                            identificationSchemeName = "IBAN"
                        )
                    )
                ),
                epiPaymentInstructionDetails = EpiPaymentInstructionDetails(
                    epiRemittanceInfoIdentifier = "12345",
                    epiInstructedAmount = BigDecimal("124.00"),
                    epiCharge = "SHA",
                    epiDateOptionDate = LocalDate.of(2024, 3, 29)
                )
            )
        )
    }

    private fun createCompleteFinvoice(): Finvoice {
        return createMinimalFinvoice().copy(
            sellerPartyDetails = createMinimalFinvoice().sellerPartyDetails.copy(
                sellerOrganisationTradingName = "Acme",
                sellerOrganisationDepartment = listOf("Sales Department")
            ),
            buyerPartyDetails = createMinimalFinvoice().buyerPartyDetails.copy(
                buyerOrganisationDepartment = listOf("Purchasing")
            ),
            invoiceDetails = createMinimalFinvoice().invoiceDetails.copy(
                invoiceFreeText = listOf("Thank you for your business!")
            ),
            invoiceRows = listOf(
                createMinimalFinvoice().invoiceRows[0].copy(
                    rowFreeText = listOf("Special handling required")
                )
            ),
            attachmentMessageDetails = listOf(
                AttachmentMessageDetails(
                    attachmentMessageFilename = "invoice.pdf",
                    attachmentMessageHeaderText = "Invoice PDF"
                )
            )
        )
    }
}
