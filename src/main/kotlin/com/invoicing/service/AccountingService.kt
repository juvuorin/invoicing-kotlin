package com.invoicing.service

import com.invoicing.domain.*
import com.invoicing.persistence.*
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.toJavaLocalDate
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction

/**
 * Service for handling accounting operations
 */
class AccountingService {

    /**
     * Create a journal entry from a purchase invoice
     *
     * When a purchase invoice is created:
     * DR Purchases (expense)
     * DR VAT Receivable (asset)
     *    CR Accounts Payable (liability)
     */
    fun recordPurchaseInvoiceCreated(invoice: PurchaseInvoice): Result<JournalEntry> {
        return transaction {
            try {
                val accountsMap = getAccountsByCode()

                val lines = listOf(
                    // Debit: Purchases (or COGS)
                    JournalEntryLine(
                        accountId = accountsMap[StandardAccounts.PURCHASES]!!,
                        entryType = EntryType.DEBIT,
                        amount = invoice.totalExclVat,
                        description = "Purchase from ${invoice.supplierName}"
                    ),
                    // Debit: VAT Receivable
                    JournalEntryLine(
                        accountId = accountsMap[StandardAccounts.VAT_RECEIVABLE]!!,
                        entryType = EntryType.DEBIT,
                        amount = invoice.totalVat,
                        description = "VAT on purchases"
                    ),
                    // Credit: Accounts Payable
                    JournalEntryLine(
                        accountId = accountsMap[StandardAccounts.ACCOUNTS_PAYABLE]!!,
                        entryType = EntryType.CREDIT,
                        amount = invoice.totalInclVat,
                        description = "Amount owed to ${invoice.supplierName}"
                    )
                )

                val entryResult = createJournalEntry(
                    transactionType = TransactionType.PURCHASE_INVOICE_CREATED,
                    date = invoice.date,
                    description = "Purchase Invoice ${invoice.number ?: "DRAFT"} - ${invoice.supplierName}",
                    referenceType = "PurchaseInvoice",
                    referenceId = invoice.id,
                    lines = lines
                )

                entryResult.getOrNull()?.let { entry ->
                    val savedEntry = saveJournalEntry(entry)
                    Result.success(savedEntry)
                } ?: entryResult
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    /**
     * Record payment of a purchase invoice
     *
     * When a purchase invoice is paid:
     * DR Accounts Payable (liability)
     *    CR Bank/Cash (asset)
     */
    fun recordPurchaseInvoicePaid(invoice: PurchaseInvoice, paymentDate: LocalDate): Result<JournalEntry> {
        return transaction {
            try {
                val accountsMap = getAccountsByCode()

                val lines = listOf(
                    // Debit: Accounts Payable
                    JournalEntryLine(
                        accountId = accountsMap[StandardAccounts.ACCOUNTS_PAYABLE]!!,
                        entryType = EntryType.DEBIT,
                        amount = invoice.totalInclVat,
                        description = "Payment to ${invoice.supplierName}"
                    ),
                    // Credit: Bank
                    JournalEntryLine(
                        accountId = accountsMap[StandardAccounts.BANK]!!,
                        entryType = EntryType.CREDIT,
                        amount = invoice.totalInclVat,
                        description = "Payment via bank transfer"
                    )
                )

                val entryResult = createJournalEntry(
                    transactionType = TransactionType.PURCHASE_INVOICE_PAID,
                    date = paymentDate,
                    description = "Payment for Purchase Invoice ${invoice.number ?: invoice.id} - ${invoice.supplierName}",
                    referenceType = "PurchaseInvoice",
                    referenceId = invoice.id,
                    lines = lines
                )

                entryResult.getOrNull()?.let { entry ->
                    val savedEntry = saveJournalEntry(entry)
                    Result.success(savedEntry)
                } ?: entryResult
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    /**
     * Create a journal entry from a sales invoice
     *
     * When a sales invoice is created:
     * DR Accounts Receivable (asset)
     *    CR Sales Revenue (revenue)
     *    CR VAT Payable (liability)
     */
    fun recordSalesInvoiceCreated(invoice: SalesInvoice): Result<JournalEntry> {
        return transaction {
            try {
                val accountsMap = getAccountsByCode()

                val lines = listOf(
                    // Debit: Accounts Receivable
                    JournalEntryLine(
                        accountId = accountsMap[StandardAccounts.ACCOUNTS_RECEIVABLE]!!,
                        entryType = EntryType.DEBIT,
                        amount = invoice.totalInclVat,
                        description = "Amount due from ${invoice.customerName}"
                    ),
                    // Credit: Sales Revenue
                    JournalEntryLine(
                        accountId = accountsMap[StandardAccounts.SALES_REVENUE]!!,
                        entryType = EntryType.CREDIT,
                        amount = invoice.totalExclVat,
                        description = "Sales to ${invoice.customerName}"
                    ),
                    // Credit: VAT Payable
                    JournalEntryLine(
                        accountId = accountsMap[StandardAccounts.VAT_PAYABLE]!!,
                        entryType = EntryType.CREDIT,
                        amount = invoice.totalVat,
                        description = "VAT on sales"
                    )
                )

                val entryResult = createJournalEntry(
                    transactionType = TransactionType.SALES_INVOICE_CREATED,
                    date = invoice.date,
                    description = "Sales Invoice ${invoice.number ?: "DRAFT"} - ${invoice.customerName}",
                    referenceType = "SalesInvoice",
                    referenceId = invoice.id,
                    lines = lines
                )

                entryResult.getOrNull()?.let { entry ->
                    val savedEntry = saveJournalEntry(entry)
                    Result.success(savedEntry)
                } ?: entryResult
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    /**
     * Record payment received for a sales invoice
     *
     * When a sales invoice is paid:
     * DR Bank/Cash (asset)
     *    CR Accounts Receivable (asset)
     */
    fun recordSalesInvoicePaid(invoice: SalesInvoice, paymentDate: LocalDate): Result<JournalEntry> {
        return transaction {
            try {
                val accountsMap = getAccountsByCode()

                val lines = listOf(
                    // Debit: Bank
                    JournalEntryLine(
                        accountId = accountsMap[StandardAccounts.BANK]!!,
                        entryType = EntryType.DEBIT,
                        amount = invoice.totalInclVat,
                        description = "Payment received from ${invoice.customerName}"
                    ),
                    // Credit: Accounts Receivable
                    JournalEntryLine(
                        accountId = accountsMap[StandardAccounts.ACCOUNTS_RECEIVABLE]!!,
                        entryType = EntryType.CREDIT,
                        amount = invoice.totalInclVat,
                        description = "Payment for invoice ${invoice.number ?: invoice.id}"
                    )
                )

                val entryResult = createJournalEntry(
                    transactionType = TransactionType.SALES_INVOICE_PAID,
                    date = paymentDate,
                    description = "Payment received for Sales Invoice ${invoice.number ?: invoice.id} - ${invoice.customerName}",
                    referenceType = "SalesInvoice",
                    referenceId = invoice.id,
                    lines = lines
                )

                entryResult.getOrNull()?.let { entry ->
                    val savedEntry = saveJournalEntry(entry)
                    Result.success(savedEntry)
                } ?: entryResult
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    /**
     * Save a journal entry to the database and post to general ledger
     */
    private fun saveJournalEntry(entry: JournalEntry): JournalEntry {
        val now = java.time.Instant.now()

        // Insert journal entry header
        val journalEntryId = JournalEntries.insertAndGetId {
            it[transactionType] = entry.transactionType
            it[date] = entry.date.toJavaLocalDate()
            it[description] = entry.description
            it[referenceType] = entry.referenceType
            it[referenceId] = entry.referenceId
            it[totalDebits] = entry.totalDebits
            it[totalCredits] = entry.totalCredits
            it[isBalanced] = entry.isBalanced
            it[createdBy] = entry.createdBy
            it[createdAt] = now
        }

        // Insert journal entry lines
        val savedLines = entry.lines.map { line ->
            val lineId = JournalEntryLines.insertAndGetId {
                it[JournalEntryLines.journalEntryId] = journalEntryId
                it[accountId] = line.accountId
                it[entryType] = line.entryType
                it[amount] = line.amount
                it[JournalEntryLines.description] = line.description
            }

            // Post to general ledger
            GeneralLedger.insert {
                it[accountId] = line.accountId
                it[GeneralLedger.journalEntryId] = journalEntryId
                it[date] = entry.date.toJavaLocalDate()
                it[entryType] = line.entryType
                it[amount] = line.amount
                it[description] = entry.description + (line.description?.let { desc -> " - $desc" } ?: "")
                it[referenceType] = entry.referenceType
                it[referenceId] = entry.referenceId
                it[createdAt] = now
            }

            line.copy(id = lineId.value, journalEntryId = journalEntryId.value)
        }

        return entry.copy(id = journalEntryId.value, lines = savedLines, createdAt = kotlinx.datetime.Instant.fromEpochSeconds(now.epochSecond))
    }

    /**
     * Get all accounts by code for quick lookup
     */
    private fun getAccountsByCode(): Map<String, Int> {
        return Accounts.selectAll().associate { it[Accounts.code] to it[Accounts.id].value }
    }

    /**
     * Get account balance for a specific account
     */
    fun getAccountBalance(accountId: Int): AccountBalance {
        return transaction {
            val account = Accounts.select { Accounts.id eq accountId }.single()
            val ledgerEntries = GeneralLedger.select { GeneralLedger.accountId eq accountId }

            val debitTotal = ledgerEntries
                .filter { it[GeneralLedger.entryType] == EntryType.DEBIT }
                .sumOf { it[GeneralLedger.amount] }

            val creditTotal = ledgerEntries
                .filter { it[GeneralLedger.entryType] == EntryType.CREDIT }
                .sumOf { it[GeneralLedger.amount] }

            AccountBalance(
                accountId = accountId,
                accountCode = account[Accounts.code],
                accountName = account[Accounts.name],
                accountType = account[Accounts.type],
                debitTotal = debitTotal,
                creditTotal = creditTotal,
                balance = debitTotal - creditTotal
            )
        }
    }

    /**
     * Get trial balance (all account balances)
     */
    fun getTrialBalance(asOfDate: LocalDate): TrialBalance {
        return transaction {
            val accounts = Accounts.select { Accounts.isActive eq true }.map { it.toAccount() }

            val balances = accounts.map { account ->
                val ledgerEntries = GeneralLedger.select {
                    (GeneralLedger.accountId eq account.id!!) and
                    (GeneralLedger.date lessEq asOfDate.toJavaLocalDate())
                }

                val debitTotal = ledgerEntries
                    .filter { it[GeneralLedger.entryType] == EntryType.DEBIT }
                    .sumOf { it[GeneralLedger.amount] }

                val creditTotal = ledgerEntries
                    .filter { it[GeneralLedger.entryType] == EntryType.CREDIT }
                    .sumOf { it[GeneralLedger.amount] }

                AccountBalance(
                    accountId = account.id!!,
                    accountCode = account.code,
                    accountName = account.name,
                    accountType = account.type,
                    debitTotal = debitTotal,
                    creditTotal = creditTotal,
                    balance = debitTotal - creditTotal
                )
            }.filter { it.debitTotal != 0.0 || it.creditTotal != 0.0 } // Only include accounts with activity

            val totalDebits = balances.sumOf { it.debitTotal }
            val totalCredits = balances.sumOf { it.creditTotal }

            TrialBalance(
                asOfDate = asOfDate,
                accounts = balances,
                totalDebits = totalDebits,
                totalCredits = totalCredits,
                isBalanced = (totalDebits - totalCredits) < 0.01
            )
        }
    }

    /**
     * Get all journal entries
     */
    fun getAllJournalEntries(): List<JournalEntry> {
        return transaction {
            JournalEntries.selectAll().map { row ->
                val entryId = row[JournalEntries.id].value
                val lines = JournalEntryLines
                    .select { JournalEntryLines.journalEntryId eq entryId }
                    .map { it.toJournalEntryLine() }
                row.toJournalEntry(lines)
            }
        }
    }

    /**
     * Get journal entries for a specific reference
     */
    fun getJournalEntriesForReference(referenceType: String, referenceId: Int): List<JournalEntry> {
        return transaction {
            JournalEntries.select {
                (JournalEntries.referenceType eq referenceType) and
                (JournalEntries.referenceId eq referenceId)
            }.map { row ->
                val entryId = row[JournalEntries.id].value
                val lines = JournalEntryLines
                    .select { JournalEntryLines.journalEntryId eq entryId }
                    .map { it.toJournalEntryLine() }
                row.toJournalEntry(lines)
            }
        }
    }
}
