package com.invoicing.finvoice

import org.junit.jupiter.api.Test
import java.io.File
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Test that generates sample Finvoice XML files in the samples/ directory
 */
class GenerateSampleFilesTest {

    private val generator = FinvoiceXmlGenerator()

    @Test
    fun `generate all sample files`() {
        File("samples").mkdirs()

        // Sample 1: Simple consulting invoice
        generateConsultingInvoice()

        // Sample 2: Multi-line product invoice
        generateProductInvoice()

        // Sample 3: Invoice with discount
        generateDiscountInvoice()

        // Sample 4: Invoice with delivery details
        generateDeliveryInvoice()

        println("✓ All sample files generated successfully in samples/ directory!")
        println("✓ Created 4 versions of each: formatted, compact, no-schema, and web-optimized")
    }

    private fun generateConsultingInvoice() {
        val invoice = Finvoice(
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
                sellerOrganisationName = listOf("Consulting Services Oy"),
                sellerPostalAddressDetails = SellerPostalAddressDetails(
                    sellerStreetName = listOf("Consulting Street 10"),
                    sellerTownName = "Helsinki",
                    sellerPostCodeIdentifier = "00100",
                    sellerCountryCode = "FI",
                    sellerCountryName = "Finland"
                )
            ),
            sellerCommunicationDetails = SellerCommunicationDetails(
                sellerPhoneNumberIdentifier = "+358401234567",
                sellerEmailaddressIdentifier = "billing@consulting.fi"
            ),
            sellerInformationDetails = SellerInformationDetails(
                sellerVatRegistrationText = "FI12345678"
            ),
            buyerPartyDetails = BuyerPartyDetails(
                buyerPartyIdentifier = "003798765432",
                buyerOrganisationName = listOf("Client Corporation Oy"),
                buyerPostalAddressDetails = BuyerPostalAddressDetails(
                    buyerStreetName = listOf("Client Road 20"),
                    buyerTownName = "Espoo",
                    buyerPostCodeIdentifier = "02100",
                    buyerCountryCode = "FI",
                    buyerCountryName = "Finland"
                )
            ),
            invoiceDetails = InvoiceDetails(
                invoiceTypeCode = "INV01",
                invoiceTypeText = "Invoice",
                originCode = "Original",
                invoiceNumber = "2024-001",
                invoiceDate = LocalDate.of(2024, 3, 15),
                invoicingPeriodStartDate = LocalDate.of(2024, 3, 1),
                invoicingPeriodEndDate = LocalDate.of(2024, 3, 31),
                invoiceTotalVatExcludedAmount = BigDecimal("1000.00"),
                invoiceTotalVatAmount = BigDecimal("240.00"),
                invoiceTotalVatIncludedAmount = BigDecimal("1240.00"),
                vatSpecificationDetails = listOf(
                    VatSpecificationDetails(
                        vatBaseAmount = BigDecimal("1000.00"),
                        vatRatePercent = BigDecimal("24.00"),
                        vatRateAmount = BigDecimal("240.00")
                    )
                ),
                paymentTermsDetails = listOf(
                    PaymentTermsDetails(
                        paymentTermsFreeText = "Net 30 days",
                        invoiceDueDate = LocalDate.of(2024, 4, 14)
                    )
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
            )
        )

        val xml = generator.generate(invoice, prettyPrint = true)
        val xmlCompact = generator.generate(invoice, prettyPrint = false)
        val xmlNoSchema = generator.generate(invoice, prettyPrint = false, includeSchemaLocation = false)

        // Write files with proper encoding
        File("samples/consulting_invoice.xml").writeText(xml, Charsets.UTF_8)
        File("samples/consulting_invoice_compact.xml").writeText(xmlCompact, Charsets.UTF_8)
        File("samples/consulting_invoice_noschema.xml").writeText(xmlNoSchema, Charsets.UTF_8)

        // Also create a version with Unix line endings (LF only) for web validators
        File("samples/consulting_invoice_web.xml").writeText(xmlCompact.replace("\r\n", "\n").replace("\r", "\n"), Charsets.UTF_8)

        println("✓ Generated samples/consulting_invoice.xml, consulting_invoice_compact.xml, consulting_invoice_noschema.xml, and consulting_invoice_web.xml")
    }

    private fun generateProductInvoice() {
        val invoice = Finvoice(
            version = "3.0",
            messageTransmissionDetails = MessageTransmissionDetails(
                messageSenderDetails = MessageSenderDetails(
                    fromIdentifier = "003756789012",
                    fromIntermediator = "NDEAFIHH"
                ),
                messageReceiverDetails = MessageReceiverDetails(
                    toIdentifier = "003798765432",
                    toIntermediator = "NDEAFIHH"
                ),
                messageDetails = MessageDetails(
                    messageIdentifier = "MSG-2024-002",
                    messageTimeStamp = LocalDateTime.of(2024, 3, 20, 14, 15, 0)
                )
            ),
            sellerPartyDetails = SellerPartyDetails(
                sellerPartyIdentifier = "003756789012",
                sellerOrganisationName = listOf("Tech Products Ltd"),
                sellerPostalAddressDetails = SellerPostalAddressDetails(
                    sellerStreetName = listOf("Tech Avenue 5"),
                    sellerTownName = "Tampere",
                    sellerPostCodeIdentifier = "33100",
                    sellerCountryCode = "FI",
                    sellerCountryName = "Finland"
                )
            ),
            sellerCommunicationDetails = SellerCommunicationDetails(
                sellerPhoneNumberIdentifier = "+358505551234",
                sellerEmailaddressIdentifier = "sales@techproducts.fi"
            ),
            sellerInformationDetails = SellerInformationDetails(
                sellerVatRegistrationText = "FI56789012"
            ),
            buyerPartyDetails = BuyerPartyDetails(
                buyerPartyIdentifier = "003798765432",
                buyerOrganisationName = listOf("Business Inc"),
                buyerPostalAddressDetails = BuyerPostalAddressDetails(
                    buyerStreetName = listOf("Business Park 15"),
                    buyerTownName = "Vantaa",
                    buyerPostCodeIdentifier = "01300",
                    buyerCountryCode = "FI",
                    buyerCountryName = "Finland"
                )
            ),
            invoiceDetails = InvoiceDetails(
                invoiceTypeCode = "INV01",
                invoiceTypeText = "Invoice",
                originCode = "Original",
                invoiceNumber = "TP-2024-042",
                invoiceDate = LocalDate.of(2024, 3, 20),
                invoiceTotalVatExcludedAmount = BigDecimal("1350.00"),
                invoiceTotalVatAmount = BigDecimal("324.00"),
                invoiceTotalVatIncludedAmount = BigDecimal("1674.00"),
                vatSpecificationDetails = listOf(
                    VatSpecificationDetails(
                        vatBaseAmount = BigDecimal("1350.00"),
                        vatRatePercent = BigDecimal("24.00"),
                        vatRateAmount = BigDecimal("324.00")
                    )
                ),
                paymentTermsDetails = listOf(
                    PaymentTermsDetails(
                        paymentTermsFreeText = "Net 14 days",
                        invoiceDueDate = LocalDate.of(2024, 4, 3)
                    )
                )
            ),
            invoiceRows = listOf(
                InvoiceRow(
                    articleName = "Laptop Model X",
                    articleIdentifier = "LAPTOP-X-001",
                    articleDescription = listOf("15-inch display, 16GB RAM, 512GB SSD"),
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
                    articleDescription = listOf("Ergonomic wireless mouse, rechargeable"),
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
                    articleDescription = listOf("2m USB-C cable, USB 3.1"),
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
                    epiDateOptionDate = LocalDate.of(2024, 4, 3)
                )
            )
        )

        val xml = generator.generate(invoice, prettyPrint = true)
        val xmlCompact = generator.generate(invoice, prettyPrint = false)
        val xmlNoSchema = generator.generate(invoice, prettyPrint = false, includeSchemaLocation = false)
        File("samples/product_invoice.xml").writeText(xml, Charsets.UTF_8)
        File("samples/product_invoice_compact.xml").writeText(xmlCompact, Charsets.UTF_8)
        File("samples/product_invoice_noschema.xml").writeText(xmlNoSchema, Charsets.UTF_8)
        File("samples/product_invoice_web.xml").writeText(xmlCompact.replace("\r\n", "\n").replace("\r", "\n"), Charsets.UTF_8)
        println("✓ Generated samples/product_invoice.xml, product_invoice_compact.xml, product_invoice_noschema.xml, and product_invoice_web.xml")
    }

    private fun generateDiscountInvoice() {
        val invoice = Finvoice(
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
                    messageIdentifier = "MSG-2024-003",
                    messageTimeStamp = LocalDateTime.of(2024, 3, 25, 9, 0, 0)
                )
            ),
            sellerPartyDetails = SellerPartyDetails(
                sellerPartyIdentifier = "003712345678",
                sellerOrganisationName = listOf("Discount Shop Oy")
            ),
            sellerInformationDetails = SellerInformationDetails(
                sellerVatRegistrationText = "FI12345678"
            ),
            buyerPartyDetails = BuyerPartyDetails(
                buyerPartyIdentifier = "003798765432",
                buyerOrganisationName = listOf("Loyal Customer Ltd")
            ),
            invoiceDetails = InvoiceDetails(
                invoiceTypeCode = "INV01",
                invoiceTypeText = "Invoice",
                originCode = "Original",
                invoiceNumber = "DS-2024-100",
                invoiceDate = LocalDate.of(2024, 3, 25),
                invoiceTotalVatExcludedAmount = BigDecimal("90.00"),
                invoiceTotalVatAmount = BigDecimal("21.60"),
                invoiceTotalVatIncludedAmount = BigDecimal("111.60"),
                vatSpecificationDetails = listOf(
                    VatSpecificationDetails(
                        vatBaseAmount = BigDecimal("90.00"),
                        vatRatePercent = BigDecimal("24.00"),
                        vatRateAmount = BigDecimal("21.60")
                    )
                ),
                paymentTermsDetails = listOf(
                    PaymentTermsDetails(
                        paymentTermsFreeText = "Net 14 days, 2% early payment discount if paid within 7 days",
                        invoiceDueDate = LocalDate.of(2024, 4, 8),
                        cashDiscountDate = LocalDate.of(2024, 4, 1),
                        cashDiscountPercent = BigDecimal("2.00"),
                        cashDiscountAmount = BigDecimal("2.23")
                    )
                )
            ),
            invoiceRows = listOf(
                InvoiceRow(
                    articleName = "Premium Service Package",
                    articleDescription = listOf("Annual subscription with 10% loyalty discount"),
                    deliveredQuantity = BigDecimal("1"),
                    unitPriceAmount = BigDecimal("100.00"),
                    rowDiscountPercent = BigDecimal("10.00"),
                    rowDiscountAmount = BigDecimal("10.00"),
                    unitPriceNetAmount = BigDecimal("90.00"),
                    rowVatRatePercent = BigDecimal("24.00"),
                    rowVatAmount = BigDecimal("21.60"),
                    rowVatExcludedAmount = BigDecimal("90.00"),
                    rowAmount = BigDecimal("111.60"),
                    rowFreeText = listOf("Thank you for being a loyal customer!")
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
                    epiDateOptionDate = LocalDate.of(2024, 4, 8)
                )
            )
        )

        val xml = generator.generate(invoice, prettyPrint = true)
        val xmlCompact = generator.generate(invoice, prettyPrint = false)
        val xmlNoSchema = generator.generate(invoice, prettyPrint = false, includeSchemaLocation = false)
        File("samples/discount_invoice.xml").writeText(xml, Charsets.UTF_8)
        File("samples/discount_invoice_compact.xml").writeText(xmlCompact, Charsets.UTF_8)
        File("samples/discount_invoice_noschema.xml").writeText(xmlNoSchema, Charsets.UTF_8)
        File("samples/discount_invoice_web.xml").writeText(xmlCompact.replace("\r\n", "\n").replace("\r", "\n"), Charsets.UTF_8)
        println("✓ Generated samples/discount_invoice.xml, discount_invoice_compact.xml, discount_invoice_noschema.xml, and discount_invoice_web.xml")
    }

    private fun generateDeliveryInvoice() {
        val invoice = Finvoice(
            version = "3.0",
            messageTransmissionDetails = MessageTransmissionDetails(
                messageSenderDetails = MessageSenderDetails(
                    fromIdentifier = "003712345678",
                    fromIntermediator = "NDEAFIHH"
                ),
                messageReceiverDetails = MessageReceiverDetails(
                    toIdentifier = "003798765432",
                    toIntermediator = "NDEAFIHH"
                ),
                messageDetails = MessageDetails(
                    messageIdentifier = "MSG-2024-004",
                    messageTimeStamp = LocalDateTime.of(2024, 3, 28, 11, 45, 0)
                )
            ),
            sellerPartyDetails = SellerPartyDetails(
                sellerPartyIdentifier = "003712345678",
                sellerOrganisationName = listOf("Delivery Services Ltd"),
                sellerPostalAddressDetails = SellerPostalAddressDetails(
                    sellerStreetName = listOf("Logistics Road 1"),
                    sellerTownName = "Turku",
                    sellerPostCodeIdentifier = "20100",
                    sellerCountryCode = "FI",
                    sellerCountryName = "Finland"
                )
            ),
            sellerCommunicationDetails = SellerCommunicationDetails(
                sellerPhoneNumberIdentifier = "+358401112233",
                sellerEmailaddressIdentifier = "invoicing@delivery.fi"
            ),
            sellerInformationDetails = SellerInformationDetails(
                sellerVatRegistrationText = "FI87654321"
            ),
            buyerPartyDetails = BuyerPartyDetails(
                buyerPartyIdentifier = "003798765432",
                buyerOrganisationName = listOf("Receiver Company"),
                buyerPostalAddressDetails = BuyerPostalAddressDetails(
                    buyerStreetName = listOf("Industrial Park 7"),
                    buyerTownName = "Oulu",
                    buyerPostCodeIdentifier = "90100",
                    buyerCountryCode = "FI",
                    buyerCountryName = "Finland"
                )
            ),
            deliveryPartyDetails = DeliveryPartyDetails(
                deliveryPartyIdentifier = "003798765432",
                deliveryOrganisationName = listOf("Receiver Company - Warehouse"),
                deliveryPostalAddressDetails = DeliveryPostalAddressDetails(
                    deliveryStreetName = listOf("Warehouse Street 99"),
                    deliveryTownName = "Oulu",
                    deliveryPostCodeIdentifier = "90200",
                    deliveryCountryCode = "FI",
                    deliveryCountryName = "Finland"
                )
            ),
            deliveryDetails = DeliveryDetails(
                deliveryDate = LocalDate.of(2024, 3, 27),
                deliveryMethodText = "Express Courier",
                deliveryTermsText = "DDP - Delivered Duty Paid",
                deliveryTermsCode = "DDP"
            ),
            invoiceDetails = InvoiceDetails(
                invoiceTypeCode = "INV01",
                invoiceTypeText = "Invoice",
                originCode = "Original",
                invoiceNumber = "DEL-2024-555",
                invoiceDate = LocalDate.of(2024, 3, 28),
                invoiceTotalVatExcludedAmount = BigDecimal("500.00"),
                invoiceTotalVatAmount = BigDecimal("120.00"),
                invoiceTotalVatIncludedAmount = BigDecimal("620.00"),
                vatSpecificationDetails = listOf(
                    VatSpecificationDetails(
                        vatBaseAmount = BigDecimal("500.00"),
                        vatRatePercent = BigDecimal("24.00"),
                        vatRateAmount = BigDecimal("120.00")
                    )
                ),
                paymentTermsDetails = listOf(
                    PaymentTermsDetails(
                        paymentTermsFreeText = "Net 21 days",
                        invoiceDueDate = LocalDate.of(2024, 4, 18)
                    )
                )
            ),
            invoiceRows = listOf(
                InvoiceRow(
                    articleName = "Express Delivery Service",
                    articleDescription = listOf("Overnight express delivery", "Delivered on 2024-03-27"),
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
                    epiDateOptionDate = LocalDate.of(2024, 4, 18)
                )
            )
        )

        val xml = generator.generate(invoice, prettyPrint = true)
        val xmlCompact = generator.generate(invoice, prettyPrint = false)
        val xmlNoSchema = generator.generate(invoice, prettyPrint = false, includeSchemaLocation = false)
        File("samples/delivery_invoice.xml").writeText(xml, Charsets.UTF_8)
        File("samples/delivery_invoice_compact.xml").writeText(xmlCompact, Charsets.UTF_8)
        File("samples/delivery_invoice_noschema.xml").writeText(xmlNoSchema, Charsets.UTF_8)
        File("samples/delivery_invoice_web.xml").writeText(xmlCompact.replace("\r\n", "\n").replace("\r", "\n"), Charsets.UTF_8)
        println("✓ Generated samples/delivery_invoice.xml, delivery_invoice_compact.xml, delivery_invoice_noschema.xml, and delivery_invoice_web.xml")
    }
}
