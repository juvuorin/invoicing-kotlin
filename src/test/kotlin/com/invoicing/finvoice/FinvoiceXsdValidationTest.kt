package com.invoicing.finvoice

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import java.io.File
import java.io.StringReader
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import javax.xml.XMLConstants
import javax.xml.transform.stream.StreamSource
import javax.xml.validation.SchemaFactory

/**
 * Tests that validate generated Finvoice XML against the XSD schema
 */
class FinvoiceXsdValidationTest {

    private val xsdFile = File("Finvoice3.0.xsd")
    private val generator = FinvoiceXmlGenerator()

    @Test
    fun `XSD file should exist`() {
        assertTrue(xsdFile.exists(), "Finvoice3.0.xsd file should exist in project root")
    }

    @Test
    fun `minimal invoice should be valid against XSD`() {
        val invoice = createMinimalInvoice()
        val xml = generator.generate(invoice)

        println("Generated XML:")
        println(xml)

        validateXml(xml)
    }

    @Test
    fun `complete invoice should be valid against XSD`() {
        val invoice = createCompleteInvoice()
        val xml = generator.generate(invoice)

        validateXml(xml)
    }

    @Test
    fun `invoice with multiple rows should be valid against XSD`() {
        val invoice = createMultiRowInvoice()
        val xml = generator.generate(invoice)

        validateXml(xml)
    }

    @Test
    fun `round trip parse and generate should produce valid XML`() {
        val original = createMinimalInvoice()
        val xml = generator.generate(original)

        val parser = FinvoiceXmlParser()
        val parsed = parser.parse(xml)
        val regenerated = generator.generate(parsed)

        validateXml(regenerated)
    }

    @Test
    fun `sample consulting invoice XML should be valid against XSD`() {
        val sampleFile = File("samples/consulting_invoice.xml")
        assertTrue(sampleFile.exists(), "Sample file should exist: ${sampleFile.path}")

        val xml = sampleFile.readText()
        validateXml(xml, "consulting_invoice.xml")
    }

    @Test
    fun `sample product invoice XML should be valid against XSD`() {
        val sampleFile = File("samples/product_invoice.xml")
        assertTrue(sampleFile.exists(), "Sample file should exist: ${sampleFile.path}")

        val xml = sampleFile.readText()
        validateXml(xml, "product_invoice.xml")
    }

    @Test
    fun `sample discount invoice XML should be valid against XSD`() {
        val sampleFile = File("samples/discount_invoice.xml")
        assertTrue(sampleFile.exists(), "Sample file should exist: ${sampleFile.path}")

        val xml = sampleFile.readText()
        validateXml(xml, "discount_invoice.xml")
    }

    @Test
    fun `sample delivery invoice XML should be valid against XSD`() {
        val sampleFile = File("samples/delivery_invoice.xml")
        assertTrue(sampleFile.exists(), "Sample file should exist: ${sampleFile.path}")

        val xml = sampleFile.readText()
        validateXml(xml, "delivery_invoice.xml")
    }

    @Test
    fun `sample consulting invoice should parse and regenerate correctly`() {
        val sampleFile = File("samples/consulting_invoice.xml")
        assertTrue(sampleFile.exists(), "Sample file should exist: ${sampleFile.path}")

        val parser = FinvoiceXmlParser()
        val parsed = parser.parse(sampleFile.readText())
        val regenerated = generator.generate(parsed)

        validateXml(regenerated, "consulting_invoice.xml (regenerated)")
    }

    @Test
    fun `sample product invoice should parse and regenerate correctly`() {
        val sampleFile = File("samples/product_invoice.xml")
        assertTrue(sampleFile.exists(), "Sample file should exist: ${sampleFile.path}")

        val parser = FinvoiceXmlParser()
        val parsed = parser.parse(sampleFile.readText())
        val regenerated = generator.generate(parsed)

        validateXml(regenerated, "product_invoice.xml (regenerated)")
    }

    @Test
    fun `sample discount invoice should parse and regenerate correctly`() {
        val sampleFile = File("samples/discount_invoice.xml")
        assertTrue(sampleFile.exists(), "Sample file should exist: ${sampleFile.path}")

        val parser = FinvoiceXmlParser()
        val parsed = parser.parse(sampleFile.readText())
        val regenerated = generator.generate(parsed)

        validateXml(regenerated, "discount_invoice.xml (regenerated)")
    }

    @Test
    fun `sample delivery invoice should parse and regenerate correctly`() {
        val sampleFile = File("samples/delivery_invoice.xml")
        assertTrue(sampleFile.exists(), "Sample file should exist: ${sampleFile.path}")

        val parser = FinvoiceXmlParser()
        val parsed = parser.parse(sampleFile.readText())
        val regenerated = generator.generate(parsed)

        validateXml(regenerated, "delivery_invoice.xml (regenerated)")
    }

    @Test
    fun `complex invoice XML should be valid against XSD`() {
        val sampleFile = File("samples/complex_invoice.xml")
        assertTrue(sampleFile.exists(), "Sample file should exist: ${sampleFile.path}")

        val xml = sampleFile.readText()
        validateXml(xml, "complex_invoice.xml")
    }

    @Test
    fun `complex invoice should parse and regenerate correctly`() {
        val sampleFile = File("samples/complex_invoice.xml")
        assertTrue(sampleFile.exists(), "Sample file should exist: ${sampleFile.path}")

        val parser = FinvoiceXmlParser()
        val parsed = parser.parse(sampleFile.readText())
        val regenerated = generator.generate(parsed)

        validateXml(regenerated, "complex_invoice.xml (regenerated)")
    }

    @Test
    fun `subrow invoice XML should be valid against XSD`() {
        val sampleFile = File("samples/subrow_invoice.xml")
        assertTrue(sampleFile.exists(), "Sample file should exist: ${sampleFile.path}")

        val xml = sampleFile.readText()
        validateXml(xml, "subrow_invoice.xml")
    }

    @Test
    fun `subrow invoice should parse and regenerate correctly`() {
        val sampleFile = File("samples/subrow_invoice.xml")
        assertTrue(sampleFile.exists(), "Sample file should exist: ${sampleFile.path}")

        val parser = FinvoiceXmlParser()
        val parsed = parser.parse(sampleFile.readText())
        val regenerated = generator.generate(parsed)

        validateXml(regenerated, "subrow_invoice.xml (regenerated)")
    }

    private fun validateXml(xml: String, filename: String? = null) {
        if (!xsdFile.exists()) {
            println("WARNING: XSD file not found, skipping validation")
            return
        }

        val factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI)
        val schema = factory.newSchema(xsdFile)
        val validator = schema.newValidator()

        try {
            validator.validate(StreamSource(StringReader(xml)))
            val fileInfo = filename?.let { " ($it)" } ?: ""
            println("✓ XML is valid against Finvoice 3.0 XSD$fileInfo")
        } catch (e: Exception) {
            val fileInfo = filename?.let { " ($it)" } ?: ""
            fail("XML failed XSD validation$fileInfo: ${e.message}")
        }
    }

    private fun createMinimalInvoice(): Finvoice {
        return Finvoice(
            version = "3.0",
            messageTransmissionDetails = MessageTransmissionDetails(
                messageSenderDetails = MessageSenderDetails(
                    fromIdentifier = "003712345678",
                    fromIntermediator = "DABAFIHH"
                ),
                messageReceiverDetails = MessageReceiverDetails(
                    toIdentifier = "003798765432",
                    toIntermediator = "DABAFIHH"
                ),
                messageDetails = MessageDetails(
                    messageIdentifier = "MSG-2024-001",
                    messageTimeStamp = LocalDateTime.of(2024, 3, 15, 10, 30, 0)
                )
            ),
            sellerPartyDetails = SellerPartyDetails(
                sellerPartyIdentifier = "003712345678",
                sellerOrganisationName = listOf("Test Company Oy")
            ),
            sellerCommunicationDetails = SellerCommunicationDetails(
                sellerEmailaddressIdentifier = "test@example.com"
            ),
            sellerInformationDetails = SellerInformationDetails(
                sellerVatRegistrationText = "FI12345678"
            ),
            buyerPartyDetails = BuyerPartyDetails(
                buyerPartyIdentifier = "003798765432",
                buyerOrganisationName = listOf("Customer Ltd")
            ),
            invoiceDetails = InvoiceDetails(
                invoiceTypeCode = "INV01",
                invoiceTypeText = "Invoice",
                originCode = "Original",
                invoiceNumber = "2024-001",
                invoiceDate = LocalDate.of(2024, 3, 15),
                invoiceTotalVatIncludedAmount = BigDecimal("124.00"),
                invoiceTotalVatExcludedAmount = BigDecimal("100.00"),
                invoiceTotalVatAmount = BigDecimal("24.00")
            ),
            invoiceRows = listOf(
                InvoiceRow(
                    articleName = "Test Product",
                    deliveredQuantity = listOf(Quantity(amount = BigDecimal("1"))),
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
                    epiReference = "20240001"
                ),
                epiPartyDetails = EpiPartyDetails(
                    epiBfiPartyDetails = EpiBfiPartyDetails(
                        epiBfiIdentifier = "DABAFIHH"
                    ),
                    epiBeneficiaryPartyDetails = EpiBeneficiaryPartyDetails(
                        epiNameAddressDetails = "Test Company Oy",
                        epiAccountID = EpiAccountID(
                            value = "FI2112345600000785",
                            identificationSchemeName = "IBAN"
                        )
                    )
                ),
                epiPaymentInstructionDetails = EpiPaymentInstructionDetails(
                    epiRemittanceInfoIdentifier = "20240001",
                    epiInstructedAmount = BigDecimal("124.00"),
                    epiCharge = "SHA",
                    epiDateOptionDate = LocalDate.of(2024, 4, 14)
                )
            )
        )
    }

    private fun createCompleteInvoice(): Finvoice {
        return createMinimalInvoice().copy(
            sellerPartyDetails = createMinimalInvoice().sellerPartyDetails.copy(
                sellerOrganisationName = listOf("Complete Company Oy"),
                sellerPostalAddressDetails = SellerPostalAddressDetails(
                    sellerStreetName = listOf("Main Street 1"),
                    sellerTownName = "Helsinki",
                    sellerPostCodeIdentifier = "00100",
                    sellerCountryCode = "FI",
                    sellerCountryName = "Finland"
                )
            ),
            buyerPartyDetails = createMinimalInvoice().buyerPartyDetails.copy(
                buyerOrganisationName = listOf("Complete Customer Ltd"),
                buyerPostalAddressDetails = BuyerPostalAddressDetails(
                    buyerStreetName = listOf("Customer Road 5"),
                    buyerTownName = "Espoo",
                    buyerPostCodeIdentifier = "02100",
                    buyerCountryCode = "FI",
                    buyerCountryName = "Finland"
                )
            ),
            invoiceDetails = createMinimalInvoice().invoiceDetails.copy(
                invoicingPeriodStartDate = LocalDate.of(2024, 3, 1),
                invoicingPeriodEndDate = LocalDate.of(2024, 3, 31),
                vatSpecificationDetails = listOf(
                    VatSpecificationDetails(
                        vatBaseAmount = BigDecimal("100.00"),
                        vatRatePercent = BigDecimal("24.00"),
                        vatRateAmount = BigDecimal("24.00")
                    )
                ),
                paymentTermsDetails = listOf(
                    PaymentTermsDetails(
                        paymentTermsFreeText = "Net 30 days",
                        invoiceDueDate = LocalDate.of(2024, 4, 14)
                    )
                )
            )
        )
    }

    private fun createMultiRowInvoice(): Finvoice {
        return createMinimalInvoice().copy(
            invoiceDetails = createMinimalInvoice().invoiceDetails.copy(
                invoiceTotalVatExcludedAmount = BigDecimal("300.00"),
                invoiceTotalVatAmount = BigDecimal("72.00"),
                invoiceTotalVatIncludedAmount = BigDecimal("372.00")
            ),
            invoiceRows = listOf(
                InvoiceRow(
                    articleName = "Product A",
                    articleIdentifier = "PROD-A-001",
                    deliveredQuantity = listOf(Quantity(amount = BigDecimal("1"))),
                    unitPriceAmount = BigDecimal("100.00"),
                    rowVatRatePercent = BigDecimal("24.00"),
                    rowVatAmount = BigDecimal("24.00"),
                    rowVatExcludedAmount = BigDecimal("100.00"),
                    rowAmount = BigDecimal("124.00")
                ),
                InvoiceRow(
                    articleName = "Product B",
                    articleIdentifier = "PROD-B-001",
                    deliveredQuantity = listOf(Quantity(amount = BigDecimal("2"))),
                    unitPriceAmount = BigDecimal("100.00"),
                    rowVatRatePercent = BigDecimal("24.00"),
                    rowVatAmount = BigDecimal("48.00"),
                    rowVatExcludedAmount = BigDecimal("200.00"),
                    rowAmount = BigDecimal("248.00")
                )
            ),
            epiDetails = createMinimalInvoice().epiDetails.copy(
                epiPaymentInstructionDetails = createMinimalInvoice().epiDetails.epiPaymentInstructionDetails.copy(
                    epiInstructedAmount = BigDecimal("372.00")
                )
            )
        )
    }
}
