package com.invoicing.finvoice

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import java.math.BigDecimal
import java.time.LocalDate

/**
 * Round-trip tests: Generate XML -> Parse XML -> Compare - 4 tests
 */
class FinvoiceRoundTripTest {

    private val generator = FinvoiceXmlGenerator()
    private val parser = FinvoiceXmlParser()

    @Test
    fun `should round-trip minimal invoice`() {
        val original = createMinimalFinvoice()
        val xml = generator.generate(original)
        val parsed = parser.parse(xml)

        assertEquals(original.version, parsed.version)
        assertEquals(original.messageTransmissionDetails.messageIdentifier, parsed.messageTransmissionDetails.messageIdentifier)
        assertEquals(original.sellerPartyDetails.sellerPartyIdentifier, parsed.sellerPartyDetails.sellerPartyIdentifier)
        assertEquals(original.invoiceDetails.invoiceNumber, parsed.invoiceDetails.invoiceNumber)
        assertEquals(original.invoiceDetails.invoiceDate, parsed.invoiceDetails.invoiceDate)
        assertEquals(original.buyerPartyDetails.buyerPartyIdentifier, parsed.buyerPartyDetails.buyerPartyIdentifier)
        assertEquals(original.invoiceRows.size, parsed.invoiceRows.size)
        assertEquals(original.epiDetails.epiIdentificationDetails.epiReference, parsed.epiDetails.epiIdentificationDetails.epiReference)
    }

    @Test
    fun `should round-trip invoice with communication details`() {
        val original = createMinimalFinvoice().copy(
            sellerCommunicationDetails = SellerCommunicationDetails(
                sellerPhoneNumberIdentifier = "+358401234567",
                sellerEmailaddressIdentifier = "seller@example.com"
            ),
            buyerCommunicationDetails = BuyerCommunicationDetails(
                buyerPhoneNumberIdentifier = "+358409876543",
                buyerEmailaddressIdentifier = "buyer@example.com"
            )
        )

        val xml = generator.generate(original)
        val parsed = parser.parse(xml)

        assertNotNull(parsed.sellerCommunicationDetails)
        assertEquals(original.sellerCommunicationDetails?.sellerPhoneNumberIdentifier,
                     parsed.sellerCommunicationDetails?.sellerPhoneNumberIdentifier)
        assertEquals(original.sellerCommunicationDetails?.sellerEmailaddressIdentifier,
                     parsed.sellerCommunicationDetails?.sellerEmailaddressIdentifier)

        assertNotNull(parsed.buyerCommunicationDetails)
        assertEquals(original.buyerCommunicationDetails?.buyerPhoneNumberIdentifier,
                     parsed.buyerCommunicationDetails?.buyerPhoneNumberIdentifier)
        assertEquals(original.buyerCommunicationDetails?.buyerEmailaddressIdentifier,
                     parsed.buyerCommunicationDetails?.buyerEmailaddressIdentifier)
    }

    @Test
    fun `should round-trip invoice with VAT and payment terms`() {
        val original = createMinimalFinvoice().copy(
            vatSpecificationDetails = listOf(
                VatSpecificationDetails(
                    vatBaseAmount = BigDecimal("100.00"),
                    vatRatePercent = BigDecimal("24.00"),
                    vatRateAmount = BigDecimal("24.00"),
                    vatCode = "VAT24"
                )
            ),
            paymentTermsDetails = PaymentTermsDetails(
                paymentTermsFreeText = "Net 30 days",
                invoiceDueDate = LocalDate.of(2024, 4, 14),
                cashDiscountDate = LocalDate.of(2024, 3, 25),
                cashDiscountPercent = BigDecimal("2.00")
            )
        )

        val xml = generator.generate(original)
        val parsed = parser.parse(xml)

        assertNotNull(parsed.vatSpecificationDetails)
        assertEquals(1, parsed.vatSpecificationDetails?.size)
        assertEquals(original.vatSpecificationDetails?.get(0)?.vatBaseAmount,
                     parsed.vatSpecificationDetails?.get(0)?.vatBaseAmount)
        assertEquals(original.vatSpecificationDetails?.get(0)?.vatCode,
                     parsed.vatSpecificationDetails?.get(0)?.vatCode)

        assertNotNull(parsed.paymentTermsDetails)
        assertEquals(original.paymentTermsDetails?.paymentTermsFreeText,
                     parsed.paymentTermsDetails?.paymentTermsFreeText)
        assertEquals(original.paymentTermsDetails?.invoiceDueDate,
                     parsed.paymentTermsDetails?.invoiceDueDate)
        assertEquals(original.paymentTermsDetails?.cashDiscountPercent,
                     parsed.paymentTermsDetails?.cashDiscountPercent)
    }

    @Test
    fun `should round-trip invoice with postal addresses`() {
        val original = createMinimalFinvoice().copy(
            sellerPartyDetails = createMinimalFinvoice().sellerPartyDetails.copy(
                sellerPostalAddressDetails = SellerPostalAddressDetails(
                    sellerStreetName = listOf("Seller Street 123"),
                    sellerTownName = "Helsinki",
                    sellerPostCodeIdentifier = "00100",
                    countryCode = "FI",
                    countryName = "Finland"
                )
            ),
            buyerPartyDetails = createMinimalFinvoice().buyerPartyDetails.copy(
                buyerPostalAddressDetails = BuyerPostalAddressDetails(
                    buyerStreetName = listOf("Buyer Avenue 456"),
                    buyerTownName = "Espoo",
                    buyerPostCodeIdentifier = "02100",
                    countryCode = "FI",
                    countryName = "Finland"
                )
            )
        )

        val xml = generator.generate(original)
        val parsed = parser.parse(xml)

        assertNotNull(parsed.sellerPartyDetails.sellerPostalAddressDetails)
        assertEquals("Seller Street 123",
                     parsed.sellerPartyDetails.sellerPostalAddressDetails?.sellerStreetName?.get(0))
        assertEquals("Helsinki",
                     parsed.sellerPartyDetails.sellerPostalAddressDetails?.sellerTownName)
        assertEquals("FI",
                     parsed.sellerPartyDetails.sellerPostalAddressDetails?.countryCode)

        assertNotNull(parsed.buyerPartyDetails.buyerPostalAddressDetails)
        assertEquals("Buyer Avenue 456",
                     parsed.buyerPartyDetails.buyerPostalAddressDetails?.buyerStreetName?.get(0))
        assertEquals("Espoo",
                     parsed.buyerPartyDetails.buyerPostalAddressDetails?.buyerTownName)
        assertEquals("FI",
                     parsed.buyerPartyDetails.buyerPostalAddressDetails?.countryCode)
    }

    // Helper function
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
}
