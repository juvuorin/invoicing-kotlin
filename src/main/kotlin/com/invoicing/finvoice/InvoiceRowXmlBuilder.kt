package com.invoicing.finvoice

import org.w3c.dom.Document
import org.w3c.dom.Element
import java.math.BigDecimal
import java.time.LocalDate

/**
 * Type-safe builder for InvoiceRow XML elements that enforces XSD ordering at compile time.
 *
 * This builder uses Kotlin's type system to ensure elements can only be added in the correct
 * order as specified by the Finvoice 3.0 XSD schema. Each method returns a new builder type
 * that only exposes the next valid elements in the sequence.
 *
 * Usage:
 * ```kotlin
 * InvoiceRowXmlBuilder(doc, parent, row, currency)
 *     .addArticleIdentifiers()
 *     .addQuantities()
 *     .addPricing()
 *     .addReferences()
 *     .addAccountingInfo()
 *     .addPricingAndVat()
 *     .build()
 * ```
 */
class InvoiceRowXmlBuilder(
    private val doc: Document,
    private val parent: Element,
    private val row: InvoiceRow,
    private val currency: String
) {
    private val element: Element = doc.createElement("InvoiceRow").also { parent.appendChild(it) }

    /**
     * Stage 1: Article identification fields (XSD lines 545-558)
     * - RowSubIdentifier
     * - InvoicedObjectID
     * - ArticleIdentifier
     * - ArticleGroupIdentifier
     * - ArticleName
     * - ArticleDescription
     * - ArticleInfoUrlText
     * - BuyerArticleIdentifier
     * - EanCode
     * - RowRegistrationNumberIdentifier
     * - SerialNumberIdentifier
     * - RowActionCode
     * - RowDefinitionDetails
     * - OfferedQuantity
     */
    fun addArticleIdentifiers(): QuantityStage {
        row.rowSubIdentifier?.let {
            addElement("RowSubIdentifier", it)
        }
        row.invoicedObjectID?.let {
            addInvoicedObjectID(it)
        }
        row.articleIdentifier?.let {
            addElement("ArticleIdentifier", it)
        }
        row.articleGroupIdentifier?.forEach {
            addElement("ArticleGroupIdentifier", it)
        }
        row.articleName?.let {
            addElement("ArticleName", it)
        }
        row.articleDescription?.let {
            addElement("ArticleDescription", it)
        }
        row.articleInfoUrlText?.let {
            addElement("ArticleInfoUrlText", it)
        }
        row.buyerArticleIdentifier?.let {
            addElement("BuyerArticleIdentifier", it)
        }
        row.eanCode?.let {
            addElement("EanCode", it)
        }
        row.rowRegistrationNumberIdentifier?.let {
            addElement("RowRegistrationNumberIdentifier", it)
        }
        row.serialNumberIdentifier?.let {
            addElement("SerialNumberIdentifier", it)
        }
        row.rowActionCode?.let {
            addElement("RowActionCode", it)
        }
        row.rowDefinitionDetails?.forEach {
            addRowDefinitionDetails(it)
        }
        row.offeredQuantity?.forEach {
            addElement("OfferedQuantity", it.toPlainString())
        }
        return QuantityStage()
    }

    /**
     * Stage 2: Quantity fields (XSD lines 559-567)
     * - DeliveredQuantity
     * - OrderedQuantity
     * - ConfirmedQuantity
     * - PostDeliveredQuantity
     * - InvoicedQuantity
     * - CreditRequestedQuantity
     * - ReturnedQuantity
     * - StartDate
     * - EndDate
     */
    inner class QuantityStage {
        fun addQuantities(): PricingStage {
            row.deliveredQuantity?.forEach { quantity ->
                addQuantityElement("DeliveredQuantity", quantity)
            }
            row.orderedQuantity?.let {
                addElement("OrderedQuantity", it.toPlainString())
            }
            row.confirmedQuantity?.let {
                addElement("ConfirmedQuantity", it.toPlainString())
            }
            row.postDeliveredQuantity?.let {
                addElement("PostDeliveredQuantity", it.toPlainString())
            }
            row.invoicedQuantity?.forEach {
                addElement("InvoicedQuantity", it.toPlainString())
            }
            row.creditRequestedQuantity?.let {
                addElement("CreditRequestedQuantity", it.toPlainString())
            }
            row.returnedQuantity?.let {
                addElement("ReturnedQuantity", it.toPlainString())
            }
            row.startDate?.let {
                addDateElement("StartDate", it)
            }
            row.endDate?.let {
                addDateElement("EndDate", it)
            }
            return PricingStage()
        }
    }

    /**
     * Stage 3: Unit pricing fields (XSD lines 568-572)
     * - UnitPriceAmount
     * - UnitPriceDiscountAmount
     * - UnitPriceNetAmount
     * - UnitPriceVatIncludedAmount
     * - UnitPriceBaseQuantity
     */
    inner class PricingStage {
        fun addPricing(): ReferenceStage {
            row.unitPriceAmount?.let {
                addAmountElement("UnitPriceAmount", it.toPlainString())
            }
            row.unitPriceDiscountAmount?.let {
                addAmountElement("UnitPriceDiscountAmount", it.toPlainString())
            }
            row.unitPriceNetAmount?.let {
                addAmountElement("UnitPriceNetAmount", it.toPlainString())
            }
            row.unitPriceVatIncludedAmount?.let {
                addAmountElement("UnitPriceVatIncludedAmount", it.toPlainString())
            }
            row.unitPriceBaseQuantity?.let {
                addElement("UnitPriceBaseQuantity", it.toPlainString())
            }
            return ReferenceStage()
        }
    }

    /**
     * Stage 4: Reference and identification fields (XSD lines 573-597)
     * - RowIdentifier
     * - RowIdentifierUrlText
     * - RowOrderPositionIdentifier
     * - RowIdentifierDate
     * - RowPositionIdentifier
     * - OriginalInvoiceNumber
     * - OriginalInvoiceDate
     * - OriginalInvoiceReference
     * - RowOrdererName
     * - RowSalesPersonName
     * - RowOrderConfirmationIdentifier
     * - RowOrderConfirmationDate
     * - RowDeliveryIdentifier
     * - RowDeliveryIdentifierUrlText
     * - RowDeliveryDate
     * - RowQuotationIdentifier
     * - RowQuotationIdentifierUrlText
     * - RowAgreementIdentifier
     * - RowAgreementIdentifierUrlText
     * - RowRequestOfQuotationIdentifier
     * - RowRequestOfQuotationIdentifierUrlText
     * - RowPriceListIdentifier
     * - RowPriceListIdentifierUrlText
     * - RowBuyerReferenceIdentifier
     * - RowProjectReferenceIdentifier
     */
    inner class ReferenceStage {
        fun addReferences(): DeliveryAndPartiesStage {
            row.rowIdentifier?.let {
                addElement("RowIdentifier", it)
            }
            row.rowIdentifierUrlText?.let {
                addElement("RowIdentifierUrlText", it)
            }
            row.rowOrderPositionIdentifier?.let {
                addElement("RowOrderPositionIdentifier", it)
            }
            row.rowIdentifierDate?.let {
                addDateElement("RowIdentifierDate", it)
            }
            row.rowPositionIdentifier?.let {
                addElement("RowPositionIdentifier", it)
            }
            row.rowOriginalInvoiceIdentifier?.let {
                addElement("OriginalInvoiceNumber", it)
            }
            row.rowOriginalInvoiceDate?.let {
                addDateElement("OriginalInvoiceDate", it)
            }
            row.originalInvoiceReference?.forEach {
                addOriginalInvoiceReferenceRow(it)
            }
            row.rowOrdererName?.let {
                addElement("RowOrdererName", it)
            }
            row.rowSalesPersonName?.let {
                addElement("RowSalesPersonName", it)
            }
            row.rowOrderConfirmationIdentifier?.let {
                addElement("RowOrderConfirmationIdentifier", it)
            }
            row.rowOrderConfirmationDate?.let {
                addDateElement("RowOrderConfirmationDate", it)
            }
            row.rowDeliveryIdentifier?.let {
                addElement("RowDeliveryIdentifier", it)
            }
            row.rowDeliveryIdentifierUrlText?.let {
                addElement("RowDeliveryIdentifierUrlText", it)
            }
            row.rowDeliveryDate?.let {
                addDateElement("RowDeliveryDate", it)
            }
            row.rowQuotationReference?.let {
                addElement("RowQuotationIdentifier", it)
            }
            row.rowQuotationIdentifierUrlText?.let {
                addElement("RowQuotationIdentifierUrlText", it)
            }
            row.rowAgreementIdentifier?.let {
                addElement("RowAgreementIdentifier", it)
            }
            row.rowAgreementIdentifierUrlText?.let {
                addElement("RowAgreementIdentifierUrlText", it)
            }
            row.rowRequestOfQuotationIdentifier?.let {
                addElement("RowRequestOfQuotationIdentifier", it)
            }
            row.rowRequestOfQuotationIdentifierUrlText?.let {
                addElement("RowRequestOfQuotationIdentifierUrlText", it)
            }
            row.rowPriceListIdentifier?.let {
                addElement("RowPriceListIdentifier", it)
            }
            row.rowPriceListIdentifierUrlText?.let {
                addElement("RowPriceListIdentifierUrlText", it)
            }
            row.rowBuyerReferenceIdentifier?.let {
                addElement("RowBuyerReferenceIdentifier", it)
            }
            row.rowProjectReferenceIdentifier?.let {
                addElement("RowProjectReferenceIdentifier", it)
            }
            return DeliveryAndPartiesStage()
        }
    }

    /**
     * Stage 5: Delivery and party details (XSD lines 598-600)
     * - RowOverDuePaymentDetails
     * - RowAnyPartyDetails
     * - RowDeliveryDetails
     * - RowDelivererIdentifier
     * - RowDelivererName
     * - RowDelivererCountryCode
     * - RowDelivererCountryName
     * - RowDelivererCountrySubdivision
     */
    inner class DeliveryAndPartiesStage {
        fun addDeliveryAndParties(): AccountingStage {
            row.rowOverDuePaymentDetails?.let {
                // Add RowOverDuePaymentDetails element - complex type
            }
            row.rowAnyPartyDetails?.forEach {
                // Add RowAnyPartyDetails elements - complex type
            }
            row.rowDeliveryDetails?.let {
                // Add RowDeliveryDetails element - complex type
            }
            row.rowDelivererIdentifier?.let {
                addElement("RowDelivererIdentifier", it)
            }
            row.rowDelivererName?.forEach {
                addElement("RowDelivererName", it)
            }
            row.rowDelivererCountryCode?.let {
                addElement("RowDelivererCountryCode", it)
            }
            row.rowDelivererCountryName?.let {
                addElement("RowDelivererCountryName", it)
            }
            row.rowDelivererCountrySubdivision?.let {
                addElement("RowDelivererCountrySubdivision", it)
            }
            return AccountingStage()
        }
    }

    /**
     * Stage 6: Accounting and free text fields (XSD lines 601-610)
     * - RowShortProposedAccountIdentifier
     * - RowNormalProposedAccountIdentifier
     * - RowProposedAccountText
     * - RowAccountDimensionText
     * - RowSellerAccountText
     * - RowFreeText
     * - RowUsedQuantity
     * - RowPreviousMeterReadingDate
     * - RowLatestMeterReadingDate
     * - RowCalculatedQuantity
     */
    inner class AccountingStage {
        fun addAccountingInfo(): DiscountAndVatStage {
            row.rowShortProposedAccountIdentifier?.let {
                addElement("RowShortProposedAccountIdentifier", it)
            }
            row.rowNormalProposedAccountIdentifier?.let {
                addElement("RowNormalProposedAccountIdentifier", it)
            }
            row.rowProposedAccountText?.let {
                addElement("RowProposedAccountText", it)
            }
            row.rowAccountDimensionText?.let {
                addElement("RowAccountDimensionText", it)
            }
            row.rowSellerAccountText?.let {
                addElement("RowSellerAccountText", it)
            }
            row.rowFreeText?.forEach {
                addElement("RowFreeText", it)
            }
            row.rowUsedQuantity?.let {
                addElement("RowUsedQuantity", it.toPlainString())
            }
            row.rowPreviousMeterReadingDate?.let {
                addDateElement("RowPreviousMeterReadingDate", it)
            }
            row.rowLatestMeterReadingDate?.let {
                addDateElement("RowLatestMeterReadingDate", it)
            }
            row.rowCalculatedQuantity?.let {
                addElement("RowCalculatedQuantity", it.toPlainString())
            }
            return DiscountAndVatStage()
        }
    }

    /**
     * Stage 7: Pricing, discounts, charges, and VAT (XSD lines 611-623)
     * - RowAveragePriceAmount
     * - RowDiscountPercent
     * - RowDiscountAmount
     * - RowDiscountBaseAmount
     * - RowDiscountTypeCode
     * - RowDiscountTypeText
     * - RowProgressiveDiscountDetails
     * - RowChargeDetails
     * - RowVatRatePercent
     * - RowVatCode
     * - RowVatAmount
     * - RowVatExcludedAmount
     * - RowAmount
     */
    inner class DiscountAndVatStage {
        fun addPricingAndVat(): FinalStage {
            row.rowAveragePrice?.let {
                addAmountElement("RowAveragePriceAmount", it.toPlainString())
            }
            row.rowDiscountPercent?.let {
                addPercentageElement("RowDiscountPercent", it.toPlainString())
            }
            row.rowDiscountAmount?.let {
                addAmountElement("RowDiscountAmount", it.toPlainString())
            }
            row.rowDiscountBaseAmount?.let {
                addAmountElement("RowDiscountBaseAmount", it.toPlainString())
            }
            row.rowDiscountTypeCode?.let {
                addElement("RowDiscountTypeCode", it)
            }
            row.rowDiscountTypeText?.let {
                addElement("RowDiscountTypeText", it)
            }
            row.rowProgressiveDiscountDetails?.forEach { detail ->
                addRowProgressiveDiscountDetails(detail)
            }
            row.rowChargeDetails?.forEach { detail ->
                addRowChargeDetails(detail)
            }

            // VAT and amounts (all optional per XSD)
            row.rowVatRatePercent?.let {
                addPercentageElement("RowVatRatePercent", it.toPlainString())
            }
            row.rowVatCode?.let {
                addElement("RowVatCode", it)
            }
            row.rowVatAmount?.let {
                addAmountElement("RowVatAmount", it.toPlainString())
            }
            row.rowVatExcludedAmount?.let {
                addAmountElement("RowVatExcludedAmount", it.toPlainString())
            }
            row.rowAmount?.let {
                addAmountElement("RowAmount", it.toPlainString())
            }

            return FinalStage()
        }
    }

    /**
     * Final stage: Transaction details (XSD line 624)
     * - RowTransactionDetails
     */
    inner class FinalStage {
        fun build() {
            row.rowTransactionDetails?.let {
                addRowTransactionDetails(it)
            }
            // Note: SubInvoiceRow is NOT part of InvoiceRowGroup in XSD
        }
    }

    // Helper methods
    private fun addElement(name: String, value: String) {
        val elem = doc.createElement(name)
        elem.textContent = value
        element.appendChild(elem)
    }

    private fun addAmountElement(name: String, value: String) {
        val elem = doc.createElement(name)
        elem.setAttribute("AmountCurrencyIdentifier", currency)
        elem.textContent = value.replace(".", ",")
        element.appendChild(elem)
    }

    private fun addPercentageElement(name: String, value: String) {
        val elem = doc.createElement(name)
        elem.textContent = value.replace(".", ",")
        element.appendChild(elem)
    }

    private fun addDateElement(name: String, value: LocalDate) {
        val elem = doc.createElement(name)
        elem.setAttribute("Format", "CCYYMMDD")
        elem.textContent = value.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"))
        element.appendChild(elem)
    }

    private fun addInvoicedObjectID(invoicedObjectID: InvoicedObjectID) {
        val elem = doc.createElement("InvoicedObjectID")
        invoicedObjectID.schemeIdentifier?.let {
            elem.setAttribute("IdentificationSchemeName", it)
        }
        elem.textContent = invoicedObjectID.identifier
        element.appendChild(elem)
    }

    private fun addQuantityElement(name: String, quantity: Quantity) {
        val elem = doc.createElement(name)
        quantity.quantityType?.let {
            elem.setAttribute("QuantityUnitCode", it)
        }
        elem.textContent = quantity.amount.toPlainString()
        element.appendChild(elem)
    }

    private fun addRowDefinitionDetails(details: RowDefinitionDetails) {
        val elem = doc.createElement("RowDefinitionDetails")

        val headerElem = doc.createElement("RowDefinitionHeaderText")
        headerElem.textContent = details.rowDefinitionHeaderText
        // DefinitionCode is an attribute on RowDefinitionHeaderText, not a separate element
        if (details.rowDefinitionCode.isNotEmpty()) {
            headerElem.setAttribute("DefinitionCode", details.rowDefinitionCode)
        }
        elem.appendChild(headerElem)

        details.rowDefinitionValue?.let {
            val valueElem = doc.createElement("RowDefinitionValue")
            valueElem.textContent = it
            elem.appendChild(valueElem)
        }

        element.appendChild(elem)
    }

    private fun addOriginalInvoiceReferenceRow(reference: OriginalInvoiceReferenceRow) {
        val elem = doc.createElement("OriginalInvoiceReference")

        val idElem = doc.createElement("OriginalInvoiceReferenceIdentifier")
        idElem.textContent = reference.originalInvoiceReferenceIdentifier
        elem.appendChild(idElem)

        reference.originalInvoiceReferenceDate?.let {
            val dateElem = doc.createElement("OriginalInvoiceReferenceDate")
            dateElem.setAttribute("Format", "CCYYMMDD")
            dateElem.textContent = it.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"))
            elem.appendChild(dateElem)
        }

        element.appendChild(elem)
    }

    private fun addRowTransactionDetails(details: RowTransactionDetails) {
        val elem = doc.createElement("RowTransactionDetails")

        val typeCodeElem = doc.createElement("RowTransactionTypeCode")
        typeCodeElem.textContent = details.rowTransactionTypeCode
        elem.appendChild(typeCodeElem)

        details.rowTransactionTypeText?.let {
            val typeTextElem = doc.createElement("RowTransactionTypeText")
            typeTextElem.textContent = it
            elem.appendChild(typeTextElem)
        }

        details.rowTransactionIdentifier?.let {
            val idElem = doc.createElement("RowTransactionIdentifier")
            idElem.textContent = it
            elem.appendChild(idElem)
        }

        details.rowTransactionDate?.let {
            val dateElem = doc.createElement("RowTransactionDate")
            dateElem.setAttribute("Format", "CCYYMMDD")
            dateElem.textContent = it.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"))
            elem.appendChild(dateElem)
        }

        element.appendChild(elem)
    }

    private fun addRowProgressiveDiscountDetails(details: RowProgressiveDiscountDetails) {
        val elem = doc.createElement("RowProgressiveDiscountDetails")

        details.rowDiscountPercent?.let {
            val percentElem = doc.createElement("RowDiscountPercent")
            percentElem.textContent = it.toPlainString().replace(".", ",")
            elem.appendChild(percentElem)
        }

        details.rowDiscountAmount?.let {
            val amountElem = doc.createElement("RowDiscountAmount")
            amountElem.setAttribute("AmountCurrencyIdentifier", currency)
            amountElem.textContent = it.toPlainString().replace(".", ",")
            elem.appendChild(amountElem)
        }

        details.rowDiscountBaseAmount?.let {
            val baseAmountElem = doc.createElement("RowDiscountBaseAmount")
            baseAmountElem.setAttribute("AmountCurrencyIdentifier", currency)
            baseAmountElem.textContent = it.toPlainString().replace(".", ",")
            elem.appendChild(baseAmountElem)
        }

        details.rowDiscountTypeCode?.let {
            val codeElem = doc.createElement("RowDiscountTypeCode")
            codeElem.textContent = it
            elem.appendChild(codeElem)
        }

        details.rowDiscountTypeText?.let {
            val textElem = doc.createElement("RowDiscountTypeText")
            textElem.textContent = it
            elem.appendChild(textElem)
        }

        element.appendChild(elem)
    }

    private fun addRowChargeDetails(details: RowChargeDetails) {
        val elem = doc.createElement("RowChargeDetails")

        details.reasonText?.let {
            val textElem = doc.createElement("ReasonText")
            textElem.textContent = it
            elem.appendChild(textElem)
        }

        details.reasonCode?.let {
            val codeElem = doc.createElement("ReasonCode")
            codeElem.textContent = it
            elem.appendChild(codeElem)
        }

        details.percent?.let {
            val percentElem = doc.createElement("Percent")
            percentElem.textContent = it.toPlainString().replace(".", ",")
            elem.appendChild(percentElem)
        }

        details.amount?.let {
            val amountElem = doc.createElement("Amount")
            amountElem.setAttribute("AmountCurrencyIdentifier", currency)
            amountElem.textContent = it.toPlainString().replace(".", ",")
            elem.appendChild(amountElem)
        }

        details.baseAmount?.let {
            val baseAmountElem = doc.createElement("BaseAmount")
            baseAmountElem.setAttribute("AmountCurrencyIdentifier", currency)
            baseAmountElem.textContent = it.toPlainString().replace(".", ",")
            elem.appendChild(baseAmountElem)
        }

        element.appendChild(elem)
    }
}
