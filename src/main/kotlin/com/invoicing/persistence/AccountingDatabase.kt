package com.invoicing.persistence

import com.invoicing.domain.*
import kotlinx.datetime.Instant
import kotlinx.datetime.toKotlinLocalDate
import org.jetbrains.exposed.dao.id.IntIdTable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.javatime.date
import org.jetbrains.exposed.sql.javatime.timestamp
import java.time.ZoneOffset

/**
 * Chart of Accounts table
 */
object Accounts : IntIdTable("accounts") {
    val code = varchar("code", 20).uniqueIndex()
    val name = varchar("name", 255)
    val type = enumerationByName<AccountType>("type", 50)
    val description = text("description").nullable()
    val isActive = bool("is_active").default(true)
    val createdAt = timestamp("created_at")
}

/**
 * Journal Entries table (header)
 */
object JournalEntries : IntIdTable("journal_entries") {
    val transactionType = enumerationByName<TransactionType>("transaction_type", 50)
    val date = date("date")
    val description = text("description")
    val referenceType = varchar("reference_type", 50).nullable()
    val referenceId = integer("reference_id").nullable()
    val totalDebits = double("total_debits")
    val totalCredits = double("total_credits")
    val isBalanced = bool("is_balanced")
    val createdBy = varchar("created_by", 255).nullable()
    val createdAt = timestamp("created_at")
}

/**
 * Journal Entry Lines table (details)
 */
object JournalEntryLines : IntIdTable("journal_entry_lines") {
    val journalEntryId = reference("journal_entry_id", JournalEntries)
    val accountId = reference("account_id", Accounts)
    val entryType = enumerationByName<EntryType>("entry_type", 10)
    val amount = double("amount")
    val description = text("description").nullable()
}

/**
 * General Ledger table (posted entries)
 */
object GeneralLedger : IntIdTable("general_ledger") {
    val accountId = reference("account_id", Accounts)
    val journalEntryId = reference("journal_entry_id", JournalEntries)
    val date = date("date")
    val entryType = enumerationByName<EntryType>("entry_type", 10)
    val amount = double("amount")
    val description = text("description")
    val referenceType = varchar("reference_type", 50).nullable()
    val referenceId = integer("reference_id").nullable()
    val createdAt = timestamp("created_at")
}

/**
 * Helper functions to convert between domain and database types
 */

fun ResultRow.toAccount(): Account {
    return Account(
        id = this[Accounts.id].value,
        code = this[Accounts.code],
        name = this[Accounts.name],
        type = this[Accounts.type],
        description = this[Accounts.description],
        isActive = this[Accounts.isActive],
        createdAt = Instant.fromEpochSeconds(this[Accounts.createdAt].epochSecond)
    )
}

fun ResultRow.toJournalEntryLine(): JournalEntryLine {
    val accountIdValue = this[JournalEntryLines.accountId].value
    val account = Accounts.select { Accounts.id eq accountIdValue }.single()

    return JournalEntryLine(
        id = this[JournalEntryLines.id].value,
        journalEntryId = this[JournalEntryLines.journalEntryId].value,
        accountId = accountIdValue,
        accountCode = account[Accounts.code],
        accountName = account[Accounts.name],
        entryType = this[JournalEntryLines.entryType],
        amount = this[JournalEntryLines.amount],
        description = this[JournalEntryLines.description]
    )
}

fun ResultRow.toJournalEntry(lines: List<JournalEntryLine>): JournalEntry {
    return JournalEntry(
        id = this[JournalEntries.id].value,
        transactionType = this[JournalEntries.transactionType],
        date = this[JournalEntries.date].toKotlinLocalDate(),
        description = this[JournalEntries.description],
        referenceType = this[JournalEntries.referenceType],
        referenceId = this[JournalEntries.referenceId],
        lines = lines,
        totalDebits = this[JournalEntries.totalDebits],
        totalCredits = this[JournalEntries.totalCredits],
        isBalanced = this[JournalEntries.isBalanced],
        createdBy = this[JournalEntries.createdBy],
        createdAt = Instant.fromEpochSeconds(this[JournalEntries.createdAt].epochSecond)
    )
}

fun ResultRow.toLedgerEntry(): LedgerEntry {
    val accountIdValue = this[GeneralLedger.accountId].value
    val account = Accounts.select { Accounts.id eq accountIdValue }.single()

    return LedgerEntry(
        id = this[GeneralLedger.id].value,
        accountId = accountIdValue,
        accountCode = account[Accounts.code],
        accountName = account[Accounts.name],
        journalEntryId = this[GeneralLedger.journalEntryId].value,
        date = this[GeneralLedger.date].toKotlinLocalDate(),
        entryType = this[GeneralLedger.entryType],
        amount = this[GeneralLedger.amount],
        description = this[GeneralLedger.description],
        referenceType = this[GeneralLedger.referenceType],
        referenceId = this[GeneralLedger.referenceId],
        createdAt = Instant.fromEpochSeconds(this[GeneralLedger.createdAt].epochSecond)
    )
}

/**
 * Initialize accounting tables
 */
fun initAccountingDatabase(database: Database) {
    org.jetbrains.exposed.sql.transactions.transaction(database) {
        SchemaUtils.create(
            Accounts,
            JournalEntries,
            JournalEntryLines,
            GeneralLedger
        )

        // Create standard chart of accounts if empty
        if (Accounts.selectAll().empty()) {
            insertStandardChartOfAccounts()
        }
    }
}

/**
 * Insert standard chart of accounts
 */
private fun insertStandardChartOfAccounts() {
    val now = java.time.Instant.now()

    listOf(
        // Assets
        Triple(StandardAccounts.CASH, "Cash", AccountType.ASSET),
        Triple(StandardAccounts.BANK, "Bank Account", AccountType.ASSET),
        Triple(StandardAccounts.ACCOUNTS_RECEIVABLE, "Accounts Receivable", AccountType.ASSET),

        // Liabilities
        Triple(StandardAccounts.ACCOUNTS_PAYABLE, "Accounts Payable", AccountType.LIABILITY),
        Triple(StandardAccounts.VAT_PAYABLE, "VAT Payable", AccountType.LIABILITY),
        Triple(StandardAccounts.VAT_RECEIVABLE, "VAT Receivable", AccountType.ASSET),

        // Equity
        Triple(StandardAccounts.RETAINED_EARNINGS, "Retained Earnings", AccountType.EQUITY),

        // Revenue
        Triple(StandardAccounts.SALES_REVENUE, "Sales Revenue", AccountType.REVENUE),

        // Expenses
        Triple(StandardAccounts.PURCHASES, "Purchases", AccountType.EXPENSE),
        Triple(StandardAccounts.COST_OF_GOODS_SOLD, "Cost of Goods Sold", AccountType.EXPENSE)
    ).forEach { (code, name, type) ->
        Accounts.insert {
            it[Accounts.code] = code
            it[Accounts.name] = name
            it[Accounts.type] = type
            it[isActive] = true
            it[createdAt] = now
        }
    }
}
