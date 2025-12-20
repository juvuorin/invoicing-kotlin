package com.invoicing

import com.invoicing.domain.*
import com.invoicing.persistence.*
import com.invoicing.service.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.toJavaLocalDate
import kotlinx.serialization.json.Json
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import java.io.File

fun main() {
    // Initialize database
    val database = Database.connect(
        url = "jdbc:sqlite:invoicing.db",
        driver = "org.sqlite.JDBC"
    )

    initDatabase(database)
    initAccountingDatabase(database)

    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    val accountingService = AccountingService()

    install(ContentNegotiation) {
        json(Json {
            prettyPrint = true
            isLenient = true
            ignoreUnknownKeys = true
        })
    }

    install(StatusPages) {
        exception<Throwable> { call, cause ->
            call.respondText(
                text = "500: ${cause.localizedMessage}",
                status = HttpStatusCode.InternalServerError
            )
            cause.printStackTrace()
        }
    }

    routing {
        // Health check
        get("/health") {
            call.respondText("OK", status = HttpStatusCode.OK)
        }

        // Purchase Invoice routes
        route("/api/purchase-invoices") {
            // Get all purchase invoices
            get {
                val invoices = transaction {
                    PurchaseInvoices.selectAll().map { row ->
                        val invoiceId = row[PurchaseInvoices.id].value
                        val lineItems = PurchaseLineItems
                            .select { PurchaseLineItems.purchaseInvoiceId eq invoiceId }
                            .map { it.toInvoiceLineItem() }
                        row.toPurchaseInvoice(lineItems)
                    }
                }
                call.respond(invoices)
            }

            // Get purchase invoice by ID
            get("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@get call.respondText("Bad Request", status = HttpStatusCode.BadRequest)

                val invoice = transaction {
                    PurchaseInvoices.select { PurchaseInvoices.id eq id }
                        .map { row ->
                            val lineItems = PurchaseLineItems
                                .select { PurchaseLineItems.purchaseInvoiceId eq id }
                                .map { it.toInvoiceLineItem() }
                            row.toPurchaseInvoice(lineItems)
                        }
                        .singleOrNull()
                }

                if (invoice != null) {
                    call.respond(invoice)
                } else {
                    call.respondText("Not Found", status = HttpStatusCode.NotFound)
                }
            }

            // Create purchase invoice
            post {
                val invoice = call.receive<PurchaseInvoice>()
                val now = Clock.System.now()

                val newId = transaction {
                    val invoiceId = PurchaseInvoices.insertAndGetId {
                        it[number] = invoice.number
                        it[supplierName] = invoice.supplierName
                        it[supplierAddress] = invoice.supplierAddress
                        it[supplierVatNumber] = invoice.supplierVatNumber
                        it[date] = invoice.date.toJavaLocalDate()
                        it[dueDate] = invoice.dueDate.toJavaLocalDate()
                        it[totalExclVat] = invoice.totalExclVat
                        it[totalVat] = invoice.totalVat
                        it[totalInclVat] = invoice.totalInclVat
                        it[status] = invoice.status
                        it[notes] = invoice.notes
                        it[createdAt] = java.time.Instant.ofEpochSecond(now.epochSeconds)
                        it[updatedAt] = java.time.Instant.ofEpochSecond(now.epochSeconds)
                    }

                    // Insert line items
                    invoice.lineItems.forEach { lineItem ->
                        PurchaseLineItems.insert {
                            it[purchaseInvoiceId] = invoiceId
                            it[description] = lineItem.description
                            it[quantity] = lineItem.quantity
                            it[unitPrice] = lineItem.unitPrice
                            it[vatRate] = lineItem.vatRate
                            it[totalExclVat] = lineItem.totalExclVat
                            it[vatAmount] = lineItem.vatAmount
                            it[totalInclVat] = lineItem.totalInclVat
                        }
                    }

                    invoiceId.value
                }

                // Record accounting transaction
                val createdInvoice = invoice.copy(id = newId)
                accountingService.recordPurchaseInvoiceCreated(createdInvoice)

                call.respond(HttpStatusCode.Created, mapOf("id" to newId))
            }

            // Update purchase invoice status
            patch("/{id}/status") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@patch call.respondText("Bad Request", status = HttpStatusCode.BadRequest)

                val request = call.receive<StatusUpdateRequest>()
                val now = Clock.System.now()
                val paymentDate = now.toLocalDateTime(TimeZone.UTC).date

                val result = transaction {
                    val invoiceRow = PurchaseInvoices.select { PurchaseInvoices.id eq id }
                        .singleOrNull()
                        ?: return@transaction null

                    val currentStatus = invoiceRow[PurchaseInvoices.status]

                    // Validate transition
                    when (val validationResult = validatePurchaseTransition(currentStatus, request.newStatus)) {
                        is TransitionResult.Allowed -> {
                            PurchaseInvoices.update({ PurchaseInvoices.id eq id }) {
                                it[status] = request.newStatus
                                it[updatedAt] = java.time.Instant.ofEpochSecond(now.epochSeconds)
                            }

                            // Record accounting transaction if marked as PAID
                            if (request.newStatus == PurchaseInvoiceStatus.PAID) {
                                val lineItems = PurchaseLineItems
                                    .select { PurchaseLineItems.purchaseInvoiceId eq id }
                                    .map { it.toInvoiceLineItem() }
                                val fullInvoice = invoiceRow.toPurchaseInvoice(lineItems)
                                accountingService.recordPurchaseInvoicePaid(fullInvoice, paymentDate)
                            }

                            StatusUpdateResponse(success = true, message = validationResult.reason)
                        }
                        is TransitionResult.Denied -> {
                            StatusUpdateResponse(success = false, error = validationResult.reason)
                        }
                    }
                }

                if (result != null) {
                    call.respond(result)
                } else {
                    call.respondText("Not Found", status = HttpStatusCode.NotFound)
                }
            }
        }

        // Sales Invoice routes
        route("/api/sales-invoices") {
            // Get all sales invoices
            get {
                val invoices = transaction {
                    SalesInvoices.selectAll().map { row ->
                        val invoiceId = row[SalesInvoices.id].value
                        val lineItems = SalesLineItems
                            .select { SalesLineItems.salesInvoiceId eq invoiceId }
                            .map { it.toSalesInvoiceLineItem() }
                        row.toSalesInvoice(lineItems)
                    }
                }
                call.respond(invoices)
            }

            // Create sales invoice
            post {
                val invoice = call.receive<SalesInvoice>()
                val now = Clock.System.now()

                val newId = transaction {
                    val invoiceId = SalesInvoices.insertAndGetId {
                        it[number] = invoice.number
                        it[customerName] = invoice.customerName
                        it[customerAddress] = invoice.customerAddress
                        it[customerVatNumber] = invoice.customerVatNumber
                        it[date] = invoice.date.toJavaLocalDate()
                        it[dueDate] = invoice.dueDate.toJavaLocalDate()
                        it[totalExclVat] = invoice.totalExclVat
                        it[totalVat] = invoice.totalVat
                        it[totalInclVat] = invoice.totalInclVat
                        it[status] = invoice.status
                        it[notes] = invoice.notes
                        it[paymentTerms] = invoice.paymentTerms
                        it[createdAt] = java.time.Instant.ofEpochSecond(now.epochSeconds)
                        it[updatedAt] = java.time.Instant.ofEpochSecond(now.epochSeconds)
                    }

                    // Insert line items
                    invoice.lineItems.forEach { lineItem ->
                        SalesLineItems.insert {
                            it[salesInvoiceId] = invoiceId
                            it[description] = lineItem.description
                            it[quantity] = lineItem.quantity
                            it[unitPrice] = lineItem.unitPrice
                            it[vatRate] = lineItem.vatRate
                            it[totalExclVat] = lineItem.totalExclVat
                            it[vatAmount] = lineItem.vatAmount
                            it[totalInclVat] = lineItem.totalInclVat
                        }
                    }

                    invoiceId.value
                }

                // Record accounting transaction
                val createdInvoice = invoice.copy(id = newId)
                accountingService.recordSalesInvoiceCreated(createdInvoice)

                call.respond(HttpStatusCode.Created, mapOf("id" to newId))
            }

            // Update sales invoice status
            patch("/{id}/status") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@patch call.respondText("Bad Request", status = HttpStatusCode.BadRequest)

                val request = call.receive<SalesStatusUpdateRequest>()
                val now = Clock.System.now()
                val paymentDate = now.toLocalDateTime(TimeZone.UTC).date

                val result = transaction {
                    val invoiceRow = SalesInvoices.select { SalesInvoices.id eq id }
                        .singleOrNull()
                        ?: return@transaction null

                    val currentStatus = invoiceRow[SalesInvoices.status]

                    // Validate transition
                    when (val validationResult = validateSalesTransition(currentStatus, request.newStatus)) {
                        is TransitionResult.Allowed -> {
                            SalesInvoices.update({ SalesInvoices.id eq id }) {
                                it[status] = request.newStatus
                                it[updatedAt] = java.time.Instant.ofEpochSecond(now.epochSeconds)
                            }

                            // Record accounting transaction if marked as PAID
                            if (request.newStatus == SalesInvoiceStatus.PAID) {
                                val lineItems = SalesLineItems
                                    .select { SalesLineItems.salesInvoiceId eq id }
                                    .map { it.toSalesInvoiceLineItem() }
                                val fullInvoice = invoiceRow.toSalesInvoice(lineItems)
                                accountingService.recordSalesInvoicePaid(fullInvoice, paymentDate)
                            }

                            StatusUpdateResponse(success = true, message = validationResult.reason)
                        }
                        is TransitionResult.Denied -> {
                            StatusUpdateResponse(success = false, error = validationResult.reason)
                        }
                    }
                }

                if (result != null) {
                    call.respond(result)
                } else {
                    call.respondText("Not Found", status = HttpStatusCode.NotFound)
                }
            }
        }

        // Accounting routes
        route("/api/accounting") {
            // Get chart of accounts
            get("/accounts") {
                val accounts = transaction {
                    Accounts.selectAll().map { it.toAccount() }
                }
                call.respond(accounts)
            }

            // Get all journal entries
            get("/journal-entries") {
                val entries = accountingService.getAllJournalEntries()
                call.respond(entries)
            }

            // Get journal entries for a specific invoice
            get("/journal-entries/{referenceType}/{referenceId}") {
                val referenceType = call.parameters["referenceType"]
                    ?: return@get call.respondText("Bad Request", status = HttpStatusCode.BadRequest)
                val referenceId = call.parameters["referenceId"]?.toIntOrNull()
                    ?: return@get call.respondText("Bad Request", status = HttpStatusCode.BadRequest)

                val entries = accountingService.getJournalEntriesForReference(referenceType, referenceId)
                call.respond(entries)
            }

            // Get trial balance
            get("/trial-balance") {
                val asOfDateStr = call.parameters["asOfDate"]
                val asOfDate = if (asOfDateStr != null) {
                    kotlinx.datetime.LocalDate.parse(asOfDateStr)
                } else {
                    Clock.System.now().toLocalDateTime(TimeZone.UTC).date
                }

                val trialBalance = accountingService.getTrialBalance(asOfDate)
                call.respond(trialBalance)
            }

            // Get account balance
            get("/accounts/{accountId}/balance") {
                val accountId = call.parameters["accountId"]?.toIntOrNull()
                    ?: return@get call.respondText("Bad Request", status = HttpStatusCode.BadRequest)

                val balance = accountingService.getAccountBalance(accountId)
                call.respond(balance)
            }
        }
    }
}

@kotlinx.serialization.Serializable
data class SalesStatusUpdateRequest(
    val newStatus: SalesInvoiceStatus
)

@kotlinx.serialization.Serializable
data class StatusUpdateRequest(
    val newStatus: PurchaseInvoiceStatus
)

@kotlinx.serialization.Serializable
data class StatusUpdateResponse(
    val success: Boolean,
    val message: String? = null,
    val error: String? = null
)
