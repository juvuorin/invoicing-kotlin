package com.invoicing.finvoice

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import java.math.BigDecimal
import java.time.LocalDate

/**
 * Tests for generating sample invoices - 4 tests
 */
class SampleInvoiceGeneratorTest {

    private val generator = FinvoiceXmlGenerator()

    @Test
    fun `should generate simple consulting invoice`() {
        val invoice = Finvoice(
            messageTransmissionDetails = MessageTransmissionDetails(
                messageIdentifier = "MSG-2024-001",
                messageSenderDetails = MessageSenderDetails(
                    fromIdentifier = "003712345678",
                    fromIntermediator = "DABAFIHH"
                ),
                messageReceiverDetails = MessageReceiverDetails(
                    toIdentifier = "003798765432",
                    toIntermediator = "DABAFIHH"
                ),
                messageDetails = MessageDetails(
                    messageTimeStamp = LocalDate.of(2024, 3, 15)
                )
            ),
            sellerPartyDetails = SellerPartyDetails(
                sellerPartyIdentifier = "003712345678",
                sellerOrganisationName = listOf("Consulting Services Oy"),
                sellerPostalAddressDetails = SellerPostalAddressDetails(
                    sellerStreetName = listOf("Consulting Street 10"),
                    sellerTownName = "Helsinki",
                    sellerPostCodeIdentifier = "00100",
                    countryCode = "FI",
                    countryName = "Finland"
                )
            ),
            sellerCommunicationDetails = SellerCommunicationDetails(
                sellerPhoneNumberIdentifier = "+358401234567",
                sellerEmailaddressIdentifier = "billing@consulting.fi"
            ),
            sellerInformationDetails = SellerInformationDetails(
                sellerVatIdentifier = "FI12345678"
            ),
            invoiceDetails = InvoiceDetails(
                invoiceTypeCode = "INV01",
                invoiceNumber = "2024-001",
                invoiceDate = LocalDate.of(2024, 3, 15),
                invoicingPeriodStartDate = LocalDate.of(2024, 3, 1),
                invoicingPeriodEndDate = LocalDate.of(2024, 3, 31),
                invoiceTotalVatExcludedAmount = BigDecimal("1000.00"),
                invoiceTotalVatAmount = BigDecimal("240.00"),
                invoiceTotalVatIncludedAmount = BigDecimal("1240.00")
            ),
            buyerPartyDetails = BuyerPartyDetails(
                buyerPartyIdentifier = "003798765432",
                buyerOrganisationName = listOf("Client Corporation Oy"),
                buyerPostalAddressDetails = BuyerPostalAddressDetails(
                    buyerStreetName = listOf("Client Road 20"),
                    buyerTownName = "Espoo",
                    buyerPostCodeIdentifier = "02100",
                    countryCode = "FI",
                    countryName = "Finland"
                )
            ),
            invoiceRows = listOf(
                InvoiceRow(
                    articleName = "Consulting services",
                    articleDescription = listOf("Software architecture consulting", "March 2024"),
                    deliveredQuantity = BigDecimal("40"),
                    unitPriceAmount = BigDecimal("25.00"),
                    rowVatRatePercent = BigDecimal("24.00"),
                    rowVatAmount = BigDecimal("240.00"),
                    rowVatExcludedAmount = BigDecimal("1000.00"),
                    rowAmount = BigDecimal("1240.00")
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
                        epiNameAddressDetails = "Consulting Services Oy",
                        epiAccountID = EpiAccountID(
                            value = "FI2112345600000785",
                            identificationSchemeName = "IBAN"
                        )
                    )
                ),
                epiPaymentInstructionDetails = EpiPaymentInstructionDetails(
                    epiRemittanceInfoIdentifier = "20240001",
                    epiInstructedAmount = BigDecimal("1240.00"),
                    epiCharge = "SHA",
                    epiDateOptionDate = LocalDate.of(2024, 4, 14)
                )
            ),
            vatSpecificationDetails = listOf(
                VatSpecificationDetails(
                    vatBaseAmount = BigDecimal("1000.00"),
                    vatRatePercent = BigDecimal("24.00"),
                    vatRateAmount = BigDecimal("240.00")
                )
            ),
            paymentTermsDetails = PaymentTermsDetails(
                paymentTermsFreeText = "Net 30 days",
                invoiceDueDate = LocalDate.of(2024, 4, 14)
            )
        )

        val xml = generator.generate(invoice)

        assertTrue(xml.contains("<InvoiceNumber>2024-001</InvoiceNumber>"))
        assertTrue(xml.contains("<ArticleName>Consulting services</ArticleName>"))
        assertTrue(xml.contains("<DeliveredQuantity>40</DeliveredQuantity>"))
        assertTrue(xml.contains("<InvoiceTotalVatIncludedAmount>1240.00</InvoiceTotalVatIncludedAmount>"))
    }

    @Test
    fun `should generate multi-line product invoice`() {
        val invoice = Finvoice(
            messageTransmissionDetails = MessageTransmissionDetails(
                messageIdentifier = "MSG-2024-002",
                messageSenderDetails = MessageSenderDetails(
                    fromIdentifier = "003756789012",
                    fromIntermediator = "NDEAFIHH"
                ),
                messageReceiverDetails = MessageReceiverDetails(
                    toIdentifier = "003798765432",
                    toIntermediator = "NDEAFIHH"
                ),
                messageDetails = MessageDetails(
                    messageTimeStamp = LocalDate.of(2024, 3, 20)
                )
            ),
            sellerPartyDetails = SellerPartyDetails(
                sellerPartyIdentifier = "003756789012",
                sellerOrganisationName = listOf("Tech Products Ltd")
            ),
            invoiceDetails = InvoiceDetails(
                invoiceTypeCode = "INV01",
                invoiceNumber = "TP-2024-042",
                invoiceDate = LocalDate.of(2024, 3, 20),
                invoiceTotalVatExcludedAmount = BigDecimal("1350.00"),
                invoiceTotalVatAmount = BigDecimal("324.00"),
                invoiceTotalVatIncludedAmount = BigDecimal("1674.00")
            ),
            buyerPartyDetails = BuyerPartyDetails(
                buyerPartyIdentifier = "003798765432",
                buyerOrganisationName = listOf("Business Inc")
            ),
            invoiceRows = listOf(
                InvoiceRow(
                    articleName = "Laptop Model X",
                    articleIdentifier = "LAPTOP-X-001",
                    deliveredQuantity = BigDecimal("2"),
                    unitPriceAmount = BigDecimal("500.00"),
                    rowVatRatePercent = BigDecimal("24.00"),
                    rowVatAmount = BigDecimal("240.00"),
                    rowVatExcludedAmount = BigDecimal("1000.00"),
                    rowAmount = BigDecimal("1240.00")
                ),
                InvoiceRow(
                    articleName = "Wireless Mouse",
                    articleIdentifier = "MOUSE-W-001",
                    deliveredQuantity = BigDecimal("5"),
                    unitPriceAmount = BigDecimal("30.00"),
                    rowVatRatePercent = BigDecimal("24.00"),
                    rowVatAmount = BigDecimal("36.00"),
                    rowVatExcludedAmount = BigDecimal("150.00"),
                    rowAmount = BigDecimal("186.00")
                ),
                InvoiceRow(
                    articleName = "USB-C Cable",
                    articleIdentifier = "CABLE-USBC-001",
                    deliveredQuantity = BigDecimal("10"),
                    unitPriceAmount = BigDecimal("20.00"),
                    rowVatRatePercent = BigDecimal("24.00"),
                    rowVatAmount = BigDecimal("48.00"),
                    rowVatExcludedAmount = BigDecimal("200.00"),
                    rowAmount = BigDecimal("248.00")
                )
            ),
            epiDetails = EpiDetails(
                epiIdentificationDetails = EpiIdentificationDetails(
                    epiDate = LocalDate.of(2024, 3, 20),
                    epiReference = "TP202442"
                ),
                epiPartyDetails = EpiPartyDetails(
                    epiBfiPartyDetails = EpiBfiPartyDetails(
                        epiBfiIdentifier = "NDEAFIHH"
                    ),
                    epiBeneficiaryPartyDetails = EpiBeneficiaryPartyDetails(
                        epiNameAddressDetails = "Tech Products Ltd",
                        epiAccountID = EpiAccountID(
                            value = "FI4987654300000123",
                            identificationSchemeName = "IBAN"
                        )
                    )
                ),
                epiPaymentInstructionDetails = EpiPaymentInstructionDetails(
                    epiRemittanceInfoIdentifier = "TP202442",
                    epiInstructedAmount = BigDecimal("1674.00"),
                    epiCharge = "SHA",
                    epiDateOptionDate = LocalDate.of(2024, 4, 5)
                )
            )
        )

        val xml = generator.generate(invoice)

        assertTrue(xml.contains("<InvoiceNumber>TP-2024-042</InvoiceNumber>"))
        assertEquals(3, xml.split("<InvoiceRow>").size - 1)
        assertTrue(xml.contains("<ArticleName>Laptop Model X</ArticleName>"))
        assertTrue(xml.contains("<ArticleName>Wireless Mouse</ArticleName>"))
        assertTrue(xml.contains("<ArticleName>USB-C Cable</ArticleName>"))
    }

    @Test
    fun `should generate invoice with discount`() {
        val invoice = Finvoice(
            messageTransmissionDetails = MessageTransmissionDetails(
                messageIdentifier = "MSG-2024-003",
                messageSenderDetails = MessageSenderDetails(
                    fromIdentifier = "003712345678",
                    fromIntermediator = "DABAFIHH"
                ),
                messageReceiverDetails = MessageReceiverDetails(
                    toIdentifier = "003798765432",
                    toIntermediator = "DABAFIHH"
                ),
                messageDetails = MessageDetails(
                    messageTimeStamp = LocalDate.of(2024, 3, 25)
                )
            ),
            sellerPartyDetails = SellerPartyDetails(
                sellerPartyIdentifier = "003712345678",
                sellerOrganisationName = listOf("Discount Shop Oy")
            ),
            invoiceDetails = InvoiceDetails(
                invoiceTypeCode = "INV01",
                invoiceNumber = "DS-2024-100",
                invoiceDate = LocalDate.of(2024, 3, 25),
                invoiceTotalVatExcludedAmount = BigDecimal("90.00"),
                invoiceTotalVatAmount = BigDecimal("21.60"),
                invoiceTotalVatIncludedAmount = BigDecimal("111.60")
            ),
            buyerPartyDetails = BuyerPartyDetails(
                buyerPartyIdentifier = "003798765432",
                buyerOrganisationName = listOf("Loyal Customer Ltd")
            ),
            invoiceRows = listOf(
                InvoiceRow(
                    articleName = "Product with discount",
                    deliveredQuantity = BigDecimal("1"),
                    unitPriceAmount = BigDecimal("100.00"),
                    rowDiscountPercent = BigDecimal("10.00"),
                    rowDiscountAmount = BigDecimal("10.00"),
                    unitPriceNetAmount = BigDecimal("90.00"),
                    rowVatRatePercent = BigDecimal("24.00"),
                    rowVatAmount = BigDecimal("21.60"),
                    rowVatExcludedAmount = BigDecimal("90.00"),
                    rowAmount = BigDecimal("111.60"),
                    rowFreeText = listOf("10% loyalty discount applied")
                )
            ),
            epiDetails = EpiDetails(
                epiIdentificationDetails = EpiIdentificationDetails(
                    epiDate = LocalDate.of(2024, 3, 25),
                    epiReference = "DS100"
                ),
                epiPartyDetails = EpiPartyDetails(
                    epiBfiPartyDetails = EpiBfiPartyDetails(
                        epiBfiIdentifier = "DABAFIHH"
                    ),
                    epiBeneficiaryPartyDetails = EpiBeneficiaryPartyDetails(
                        epiNameAddressDetails = "Discount Shop Oy",
                        epiAccountID = EpiAccountID(
                            value = "FI3398765400000456",
                            identificationSchemeName = "IBAN"
                        )
                    )
                ),
                epiPaymentInstructionDetails = EpiPaymentInstructionDetails(
                    epiRemittanceInfoIdentifier = "DS100",
                    epiInstructedAmount = BigDecimal("111.60"),
                    epiCharge = "SHA",
                    epiDateOptionDate = LocalDate.of(2024, 4, 10)
                )
            ),
            paymentTermsDetails = PaymentTermsDetails(
                paymentTermsFreeText = "Net 14 days, 2% discount if paid within 7 days",
                invoiceDueDate = LocalDate.of(2024, 4, 10),
                cashDiscountDate = LocalDate.of(2024, 4, 1),
                cashDiscountPercent = BigDecimal("2.00")
            )
        )

        val xml = generator.generate(invoice)

        assertTrue(xml.contains("<RowDiscountPercent>10.00</RowDiscountPercent>"))
        assertTrue(xml.contains("<CashDiscountPercent>2.00</CashDiscountPercent>"))
        assertTrue(xml.contains("<RowFreeText>10% loyalty discount applied</RowFreeText>"))
    }

    @Test
    fun `should generate invoice with delivery details`() {
        val invoice = Finvoice(
            messageTransmissionDetails = MessageTransmissionDetails(
                messageIdentifier = "MSG-2024-004",
                messageSenderDetails = MessageSenderDetails(
                    fromIdentifier = "003712345678",
                    fromIntermediator = "NDEAFIHH"
                ),
                messageReceiverDetails = MessageReceiverDetails(
                    toIdentifier = "003798765432",
                    toIntermediator = "NDEAFIHH"
                ),
                messageDetails = MessageDetails(
                    messageTimeStamp = LocalDate.of(2024, 3, 28)
                )
            ),
            sellerPartyDetails = SellerPartyDetails(
                sellerPartyIdentifier = "003712345678",
                sellerOrganisationName = listOf("Delivery Services Ltd")
            ),
            invoiceDetails = InvoiceDetails(
                invoiceTypeCode = "INV01",
                invoiceNumber = "DEL-2024-555",
                invoiceDate = LocalDate.of(2024, 3, 28),
                invoiceTotalVatExcludedAmount = BigDecimal("500.00"),
                invoiceTotalVatAmount = BigDecimal("120.00"),
                invoiceTotalVatIncludedAmount = BigDecimal("620.00")
            ),
            buyerPartyDetails = BuyerPartyDetails(
                buyerPartyIdentifier = "003798765432",
                buyerOrganisationName = listOf("Receiver Company")
            ),
            deliveryDetails = DeliveryDetails(
                deliveryDate = LocalDate.of(2024, 3, 27),
                deliveryMethodText = "Courier",
                deliveryTermsText = "DDP - Delivered Duty Paid"
            ),
            deliveryPartyDetails = DeliveryPartyDetails(
                deliveryPartyIdentifier = "003798765432",
                deliveryOrganisationName = listOf("Receiver Company - Warehouse"),
                deliveryPostalAddressDetails = DeliveryPostalAddressDetails(
                    deliveryStreetName = listOf("Warehouse Street 99"),
                    deliveryTownName = "Vantaa",
                    deliveryPostCodeIdentifier = "01510",
                    countryCode = "FI",
                    countryName = "Finland"
                )
            ),
            invoiceRows = listOf(
                InvoiceRow(
                    articleName = "Shipped goods",
                    deliveredQuantity = BigDecimal("1"),
                    unitPriceAmount = BigDecimal("500.00"),
                    rowVatRatePercent = BigDecimal("24.00"),
                    rowVatAmount = BigDecimal("120.00"),
                    rowVatExcludedAmount = BigDecimal("500.00"),
                    rowAmount = BigDecimal("620.00"),
                    rowDeliveryDate = LocalDate.of(2024, 3, 27)
                )
            ),
            epiDetails = EpiDetails(
                epiIdentificationDetails = EpiIdentificationDetails(
                    epiDate = LocalDate.of(2024, 3, 28),
                    epiReference = "DEL555"
                ),
                epiPartyDetails = EpiPartyDetails(
                    epiBfiPartyDetails = EpiBfiPartyDetails(
                        epiBfiIdentifier = "NDEAFIHH"
                    ),
                    epiBeneficiaryPartyDetails = EpiBeneficiaryPartyDetails(
                        epiNameAddressDetails = "Delivery Services Ltd",
                        epiAccountID = EpiAccountID(
                            value = "FI7765432100000999",
                            identificationSchemeName = "IBAN"
                        )
                    )
                ),
                epiPaymentInstructionDetails = EpiPaymentInstructionDetails(
                    epiRemittanceInfoIdentifier = "DEL555",
                    epiInstructedAmount = BigDecimal("620.00"),
                    epiCharge = "SHA",
                    epiDateOptionDate = LocalDate.of(2024, 4, 12)
                )
            )
        )

        val xml = generator.generate(invoice)

        assertTrue(xml.contains("<DeliveryDetails>"))
        assertTrue(xml.contains("<DeliveryDate Format=\"CCYYMMDD\">20240327</DeliveryDate>"))
        assertTrue(xml.contains("<DeliveryMethodText>Courier</DeliveryMethodText>"))
        assertTrue(xml.contains("<DeliveryPartyDetails>"))
        assertTrue(xml.contains("<DeliveryStreetName>Warehouse Street 99</DeliveryStreetName>"))
    }
}
