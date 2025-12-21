package com.invoicing.finvoice

import java.io.File

/**
 * Command-line tool for parsing Finvoice XML files and displaying the resulting objects
 *
 * Usage:
 *   gradlew run --args="samples/consulting_invoice.xml"
 *   gradlew run --args="path/to/your/invoice.xml"
 */
fun main(args: Array<String>) {
    if (args.isEmpty()) {
        println("Usage: gradlew run --args=\"<path-to-xml-file>\"")
        println()
        println("Available sample files:")
        File("samples").listFiles()?.filter { it.extension == "xml" }?.forEach {
            println("  - ${it.path}")
        }
        return
    }

    val xmlFilePath = args[0]
    val xmlFile = File(xmlFilePath)

    if (!xmlFile.exists()) {
        println("Error: File not found: $xmlFilePath")
        return
    }

    println("=" .repeat(80))
    println("Parsing Finvoice XML: ${xmlFile.absolutePath}")
    println("=" .repeat(80))
    println()

    try {
        val xml = xmlFile.readText()
        val parser = FinvoiceXmlParser()
        val finvoice = parser.parse(xml)

        printFinvoice(finvoice)

        println()
        println("=" .repeat(80))
        println("✓ Parsing completed successfully")
        println("=" .repeat(80))
    } catch (e: Exception) {
        println()
        println("=" .repeat(80))
        println("✗ Parsing failed: ${e.message}")
        println("=" .repeat(80))
        e.printStackTrace()
    }
}

private fun printFinvoice(finvoice: Finvoice) {
    println("┌─ Finvoice Object")
    println("│")
    println("├─ Version: ${finvoice.version}")
    println("│")

    // Message Transmission Details
    finvoice.messageTransmissionDetails?.let {
        println("├─ Message Transmission Details")
        println("│  ├─ Sender: ${it.messageSenderDetails.fromIdentifier} (${it.messageSenderDetails.fromIntermediator})")
        println("│  ├─ Receiver: ${it.messageReceiverDetails.toIdentifier} (${it.messageReceiverDetails.toIntermediator})")
        println("│  └─ Message: ${it.messageDetails.messageIdentifier} @ ${it.messageDetails.messageTimeStamp}")
        println("│")
    }

    // Seller Party Details
    println("├─ Seller Party Details")
    println("│  ├─ ID: ${finvoice.sellerPartyDetails.sellerPartyIdentifier}")
    println("│  ├─ Name: ${finvoice.sellerPartyDetails.sellerOrganisationName?.joinToString(", ")}")
    finvoice.sellerCommunicationDetails?.let {
        println("│  ├─ Email: ${it.sellerEmailaddressIdentifier}")
    }
    finvoice.sellerInformationDetails?.let {
        println("│  └─ VAT: ${it.sellerVatRegistrationText}")
    }
    println("│")

    // Buyer Party Details
    println("├─ Buyer Party Details")
    println("│  ├─ ID: ${finvoice.buyerPartyDetails.buyerPartyIdentifier}")
    println("│  └─ Name: ${finvoice.buyerPartyDetails.buyerOrganisationName?.joinToString(", ")}")
    println("│")

    // Invoice Details
    println("├─ Invoice Details")
    println("│  ├─ Type: ${finvoice.invoiceDetails.invoiceTypeCode} - ${finvoice.invoiceDetails.invoiceTypeText}")
    println("│  ├─ Number: ${finvoice.invoiceDetails.invoiceNumber}")
    println("│  ├─ Date: ${finvoice.invoiceDetails.invoiceDate}")
    println("│  ├─ Total VAT Excluded: ${finvoice.invoiceDetails.invoiceTotalVatExcludedAmount}")
    println("│  ├─ Total VAT Amount: ${finvoice.invoiceDetails.invoiceTotalVatAmount}")
    println("│  └─ Total VAT Included: ${finvoice.invoiceDetails.invoiceTotalVatIncludedAmount}")
    println("│")

    // Invoice Rows
    println("├─ Invoice Rows (${finvoice.invoiceRows.size})")
    finvoice.invoiceRows.forEachIndexed { index, row ->
        val isLast = index == finvoice.invoiceRows.size - 1
        val prefix = if (isLast) "   └─" else "   ├─"
        val continuation = if (isLast) "      " else "   │  "

        println("$prefix Row ${index + 1}")
        row.articleName?.let {
            println("$continuation ├─ Article Name: $it")
        }
        row.articleIdentifier?.let {
            println("$continuation ├─ Article ID: $it")
        }
        row.articleDescription?.let {
            println("$continuation ├─ Description: $it")
        }
        row.deliveredQuantity?.let { quantities ->
            val qtyStr = quantities.joinToString(", ") { q ->
                "${q.amount}${q.quantityType?.let { " ($it)" } ?: ""}"
            }
            println("$continuation ├─ Delivered Quantity: $qtyStr")
        }
        row.unitPriceAmount?.let {
            println("$continuation ├─ Unit Price: $it")
        }
        row.rowDiscountPercent?.let {
            println("$continuation ├─ Discount: ${it}%")
        }
        row.rowVatRatePercent?.let {
            println("$continuation ├─ VAT Rate: ${it}%")
        }
        row.rowVatAmount?.let {
            println("$continuation ├─ VAT Amount: $it")
        }
        row.rowVatExcludedAmount?.let {
            println("$continuation ├─ VAT Excluded Amount: $it")
        }
        row.rowAmount?.let {
            println("$continuation └─ Row Amount: $it")
        }
        if (!isLast) {
            println("   │")
        }
    }
    println("│")

    // EPI Details
    println("└─ EPI Details")
    println("   ├─ Date: ${finvoice.epiDetails.epiIdentificationDetails.epiDate}")
    println("   ├─ Reference: ${finvoice.epiDetails.epiIdentificationDetails.epiReference}")
    println("   ├─ Bank: ${finvoice.epiDetails.epiPartyDetails.epiBfiPartyDetails.epiBfiIdentifier}")
    println("   ├─ Beneficiary: ${finvoice.epiDetails.epiPartyDetails.epiBeneficiaryPartyDetails.epiNameAddressDetails}")
    println("   ├─ IBAN: ${finvoice.epiDetails.epiPartyDetails.epiBeneficiaryPartyDetails.epiAccountID.value}")
    println("   ├─ Remittance Info: ${finvoice.epiDetails.epiPaymentInstructionDetails.epiRemittanceInfoIdentifier}")
    println("   ├─ Amount: ${finvoice.epiDetails.epiPaymentInstructionDetails.epiInstructedAmount}")
    println("   └─ Due Date: ${finvoice.epiDetails.epiPaymentInstructionDetails.epiDateOptionDate}")
}
