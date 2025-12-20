package com.invoicing.domain

import kotlinx.serialization.Serializable
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Instant

/**
 * Invoice line item representing a single line in an invoice
 */
@Serializable
data class InvoiceLineItem(
    val description: String,
    val quantity: Double,
    val unitPrice: Double,
    val vatRate: Double,
    val totalExclVat: Double,
    val vatAmount: Double,
    val totalInclVat: Double
)

/**
 * Purchase Invoice Status
 * Purchase invoices go through: Received -> Unfinished -> InApproval -> Approved/Rejected -> Paid
 */
@Serializable
enum class PurchaseInvoiceStatus {
    RECEIVED,
    UNFINISHED,
    IN_APPROVAL,
    APPROVED,
    PAID,
    REJECTED
}

/**
 * Sales Invoice Status
 * Sales invoices go through: Draft -> Sent -> Open -> Paid/Cancelled
 */
@Serializable
enum class SalesInvoiceStatus {
    DRAFT,
    SENT,
    OPEN,
    PAID,
    CANCELLED
}

/**
 * Purchase Invoice
 */
@Serializable
data class PurchaseInvoice(
    val id: Int? = null,
    val number: String? = null,
    val supplierName: String,
    val supplierAddress: String? = null,
    val supplierVatNumber: String? = null,
    @Serializable(with = LocalDateSerializer::class)
    val date: LocalDate,
    @Serializable(with = LocalDateSerializer::class)
    val dueDate: LocalDate,
    val lineItems: List<InvoiceLineItem>,
    val totalExclVat: Double,
    val totalVat: Double,
    val totalInclVat: Double,
    val status: PurchaseInvoiceStatus,
    val notes: String? = null,
    @Serializable(with = InstantSerializer::class)
    val createdAt: Instant? = null,
    @Serializable(with = InstantSerializer::class)
    val updatedAt: Instant? = null
)

/**
 * Sales Invoice
 */
@Serializable
data class SalesInvoice(
    val id: Int? = null,
    val number: String? = null,
    val customerName: String,
    val customerAddress: String? = null,
    val customerVatNumber: String? = null,
    @Serializable(with = LocalDateSerializer::class)
    val date: LocalDate,
    @Serializable(with = LocalDateSerializer::class)
    val dueDate: LocalDate,
    val lineItems: List<InvoiceLineItem>,
    val totalExclVat: Double,
    val totalVat: Double,
    val totalInclVat: Double,
    val status: SalesInvoiceStatus,
    val notes: String? = null,
    val paymentTerms: String? = null,
    @Serializable(with = InstantSerializer::class)
    val createdAt: Instant? = null,
    @Serializable(with = InstantSerializer::class)
    val updatedAt: Instant? = null
)
