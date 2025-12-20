package com.invoicing.persistence

import com.invoicing.domain.*
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.toJavaLocalDate
import kotlinx.datetime.toKotlinLocalDate
import org.jetbrains.exposed.dao.id.IntIdTable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.javatime.date
import org.jetbrains.exposed.sql.javatime.timestamp
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.ZoneOffset

/**
 * Purchase Invoice table
 */
object PurchaseInvoices : IntIdTable("purchase_invoices") {
    val number = varchar("number", 50).nullable()
    val supplierName = varchar("supplier_name", 255)
    val supplierAddress = text("supplier_address").nullable()
    val supplierVatNumber = varchar("supplier_vat_number", 50).nullable()
    val date = date("date")
    val dueDate = date("due_date")
    val totalExclVat = double("total_excl_vat")
    val totalVat = double("total_vat")
    val totalInclVat = double("total_incl_vat")
    val status = enumerationByName<PurchaseInvoiceStatus>("status", 50)
    val notes = text("notes").nullable()
    val createdAt = timestamp("created_at")
    val updatedAt = timestamp("updated_at")
}

/**
 * Sales Invoice table
 */
object SalesInvoices : IntIdTable("sales_invoices") {
    val number = varchar("number", 50).nullable()
    val customerName = varchar("customer_name", 255)
    val customerAddress = text("customer_address").nullable()
    val customerVatNumber = varchar("customer_vat_number", 50).nullable()
    val date = date("date")
    val dueDate = date("due_date")
    val totalExclVat = double("total_excl_vat")
    val totalVat = double("total_vat")
    val totalInclVat = double("total_incl_vat")
    val status = enumerationByName<SalesInvoiceStatus>("status", 50)
    val notes = text("notes").nullable()
    val paymentTerms = text("payment_terms").nullable()
    val createdAt = timestamp("created_at")
    val updatedAt = timestamp("updated_at")
}

/**
 * Purchase Line Items table
 */
object PurchaseLineItems : IntIdTable("purchase_line_items") {
    val purchaseInvoiceId = reference("purchase_invoice_id", PurchaseInvoices)
    val description = text("description")
    val quantity = double("quantity")
    val unitPrice = double("unit_price")
    val vatRate = double("vat_rate")
    val totalExclVat = double("total_excl_vat")
    val vatAmount = double("vat_amount")
    val totalInclVat = double("total_incl_vat")
}

/**
 * Sales Line Items table
 */
object SalesLineItems : IntIdTable("sales_line_items") {
    val salesInvoiceId = reference("sales_invoice_id", SalesInvoices)
    val description = text("description")
    val quantity = double("quantity")
    val unitPrice = double("unit_price")
    val vatRate = double("vat_rate")
    val totalExclVat = double("total_excl_vat")
    val vatAmount = double("vat_amount")
    val totalInclVat = double("total_incl_vat")
}

/**
 * Purchase Invoice Audit Log table
 */
object PurchaseInvoiceAuditLogs : IntIdTable("purchase_invoice_audit_logs") {
    val purchaseInvoiceId = reference("purchase_invoice_id", PurchaseInvoices)
    val eventType = varchar("event_type", 50)
    val oldStatus = enumerationByName<PurchaseInvoiceStatus>("old_status", 50).nullable()
    val newStatus = enumerationByName<PurchaseInvoiceStatus>("new_status", 50)
    val changedBy = varchar("changed_by", 255).nullable()
    val changeReason = text("change_reason").nullable()
    val metadata = text("metadata").nullable()
    val timestamp = timestamp("timestamp")
}

/**
 * Sales Invoice Audit Log table
 */
object SalesInvoiceAuditLogs : IntIdTable("sales_invoice_audit_logs") {
    val salesInvoiceId = reference("sales_invoice_id", SalesInvoices)
    val eventType = varchar("event_type", 50)
    val oldStatus = enumerationByName<SalesInvoiceStatus>("old_status", 50).nullable()
    val newStatus = enumerationByName<SalesInvoiceStatus>("new_status", 50)
    val changedBy = varchar("changed_by", 255).nullable()
    val changeReason = text("change_reason").nullable()
    val metadata = text("metadata").nullable()
    val timestamp = timestamp("timestamp")
}

/**
 * Helper functions to convert between domain and database types
 */

fun ResultRow.toPurchaseInvoice(lineItems: List<InvoiceLineItem>): PurchaseInvoice {
    return PurchaseInvoice(
        id = this[PurchaseInvoices.id].value,
        number = this[PurchaseInvoices.number],
        supplierName = this[PurchaseInvoices.supplierName],
        supplierAddress = this[PurchaseInvoices.supplierAddress],
        supplierVatNumber = this[PurchaseInvoices.supplierVatNumber],
        date = this[PurchaseInvoices.date].toKotlinLocalDate(),
        dueDate = this[PurchaseInvoices.dueDate].toKotlinLocalDate(),
        lineItems = lineItems,
        totalExclVat = this[PurchaseInvoices.totalExclVat],
        totalVat = this[PurchaseInvoices.totalVat],
        totalInclVat = this[PurchaseInvoices.totalInclVat],
        status = this[PurchaseInvoices.status],
        notes = this[PurchaseInvoices.notes],
        createdAt = Instant.fromEpochSeconds(this[PurchaseInvoices.createdAt].epochSecond),
        updatedAt = Instant.fromEpochSeconds(this[PurchaseInvoices.updatedAt].epochSecond)
    )
}

fun ResultRow.toSalesInvoice(lineItems: List<InvoiceLineItem>): SalesInvoice {
    return SalesInvoice(
        id = this[SalesInvoices.id].value,
        number = this[SalesInvoices.number],
        customerName = this[SalesInvoices.customerName],
        customerAddress = this[SalesInvoices.customerAddress],
        customerVatNumber = this[SalesInvoices.customerVatNumber],
        date = this[SalesInvoices.date].toKotlinLocalDate(),
        dueDate = this[SalesInvoices.dueDate].toKotlinLocalDate(),
        lineItems = lineItems,
        totalExclVat = this[SalesInvoices.totalExclVat],
        totalVat = this[SalesInvoices.totalVat],
        totalInclVat = this[SalesInvoices.totalInclVat],
        status = this[SalesInvoices.status],
        notes = this[SalesInvoices.notes],
        paymentTerms = this[SalesInvoices.paymentTerms],
        createdAt = Instant.fromEpochSeconds(this[SalesInvoices.createdAt].epochSecond),
        updatedAt = Instant.fromEpochSeconds(this[SalesInvoices.updatedAt].epochSecond)
    )
}

fun ResultRow.toInvoiceLineItem(): InvoiceLineItem {
    return InvoiceLineItem(
        description = this[PurchaseLineItems.description],
        quantity = this[PurchaseLineItems.quantity],
        unitPrice = this[PurchaseLineItems.unitPrice],
        vatRate = this[PurchaseLineItems.vatRate],
        totalExclVat = this[PurchaseLineItems.totalExclVat],
        vatAmount = this[PurchaseLineItems.vatAmount],
        totalInclVat = this[PurchaseLineItems.totalInclVat]
    )
}

fun ResultRow.toSalesInvoiceLineItem(): InvoiceLineItem {
    return InvoiceLineItem(
        description = this[SalesLineItems.description],
        quantity = this[SalesLineItems.quantity],
        unitPrice = this[SalesLineItems.unitPrice],
        vatRate = this[SalesLineItems.vatRate],
        totalExclVat = this[SalesLineItems.totalExclVat],
        vatAmount = this[SalesLineItems.vatAmount],
        totalInclVat = this[SalesLineItems.totalInclVat]
    )
}

/**
 * Initialize database schema
 */
fun initDatabase(database: Database) {
    transaction(database) {
        SchemaUtils.create(
            PurchaseInvoices,
            SalesInvoices,
            PurchaseLineItems,
            SalesLineItems,
            PurchaseInvoiceAuditLogs,
            SalesInvoiceAuditLogs
        )
    }
}
