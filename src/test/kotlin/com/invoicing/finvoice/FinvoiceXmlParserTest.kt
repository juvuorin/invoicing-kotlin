package com.invoicing.finvoice

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import java.math.BigDecimal
import java.time.LocalDate

/**
 * Tests for FinvoiceXmlParser - 15 tests
 */
class FinvoiceXmlParserTest {

    private val parser = FinvoiceXmlParser()

    @Test
    fun `should parse minimal valid Finvoice XML`() {
        val xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <Finvoice Version="3.0">
                <MessageTransmissionDetails>
                    <MessageIdentifier>MSG123</MessageIdentifier>
                    <MessageSenderDetails>
                        <FromIdentifier>003712345678</FromIdentifier>
                        <FromIntermediator>003723456789</FromIntermediator>
                    </MessageSenderDetails>
                    <MessageReceiverDetails>
                        <ToIdentifier>003798765432</ToIdentifier>
                        <ToIntermediator>003787654321</ToIntermediator>
                    </MessageReceiverDetails>
                    <MessageDetails>
                        <MessageTimeStamp Format="CCYYMMDD">20240315</MessageTimeStamp>
                    </MessageDetails>
                </MessageTransmissionDetails>
                <SellerPartyDetails>
                    <SellerPartyIdentifier>003712345678</SellerPartyIdentifier>
                    <SellerOrganisationName>Acme Corporation</SellerOrganisationName>
                </SellerPartyDetails>
                <InvoiceDetails>
                    <InvoiceTypeCode>INV01</InvoiceTypeCode>
                    <InvoiceNumber>INV-001</InvoiceNumber>
                    <InvoiceDate Format="CCYYMMDD">20240315</InvoiceDate>
                    <InvoiceTotalVatExcludedAmount>100.00</InvoiceTotalVatExcludedAmount>
                    <InvoiceTotalVatAmount>24.00</InvoiceTotalVatAmount>
                    <InvoiceTotalVatIncludedAmount>124.00</InvoiceTotalVatIncludedAmount>
                </InvoiceDetails>
                <BuyerPartyDetails>
                    <BuyerPartyIdentifier>003798765432</BuyerPartyIdentifier>
                    <BuyerOrganisationName>Customer Ltd</BuyerOrganisationName>
                </BuyerPartyDetails>
                <InvoiceRow>
                    <ArticleName>Product A</ArticleName>
                    <DeliveredQuantity>1</DeliveredQuantity>
                    <UnitPriceAmount>100.00</UnitPriceAmount>
                    <RowVatRatePercent>24.00</RowVatRatePercent>
                    <RowVatAmount>24.00</RowVatAmount>
                    <RowVatExcludedAmount>100.00</RowVatExcludedAmount>
                    <RowAmount>124.00</RowAmount>
                </InvoiceRow>
                <EpiDetails>
                    <EpiIdentificationDetails>
                        <EpiDate Format="CCYYMMDD">20240315</EpiDate>
                        <EpiReference>12345</EpiReference>
                    </EpiIdentificationDetails>
                    <EpiPartyDetails>
                        <EpiBfiPartyDetails>
                            <EpiBfiIdentifier>NDEAFIHH</EpiBfiIdentifier>
                        </EpiBfiPartyDetails>
                        <EpiBeneficiaryPartyDetails>
                            <EpiNameAddressDetails>Acme Corporation</EpiNameAddressDetails>
                            <EpiAccountID IdentificationSchemeName="IBAN">FI2112345600000785</EpiAccountID>
                        </EpiBeneficiaryPartyDetails>
                    </EpiPartyDetails>
                    <EpiPaymentInstructionDetails>
                        <EpiRemittanceInfoIdentifier>12345</EpiRemittanceInfoIdentifier>
                        <EpiInstructedAmount>124.00</EpiInstructedAmount>
                        <EpiCharge ChargeOption="SHA"/>
                        <EpiDateOptionDate Format="CCYYMMDD">20240329</EpiDateOptionDate>
                    </EpiPaymentInstructionDetails>
                </EpiDetails>
            </Finvoice>
        """.trimIndent()

        val finvoice = parser.parse(xml)

        assertEquals("3.0", finvoice.version)
        assertEquals("MSG123", finvoice.messageTransmissionDetails.messageIdentifier)
        assertEquals("INV-001", finvoice.invoiceDetails.invoiceNumber)
        assertEquals("Acme Corporation", finvoice.sellerPartyDetails.sellerOrganisationName[0])
    }

    @Test
    fun `should parse dates with Format=CCYYMMDD attribute`() {
        val xml = createMinimalXml()
        val finvoice = parser.parse(xml)

        assertEquals(LocalDate.of(2024, 3, 15), finvoice.messageTransmissionDetails.messageDetails.messageTimeStamp)
        assertEquals(LocalDate.of(2024, 3, 15), finvoice.invoiceDetails.invoiceDate)
        assertEquals(LocalDate.of(2024, 3, 15), finvoice.epiDetails.epiIdentificationDetails.epiDate)
        assertEquals(LocalDate.of(2024, 3, 29), finvoice.epiDetails.epiPaymentInstructionDetails.epiDateOptionDate)
    }

    @Test
    fun `should parse EpiCharge with ChargeOption attribute`() {
        val xml = createMinimalXml()
        val finvoice = parser.parse(xml)

        assertEquals("SHA", finvoice.epiDetails.epiPaymentInstructionDetails.epiCharge)
    }

    @Test
    fun `should parse EpiAccountID with IdentificationSchemeName attribute`() {
        val xml = createMinimalXml()
        val finvoice = parser.parse(xml)

        assertEquals("FI2112345600000785", finvoice.epiDetails.epiPartyDetails.epiBeneficiaryPartyDetails.epiAccountID.value)
        assertEquals("IBAN", finvoice.epiDetails.epiPartyDetails.epiBeneficiaryPartyDetails.epiAccountID.identificationSchemeName)
    }

    @Test
    fun `should parse SellerCommunicationDetails as top-level element`() {
        val xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <Finvoice Version="3.0">
                ${getMessageTransmissionDetailsXml()}
                <SellerPartyDetails>
                    <SellerPartyIdentifier>003712345678</SellerPartyIdentifier>
                    <SellerOrganisationName>Acme Corporation</SellerOrganisationName>
                </SellerPartyDetails>
                <SellerCommunicationDetails>
                    <SellerPhoneNumberIdentifier>+358401234567</SellerPhoneNumberIdentifier>
                    <SellerEmailaddressIdentifier>seller@example.com</SellerEmailaddressIdentifier>
                </SellerCommunicationDetails>
                ${getInvoiceDetailsXml()}
                ${getBuyerPartyDetailsXml()}
                ${getInvoiceRowXml()}
                ${getEpiDetailsXml()}
            </Finvoice>
        """.trimIndent()

        val finvoice = parser.parse(xml)

        assertNotNull(finvoice.sellerCommunicationDetails)
        assertEquals("+358401234567", finvoice.sellerCommunicationDetails?.sellerPhoneNumberIdentifier)
        assertEquals("seller@example.com", finvoice.sellerCommunicationDetails?.sellerEmailaddressIdentifier)
    }

    @Test
    fun `should parse BuyerCommunicationDetails as top-level element`() {
        val xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <Finvoice Version="3.0">
                ${getMessageTransmissionDetailsXml()}
                ${getSellerPartyDetailsXml()}
                ${getInvoiceDetailsXml()}
                <BuyerPartyDetails>
                    <BuyerPartyIdentifier>003798765432</BuyerPartyIdentifier>
                    <BuyerOrganisationName>Customer Ltd</BuyerOrganisationName>
                </BuyerPartyDetails>
                <BuyerCommunicationDetails>
                    <BuyerPhoneNumberIdentifier>+358409876543</BuyerPhoneNumberIdentifier>
                    <BuyerEmailaddressIdentifier>buyer@example.com</BuyerEmailaddressIdentifier>
                </BuyerCommunicationDetails>
                ${getInvoiceRowXml()}
                ${getEpiDetailsXml()}
            </Finvoice>
        """.trimIndent()

        val finvoice = parser.parse(xml)

        assertNotNull(finvoice.buyerCommunicationDetails)
        assertEquals("+358409876543", finvoice.buyerCommunicationDetails?.buyerPhoneNumberIdentifier)
        assertEquals("buyer@example.com", finvoice.buyerCommunicationDetails?.buyerEmailaddressIdentifier)
    }

    @Test
    fun `should parse CountryCode in postal address details`() {
        val xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <Finvoice Version="3.0">
                ${getMessageTransmissionDetailsXml()}
                <SellerPartyDetails>
                    <SellerPartyIdentifier>003712345678</SellerPartyIdentifier>
                    <SellerOrganisationName>Acme Corporation</SellerOrganisationName>
                    <SellerPostalAddressDetails>
                        <SellerStreetName>Test Street 1</SellerStreetName>
                        <SellerTownName>Helsinki</SellerTownName>
                        <SellerPostCodeIdentifier>00100</SellerPostCodeIdentifier>
                        <CountryCode>FI</CountryCode>
                        <CountryName>Finland</CountryName>
                    </SellerPostalAddressDetails>
                </SellerPartyDetails>
                ${getInvoiceDetailsXml()}
                ${getBuyerPartyDetailsXml()}
                ${getInvoiceRowXml()}
                ${getEpiDetailsXml()}
            </Finvoice>
        """.trimIndent()

        val finvoice = parser.parse(xml)

        assertNotNull(finvoice.sellerPartyDetails.sellerPostalAddressDetails)
        assertEquals("FI", finvoice.sellerPartyDetails.sellerPostalAddressDetails?.countryCode)
        assertEquals("Finland", finvoice.sellerPartyDetails.sellerPostalAddressDetails?.countryName)
    }

    @Test
    fun `should parse BigDecimal values correctly`() {
        val xml = createMinimalXml()
        val finvoice = parser.parse(xml)

        assertEquals(BigDecimal("100.00"), finvoice.invoiceDetails.invoiceTotalVatExcludedAmount)
        assertEquals(BigDecimal("24.00"), finvoice.invoiceDetails.invoiceTotalVatAmount)
        assertEquals(BigDecimal("124.00"), finvoice.invoiceDetails.invoiceTotalVatIncludedAmount)
        assertEquals(BigDecimal("1"), finvoice.invoiceRows[0].deliveredQuantity)
        assertEquals(BigDecimal("100.00"), finvoice.invoiceRows[0].unitPriceAmount)
    }

    @Test
    fun `should parse multiple organisation names`() {
        val xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <Finvoice Version="3.0">
                ${getMessageTransmissionDetailsXml()}
                <SellerPartyDetails>
                    <SellerPartyIdentifier>003712345678</SellerPartyIdentifier>
                    <SellerOrganisationName>Acme Corporation</SellerOrganisationName>
                    <SellerOrganisationName>Trading as Acme</SellerOrganisationName>
                </SellerPartyDetails>
                ${getInvoiceDetailsXml()}
                ${getBuyerPartyDetailsXml()}
                ${getInvoiceRowXml()}
                ${getEpiDetailsXml()}
            </Finvoice>
        """.trimIndent()

        val finvoice = parser.parse(xml)

        assertEquals(2, finvoice.sellerPartyDetails.sellerOrganisationName.size)
        assertEquals("Acme Corporation", finvoice.sellerPartyDetails.sellerOrganisationName[0])
        assertEquals("Trading as Acme", finvoice.sellerPartyDetails.sellerOrganisationName[1])
    }

    @Test
    fun `should parse multiple invoice rows`() {
        val xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <Finvoice Version="3.0">
                ${getMessageTransmissionDetailsXml()}
                ${getSellerPartyDetailsXml()}
                ${getInvoiceDetailsXml()}
                ${getBuyerPartyDetailsXml()}
                <InvoiceRow>
                    <ArticleName>Product A</ArticleName>
                    <DeliveredQuantity>1</DeliveredQuantity>
                    <UnitPriceAmount>100.00</UnitPriceAmount>
                    <RowVatRatePercent>24.00</RowVatRatePercent>
                    <RowVatAmount>24.00</RowVatAmount>
                    <RowVatExcludedAmount>100.00</RowVatExcludedAmount>
                    <RowAmount>124.00</RowAmount>
                </InvoiceRow>
                <InvoiceRow>
                    <ArticleName>Product B</ArticleName>
                    <DeliveredQuantity>2</DeliveredQuantity>
                    <UnitPriceAmount>50.00</UnitPriceAmount>
                    <RowVatRatePercent>24.00</RowVatRatePercent>
                    <RowVatAmount>24.00</RowVatAmount>
                    <RowVatExcludedAmount>100.00</RowVatExcludedAmount>
                    <RowAmount>124.00</RowAmount>
                </InvoiceRow>
                ${getEpiDetailsXml()}
            </Finvoice>
        """.trimIndent()

        val finvoice = parser.parse(xml)

        assertEquals(2, finvoice.invoiceRows.size)
        assertEquals("Product A", finvoice.invoiceRows[0].articleName)
        assertEquals("Product B", finvoice.invoiceRows[1].articleName)
    }

    @Test
    fun `should parse VatSpecificationDetails`() {
        val xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <Finvoice Version="3.0">
                ${getMessageTransmissionDetailsXml()}
                ${getSellerPartyDetailsXml()}
                ${getInvoiceDetailsXml()}
                ${getBuyerPartyDetailsXml()}
                ${getInvoiceRowXml()}
                ${getEpiDetailsXml()}
                <VatSpecificationDetails>
                    <VatBaseAmount>100.00</VatBaseAmount>
                    <VatRatePercent>24.00</VatRatePercent>
                    <VatRateAmount>24.00</VatRateAmount>
                </VatSpecificationDetails>
            </Finvoice>
        """.trimIndent()

        val finvoice = parser.parse(xml)

        assertNotNull(finvoice.vatSpecificationDetails)
        assertEquals(1, finvoice.vatSpecificationDetails?.size)
        assertEquals(BigDecimal("100.00"), finvoice.vatSpecificationDetails?.get(0)?.vatBaseAmount)
        assertEquals(BigDecimal("24.00"), finvoice.vatSpecificationDetails?.get(0)?.vatRatePercent)
    }

    @Test
    fun `should parse PaymentTermsDetails`() {
        val xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <Finvoice Version="3.0">
                ${getMessageTransmissionDetailsXml()}
                ${getSellerPartyDetailsXml()}
                ${getInvoiceDetailsXml()}
                ${getBuyerPartyDetailsXml()}
                ${getInvoiceRowXml()}
                ${getEpiDetailsXml()}
                <PaymentTermsDetails>
                    <PaymentTermsFreeText>Net 30 days</PaymentTermsFreeText>
                    <InvoiceDueDate Format="CCYYMMDD">20240414</InvoiceDueDate>
                </PaymentTermsDetails>
            </Finvoice>
        """.trimIndent()

        val finvoice = parser.parse(xml)

        assertNotNull(finvoice.paymentTermsDetails)
        assertEquals("Net 30 days", finvoice.paymentTermsDetails?.paymentTermsFreeText)
        assertEquals(LocalDate.of(2024, 4, 14), finvoice.paymentTermsDetails?.invoiceDueDate)
    }

    @Test
    fun `should parse optional fields as null when not present`() {
        val xml = createMinimalXml()
        val finvoice = parser.parse(xml)

        assertNull(finvoice.sellerCommunicationDetails)
        assertNull(finvoice.buyerCommunicationDetails)
        assertNull(finvoice.sellerInformationDetails)
        assertNull(finvoice.buyerInformationDetails)
        assertNull(finvoice.deliveryDetails)
        assertNull(finvoice.vatSpecificationDetails)
        assertNull(finvoice.paymentTermsDetails)
    }

    @Test
    fun `should parse SellerInformationDetails with VAT identifier`() {
        val xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <Finvoice Version="3.0">
                ${getMessageTransmissionDetailsXml()}
                ${getSellerPartyDetailsXml()}
                <SellerInformationDetails>
                    <SellerVatIdentifier>FI12345678</SellerVatIdentifier>
                </SellerInformationDetails>
                ${getInvoiceDetailsXml()}
                ${getBuyerPartyDetailsXml()}
                ${getInvoiceRowXml()}
                ${getEpiDetailsXml()}
            </Finvoice>
        """.trimIndent()

        val finvoice = parser.parse(xml)

        assertNotNull(finvoice.sellerInformationDetails)
        assertEquals("FI12345678", finvoice.sellerInformationDetails?.sellerVatIdentifier)
    }

    @Test
    fun `should parse AttachmentMessageDetails`() {
        val xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <Finvoice Version="3.0">
                ${getMessageTransmissionDetailsXml()}
                ${getSellerPartyDetailsXml()}
                ${getInvoiceDetailsXml()}
                ${getBuyerPartyDetailsXml()}
                ${getInvoiceRowXml()}
                ${getEpiDetailsXml()}
                <AttachmentMessageDetails>
                    <AttachmentMessageHeaderText>Invoice PDF</AttachmentMessageHeaderText>
                    <AttachmentMessageFilename>invoice.pdf</AttachmentMessageFilename>
                </AttachmentMessageDetails>
            </Finvoice>
        """.trimIndent()

        val finvoice = parser.parse(xml)

        assertNotNull(finvoice.attachmentMessageDetails)
        assertEquals(1, finvoice.attachmentMessageDetails?.size)
        assertEquals("invoice.pdf", finvoice.attachmentMessageDetails?.get(0)?.attachmentMessageFilename)
        assertEquals("Invoice PDF", finvoice.attachmentMessageDetails?.get(0)?.attachmentMessageHeaderText)
    }

    // Helper functions
    private fun createMinimalXml(): String {
        return """
            <?xml version="1.0" encoding="UTF-8"?>
            <Finvoice Version="3.0">
                ${getMessageTransmissionDetailsXml()}
                ${getSellerPartyDetailsXml()}
                ${getInvoiceDetailsXml()}
                ${getBuyerPartyDetailsXml()}
                ${getInvoiceRowXml()}
                ${getEpiDetailsXml()}
            </Finvoice>
        """.trimIndent()
    }

    private fun getMessageTransmissionDetailsXml(): String {
        return """
            <MessageTransmissionDetails>
                <MessageIdentifier>MSG123</MessageIdentifier>
                <MessageSenderDetails>
                    <FromIdentifier>003712345678</FromIdentifier>
                    <FromIntermediator>003723456789</FromIntermediator>
                </MessageSenderDetails>
                <MessageReceiverDetails>
                    <ToIdentifier>003798765432</ToIdentifier>
                    <ToIntermediator>003787654321</ToIntermediator>
                </MessageReceiverDetails>
                <MessageDetails>
                    <MessageTimeStamp Format="CCYYMMDD">20240315</MessageTimeStamp>
                </MessageDetails>
            </MessageTransmissionDetails>
        """.trimIndent()
    }

    private fun getSellerPartyDetailsXml(): String {
        return """
            <SellerPartyDetails>
                <SellerPartyIdentifier>003712345678</SellerPartyIdentifier>
                <SellerOrganisationName>Acme Corporation</SellerOrganisationName>
            </SellerPartyDetails>
        """.trimIndent()
    }

    private fun getInvoiceDetailsXml(): String {
        return """
            <InvoiceDetails>
                <InvoiceTypeCode>INV01</InvoiceTypeCode>
                <InvoiceNumber>INV-001</InvoiceNumber>
                <InvoiceDate Format="CCYYMMDD">20240315</InvoiceDate>
                <InvoiceTotalVatExcludedAmount>100.00</InvoiceTotalVatExcludedAmount>
                <InvoiceTotalVatAmount>24.00</InvoiceTotalVatAmount>
                <InvoiceTotalVatIncludedAmount>124.00</InvoiceTotalVatIncludedAmount>
            </InvoiceDetails>
        """.trimIndent()
    }

    private fun getBuyerPartyDetailsXml(): String {
        return """
            <BuyerPartyDetails>
                <BuyerPartyIdentifier>003798765432</BuyerPartyIdentifier>
                <BuyerOrganisationName>Customer Ltd</BuyerOrganisationName>
            </BuyerPartyDetails>
        """.trimIndent()
    }

    private fun getInvoiceRowXml(): String {
        return """
            <InvoiceRow>
                <ArticleName>Product A</ArticleName>
                <DeliveredQuantity>1</DeliveredQuantity>
                <UnitPriceAmount>100.00</UnitPriceAmount>
                <RowVatRatePercent>24.00</RowVatRatePercent>
                <RowVatAmount>24.00</RowVatAmount>
                <RowVatExcludedAmount>100.00</RowVatExcludedAmount>
                <RowAmount>124.00</RowAmount>
            </InvoiceRow>
        """.trimIndent()
    }

    private fun getEpiDetailsXml(): String {
        return """
            <EpiDetails>
                <EpiIdentificationDetails>
                    <EpiDate Format="CCYYMMDD">20240315</EpiDate>
                    <EpiReference>12345</EpiReference>
                </EpiIdentificationDetails>
                <EpiPartyDetails>
                    <EpiBfiPartyDetails>
                        <EpiBfiIdentifier>NDEAFIHH</EpiBfiIdentifier>
                    </EpiBfiPartyDetails>
                    <EpiBeneficiaryPartyDetails>
                        <EpiNameAddressDetails>Acme Corporation</EpiNameAddressDetails>
                        <EpiAccountID IdentificationSchemeName="IBAN">FI2112345600000785</EpiAccountID>
                    </EpiBeneficiaryPartyDetails>
                </EpiPartyDetails>
                <EpiPaymentInstructionDetails>
                    <EpiRemittanceInfoIdentifier>12345</EpiRemittanceInfoIdentifier>
                    <EpiInstructedAmount>124.00</EpiInstructedAmount>
                    <EpiCharge ChargeOption="SHA"/>
                    <EpiDateOptionDate Format="CCYYMMDD">20240329</EpiDateOptionDate>
                </EpiPaymentInstructionDetails>
            </EpiDetails>
        """.trimIndent()
    }
}
