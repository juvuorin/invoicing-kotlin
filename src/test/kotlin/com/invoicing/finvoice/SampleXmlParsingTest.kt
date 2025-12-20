package com.invoicing.finvoice

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import java.math.BigDecimal
import java.time.LocalDate

/**
 * Tests for parsing sample XML documents - 17 tests
 */
class SampleXmlParsingTest {

    private val parser = FinvoiceXmlParser()

    @Test
    fun `should parse invoice with all required fields`() {
        val xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <Finvoice Version="3.0">
                <MessageTransmissionDetails>
                    <MessageIdentifier>MSG001</MessageIdentifier>
                    <MessageSenderDetails>
                        <FromIdentifier>003712345678</FromIdentifier>
                        <FromIntermediator>DABAFIHH</FromIntermediator>
                    </MessageSenderDetails>
                    <MessageReceiverDetails>
                        <ToIdentifier>003798765432</ToIdentifier>
                        <ToIntermediator>DABAFIHH</ToIntermediator>
                    </MessageReceiverDetails>
                    <MessageDetails>
                        <MessageTimeStamp Format="CCYYMMDD">20240315</MessageTimeStamp>
                    </MessageDetails>
                </MessageTransmissionDetails>
                <SellerPartyDetails>
                    <SellerPartyIdentifier>003712345678</SellerPartyIdentifier>
                    <SellerOrganisationName>Test Seller</SellerOrganisationName>
                </SellerPartyDetails>
                <InvoiceDetails>
                    <InvoiceTypeCode>INV01</InvoiceTypeCode>
                    <InvoiceNumber>TEST-001</InvoiceNumber>
                    <InvoiceDate Format="CCYYMMDD">20240315</InvoiceDate>
                    <InvoiceTotalVatExcludedAmount>100.00</InvoiceTotalVatExcludedAmount>
                    <InvoiceTotalVatAmount>24.00</InvoiceTotalVatAmount>
                    <InvoiceTotalVatIncludedAmount>124.00</InvoiceTotalVatIncludedAmount>
                </InvoiceDetails>
                <BuyerPartyDetails>
                    <BuyerPartyIdentifier>003798765432</BuyerPartyIdentifier>
                    <BuyerOrganisationName>Test Buyer</BuyerOrganisationName>
                </BuyerPartyDetails>
                <InvoiceRow>
                    <ArticleName>Test Product</ArticleName>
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
                            <EpiBfiIdentifier>DABAFIHH</EpiBfiIdentifier>
                        </EpiBfiPartyDetails>
                        <EpiBeneficiaryPartyDetails>
                            <EpiNameAddressDetails>Test Seller</EpiNameAddressDetails>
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

        val invoice = parser.parse(xml)

        assertNotNull(invoice)
        assertEquals("TEST-001", invoice.invoiceDetails.invoiceNumber)
    }

    @Test
    fun `should parse seller information details`() {
        val xml = createXmlWithSellerInfo()
        val invoice = parser.parse(xml)

        assertNotNull(invoice.sellerInformationDetails)
        assertEquals("FI12345678", invoice.sellerInformationDetails?.sellerVatIdentifier)
    }

    @Test
    fun `should parse buyer information details`() {
        val xml = createXmlWithBuyerInfo()
        val invoice = parser.parse(xml)

        assertNotNull(invoice.buyerInformationDetails)
        assertEquals("FI98765432", invoice.buyerInformationDetails?.buyerVatIdentifier)
    }

    @Test
    fun `should parse invoice with multiple rows`() {
        val xml = createXmlWithMultipleRows()
        val invoice = parser.parse(xml)

        assertEquals(3, invoice.invoiceRows.size)
        assertEquals("Item 1", invoice.invoiceRows[0].articleName)
        assertEquals("Item 2", invoice.invoiceRows[1].articleName)
        assertEquals("Item 3", invoice.invoiceRows[2].articleName)
    }

    @Test
    fun `should parse row with all quantity fields`() {
        val xml = createXmlWithDetailedRow()
        val invoice = parser.parse(xml)

        val row = invoice.invoiceRows[0]
        assertEquals(BigDecimal("10"), row.offeredQuantity)
        assertEquals(BigDecimal("8"), row.deliveredQuantity)
        assertEquals(BigDecimal("10"), row.orderedQuantity)
        assertEquals(BigDecimal("8"), row.confirmedQuantity)
    }

    @Test
    fun `should parse row with discount details`() {
        val xml = createXmlWithRowDiscount()
        val invoice = parser.parse(xml)

        val row = invoice.invoiceRows[0]
        assertEquals(BigDecimal("10.00"), row.rowDiscountPercent)
        assertEquals(BigDecimal("10.00"), row.rowDiscountAmount)
        assertEquals("Volume discount", row.rowDiscountTypeText)
    }

    @Test
    fun `should parse invoice with delivery details`() {
        val xml = createXmlWithDeliveryDetails()
        val invoice = parser.parse(xml)

        assertNotNull(invoice.deliveryDetails)
        assertEquals(LocalDate.of(2024, 3, 20), invoice.deliveryDetails?.deliveryDate)
        assertEquals("Courier", invoice.deliveryDetails?.deliveryMethodText)
    }

    @Test
    fun `should parse invoice with delivery party`() {
        val xml = createXmlWithDeliveryParty()
        val invoice = parser.parse(xml)

        assertNotNull(invoice.deliveryPartyDetails)
        assertEquals("003799999999", invoice.deliveryPartyDetails?.deliveryPartyIdentifier)
        assertEquals("Warehouse Location", invoice.deliveryPartyDetails?.deliveryOrganisationName?.get(0))
    }

    @Test
    fun `should parse invoice with invoice recipient`() {
        val xml = createXmlWithInvoiceRecipient()
        val invoice = parser.parse(xml)

        assertNotNull(invoice.invoiceRecipientDetails)
        assertEquals("003788888888", invoice.invoiceRecipientDetails?.invoiceRecipientPartyIdentifier)
        assertEquals("Accounting Department", invoice.invoiceRecipientDetails?.invoiceRecipientOrganisationName?.get(0))
    }

    @Test
    fun `should parse invoice with attachment`() {
        val xml = createXmlWithAttachment()
        val invoice = parser.parse(xml)

        assertNotNull(invoice.attachmentMessageDetails)
        assertEquals(1, invoice.attachmentMessageDetails?.size)
        assertEquals("invoice.pdf", invoice.attachmentMessageDetails?.get(0)?.attachmentMessageFilename)
        assertEquals("Invoice document", invoice.attachmentMessageDetails?.get(0)?.attachmentMessageHeaderText)
    }

    @Test
    fun `should parse dates in various positions`() {
        val xml = createXmlWithMultipleDates()
        val invoice = parser.parse(xml)

        assertEquals(LocalDate.of(2024, 3, 15), invoice.invoiceDetails.invoiceDate)
        assertEquals(LocalDate.of(2024, 3, 1), invoice.invoiceDetails.invoicingPeriodStartDate)
        assertEquals(LocalDate.of(2024, 3, 31), invoice.invoiceDetails.invoicingPeriodEndDate)
        assertEquals(LocalDate.of(2024, 4, 14), invoice.paymentTermsDetails?.invoiceDueDate)
    }

    @Test
    fun `should parse BigDecimal amounts with different precisions`() {
        val xml = createXmlWithVariousPrecisions()
        val invoice = parser.parse(xml)

        assertEquals(BigDecimal("100.00"), invoice.invoiceDetails.invoiceTotalVatExcludedAmount)
        assertEquals(BigDecimal("24.00"), invoice.invoiceDetails.invoiceTotalVatAmount)
        assertEquals(BigDecimal("124.00"), invoice.invoiceDetails.invoiceTotalVatIncludedAmount)
        assertEquals(BigDecimal("1.5"), invoice.invoiceRows[0].deliveredQuantity)
        assertEquals(BigDecimal("66.67"), invoice.invoiceRows[0].unitPriceAmount)
    }

    @Test
    fun `should parse invoice with definition details`() {
        val xml = createXmlWithDefinitions()
        val invoice = parser.parse(xml)

        assertNotNull(invoice.invoiceDetails.definitionDetails)
        assertEquals(2, invoice.invoiceDetails.definitionDetails?.size)
        assertEquals("Project Code", invoice.invoiceDetails.definitionDetails?.get(0)?.definitionHeaderText)
        assertEquals("PRJ-2024-001", invoice.invoiceDetails.definitionDetails?.get(0)?.definitionValue)
    }

    @Test
    fun `should parse invoice with free text fields`() {
        val xml = createXmlWithFreeText()
        val invoice = parser.parse(xml)

        assertNotNull(invoice.invoiceDetails.invoiceFreeText)
        assertEquals(2, invoice.invoiceDetails.invoiceFreeText?.size)
        assertEquals("Thank you for your business!", invoice.invoiceDetails.invoiceFreeText?.get(0))
        assertEquals("Payment terms: Net 30", invoice.invoiceDetails.invoiceFreeText?.get(1))
    }

    @Test
    fun `should parse invoice with row free text`() {
        val xml = createXmlWithRowFreeText()
        val invoice = parser.parse(xml)

        val row = invoice.invoiceRows[0]
        assertNotNull(row.rowFreeText)
        assertEquals(1, row.rowFreeText?.size)
        assertEquals("Special handling required", row.rowFreeText?.get(0))
    }

    @Test
    fun `should parse invoice with payment terms and cash discount`() {
        val xml = createXmlWithPaymentTerms()
        val invoice = parser.parse(xml)

        assertNotNull(invoice.paymentTermsDetails)
        assertEquals("Net 30 days, 2% if paid within 10 days", invoice.paymentTermsDetails?.paymentTermsFreeText)
        assertEquals(LocalDate.of(2024, 3, 25), invoice.paymentTermsDetails?.cashDiscountDate)
        assertEquals(BigDecimal("2.00"), invoice.paymentTermsDetails?.cashDiscountPercent)
    }

    @Test
    fun `should handle empty optional fields gracefully`() {
        val xml = createMinimalXml()
        val invoice = parser.parse(xml)

        assertNull(invoice.sellerCommunicationDetails)
        assertNull(invoice.sellerInformationDetails)
        assertNull(invoice.buyerCommunicationDetails)
        assertNull(invoice.buyerInformationDetails)
        assertNull(invoice.deliveryDetails)
        assertNull(invoice.deliveryPartyDetails)
        assertNull(invoice.invoiceRecipientDetails)
        assertNull(invoice.vatSpecificationDetails)
        assertNull(invoice.paymentTermsDetails)
        assertNull(invoice.attachmentMessageDetails)
    }

    // Helper functions to create sample XML documents
    private fun createMinimalXml(): String = """
        <?xml version="1.0" encoding="UTF-8"?>
        <Finvoice Version="3.0">
            <MessageTransmissionDetails>
                <MessageIdentifier>MSG001</MessageIdentifier>
                <MessageSenderDetails>
                    <FromIdentifier>003712345678</FromIdentifier>
                    <FromIntermediator>DABAFIHH</FromIntermediator>
                </MessageSenderDetails>
                <MessageReceiverDetails>
                    <ToIdentifier>003798765432</ToIdentifier>
                    <ToIntermediator>DABAFIHH</ToIntermediator>
                </MessageReceiverDetails>
                <MessageDetails>
                    <MessageTimeStamp Format="CCYYMMDD">20240315</MessageTimeStamp>
                </MessageDetails>
            </MessageTransmissionDetails>
            <SellerPartyDetails>
                <SellerPartyIdentifier>003712345678</SellerPartyIdentifier>
                <SellerOrganisationName>Test Seller</SellerOrganisationName>
            </SellerPartyDetails>
            <InvoiceDetails>
                <InvoiceTypeCode>INV01</InvoiceTypeCode>
                <InvoiceNumber>TEST-001</InvoiceNumber>
                <InvoiceDate Format="CCYYMMDD">20240315</InvoiceDate>
                <InvoiceTotalVatExcludedAmount>100.00</InvoiceTotalVatExcludedAmount>
                <InvoiceTotalVatAmount>24.00</InvoiceTotalVatAmount>
                <InvoiceTotalVatIncludedAmount>124.00</InvoiceTotalVatIncludedAmount>
            </InvoiceDetails>
            <BuyerPartyDetails>
                <BuyerPartyIdentifier>003798765432</BuyerPartyIdentifier>
                <BuyerOrganisationName>Test Buyer</BuyerOrganisationName>
            </BuyerPartyDetails>
            <InvoiceRow>
                <ArticleName>Test Product</ArticleName>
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
                        <EpiBfiIdentifier>DABAFIHH</EpiBfiIdentifier>
                    </EpiBfiPartyDetails>
                    <EpiBeneficiaryPartyDetails>
                        <EpiNameAddressDetails>Test Seller</EpiNameAddressDetails>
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

    private fun createXmlWithSellerInfo(): String = createMinimalXml().replace(
        "<InvoiceDetails>",
        """
        <SellerInformationDetails>
            <SellerVatIdentifier>FI12345678</SellerVatIdentifier>
        </SellerInformationDetails>
        <InvoiceDetails>
        """.trimIndent()
    )

    private fun createXmlWithBuyerInfo(): String = createMinimalXml().replace(
        "<InvoiceRow>",
        """
        <BuyerInformationDetails>
            <BuyerVatIdentifier>FI98765432</BuyerVatIdentifier>
        </BuyerInformationDetails>
        <InvoiceRow>
        """.trimIndent()
    )

    private fun createXmlWithMultipleRows(): String = createMinimalXml().replace(
        """<InvoiceRow>
                <ArticleName>Test Product</ArticleName>
                <DeliveredQuantity>1</DeliveredQuantity>
                <UnitPriceAmount>100.00</UnitPriceAmount>
                <RowVatRatePercent>24.00</RowVatRatePercent>
                <RowVatAmount>24.00</RowVatAmount>
                <RowVatExcludedAmount>100.00</RowVatExcludedAmount>
                <RowAmount>124.00</RowAmount>
            </InvoiceRow>""",
        """<InvoiceRow>
                <ArticleName>Item 1</ArticleName>
                <DeliveredQuantity>1</DeliveredQuantity>
                <UnitPriceAmount>40.00</UnitPriceAmount>
                <RowVatRatePercent>24.00</RowVatRatePercent>
                <RowVatAmount>9.60</RowVatAmount>
                <RowVatExcludedAmount>40.00</RowVatExcludedAmount>
                <RowAmount>49.60</RowAmount>
            </InvoiceRow>
            <InvoiceRow>
                <ArticleName>Item 2</ArticleName>
                <DeliveredQuantity>2</DeliveredQuantity>
                <UnitPriceAmount>20.00</UnitPriceAmount>
                <RowVatRatePercent>24.00</RowVatRatePercent>
                <RowVatAmount>9.60</RowVatAmount>
                <RowVatExcludedAmount>40.00</RowVatExcludedAmount>
                <RowAmount>49.60</RowAmount>
            </InvoiceRow>
            <InvoiceRow>
                <ArticleName>Item 3</ArticleName>
                <DeliveredQuantity>1</DeliveredQuantity>
                <UnitPriceAmount>20.00</UnitPriceAmount>
                <RowVatRatePercent>24.00</RowVatRatePercent>
                <RowVatAmount>4.80</RowVatAmount>
                <RowVatExcludedAmount>20.00</RowVatExcludedAmount>
                <RowAmount>24.80</RowAmount>
            </InvoiceRow>"""
    )

    private fun createXmlWithDetailedRow(): String = createMinimalXml().replace(
        "<DeliveredQuantity>1</DeliveredQuantity>",
        """<OfferedQuantity>10</OfferedQuantity>
                <DeliveredQuantity>8</DeliveredQuantity>
                <OrderedQuantity>10</OrderedQuantity>
                <ConfirmedQuantity>8</ConfirmedQuantity>"""
    )

    private fun createXmlWithRowDiscount(): String = createMinimalXml().replace(
        "<RowVatRatePercent>",
        """<RowDiscountPercent>10.00</RowDiscountPercent>
                <RowDiscountAmount>10.00</RowDiscountAmount>
                <RowDiscountTypeText>Volume discount</RowDiscountTypeText>
                <RowVatRatePercent>"""
    )

    private fun createXmlWithDeliveryDetails(): String = createMinimalXml().replace(
        "<InvoiceRow>",
        """<DeliveryDetails>
                <DeliveryDate Format="CCYYMMDD">20240320</DeliveryDate>
                <DeliveryMethodText>Courier</DeliveryMethodText>
            </DeliveryDetails>
            <InvoiceRow>"""
    )

    private fun createXmlWithDeliveryParty(): String = createMinimalXml().replace(
        "<InvoiceRow>",
        """<DeliveryPartyDetails>
                <DeliveryPartyIdentifier>003799999999</DeliveryPartyIdentifier>
                <DeliveryOrganisationName>Warehouse Location</DeliveryOrganisationName>
            </DeliveryPartyDetails>
            <InvoiceRow>"""
    )

    private fun createXmlWithInvoiceRecipient(): String = createMinimalXml().replace(
        "<InvoiceRow>",
        """<InvoiceRecipientDetails>
                <InvoiceRecipientPartyIdentifier>003788888888</InvoiceRecipientPartyIdentifier>
                <InvoiceRecipientOrganisationName>Accounting Department</InvoiceRecipientOrganisationName>
            </InvoiceRecipientDetails>
            <InvoiceRow>"""
    )

    private fun createXmlWithAttachment(): String = createMinimalXml().replace(
        "</EpiDetails>",
        """</EpiDetails>
            <AttachmentMessageDetails>
                <AttachmentMessageHeaderText>Invoice document</AttachmentMessageHeaderText>
                <AttachmentMessageFilename>invoice.pdf</AttachmentMessageFilename>
            </AttachmentMessageDetails>"""
    )

    private fun createXmlWithMultipleDates(): String = createMinimalXml().replace(
        "<InvoiceTotalVatExcludedAmount>",
        """<InvoicingPeriodStartDate Format="CCYYMMDD">20240301</InvoicingPeriodStartDate>
                <InvoicingPeriodEndDate Format="CCYYMMDD">20240331</InvoicingPeriodEndDate>
                <InvoiceTotalVatExcludedAmount>"""
    ).replace(
        "</EpiDetails>",
        """</EpiDetails>
            <PaymentTermsDetails>
                <InvoiceDueDate Format="CCYYMMDD">20240414</InvoiceDueDate>
            </PaymentTermsDetails>"""
    )

    private fun createXmlWithVariousPrecisions(): String = createMinimalXml().replace(
        "<DeliveredQuantity>1</DeliveredQuantity>",
        "<DeliveredQuantity>1.5</DeliveredQuantity>"
    ).replace(
        "<UnitPriceAmount>100.00</UnitPriceAmount>",
        "<UnitPriceAmount>66.67</UnitPriceAmount>"
    )

    private fun createXmlWithDefinitions(): String = createMinimalXml().replace(
        "<InvoiceTotalVatExcludedAmount>",
        """<DefinitionDetails>
                <DefinitionHeaderText>Project Code</DefinitionHeaderText>
                <DefinitionValue>PRJ-2024-001</DefinitionValue>
            </DefinitionDetails>
            <DefinitionDetails>
                <DefinitionHeaderText>Cost Center</DefinitionHeaderText>
                <DefinitionValue>CC-100</DefinitionValue>
            </DefinitionDetails>
            <InvoiceTotalVatExcludedAmount>"""
    )

    private fun createXmlWithFreeText(): String = createMinimalXml().replace(
        "<InvoiceTotalVatExcludedAmount>",
        """<InvoiceFreeText>Thank you for your business!</InvoiceFreeText>
                <InvoiceFreeText>Payment terms: Net 30</InvoiceFreeText>
                <InvoiceTotalVatExcludedAmount>"""
    )

    private fun createXmlWithRowFreeText(): String = createMinimalXml().replace(
        "<RowVatRatePercent>",
        """<RowFreeText>Special handling required</RowFreeText>
                <RowVatRatePercent>"""
    )

    private fun createXmlWithPaymentTerms(): String = createMinimalXml().replace(
        "</EpiDetails>",
        """</EpiDetails>
            <PaymentTermsDetails>
                <PaymentTermsFreeText>Net 30 days, 2% if paid within 10 days</PaymentTermsFreeText>
                <CashDiscountDate Format="CCYYMMDD">20240325</CashDiscountDate>
                <CashDiscountPercent>2.00</CashDiscountPercent>
            </PaymentTermsDetails>"""
    )
}
