package com.invoicing.domain

import kotlinx.serialization.Serializable
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate

/**
 * Chart of Accounts - Standard account types
 */
@Serializable
enum class AccountType {
    // Assets
    ASSET,
    // Liabilities
    LIABILITY,
    // Equity
    EQUITY,
    // Revenue
    REVENUE,
    // Expenses
    EXPENSE
}

/**
 * Account in the chart of accounts
 */
@Serializable
data class Account(
    val id: Int? = null,
    val code: String,
    val name: String,
    val type: AccountType,
    val description: String? = null,
    val isActive: Boolean = true,
    @Serializable(with = InstantSerializer::class)
    val createdAt: Instant? = null
)

/**
 * Debit or Credit entry type
 */
@Serializable
enum class EntryType {
    DEBIT,
    CREDIT
}

/**
 * Journal entry line (individual debit or credit)
 */
@Serializable
data class JournalEntryLine(
    val id: Int? = null,
    val journalEntryId: Int? = null,
    val accountId: Int,
    val accountCode: String? = null,
    val accountName: String? = null,
    val entryType: EntryType,
    val amount: Double,
    val description: String? = null
)

/**
 * Transaction type for journal entries
 */
@Serializable
enum class TransactionType {
    PURCHASE_INVOICE_CREATED,
    PURCHASE_INVOICE_APPROVED,
    PURCHASE_INVOICE_PAID,
    SALES_INVOICE_CREATED,
    SALES_INVOICE_SENT,
    SALES_INVOICE_PAID,
    MANUAL_ENTRY
}

/**
 * Journal entry (transaction) containing multiple lines
 * Every journal entry must balance (total debits = total credits)
 */
@Serializable
data class JournalEntry(
    val id: Int? = null,
    val transactionType: TransactionType,
    @Serializable(with = LocalDateSerializer::class)
    val date: LocalDate,
    val description: String,
    val referenceType: String? = null, // e.g., "PurchaseInvoice", "SalesInvoice"
    val referenceId: Int? = null, // ID of the related invoice
    val lines: List<JournalEntryLine>,
    val totalDebits: Double,
    val totalCredits: Double,
    val isBalanced: Boolean,
    val createdBy: String? = null,
    @Serializable(with = InstantSerializer::class)
    val createdAt: Instant? = null
)

/**
 * General Ledger entry (posted journal entry lines)
 */
@Serializable
data class LedgerEntry(
    val id: Int? = null,
    val accountId: Int,
    val accountCode: String,
    val accountName: String,
    val journalEntryId: Int,
    @Serializable(with = LocalDateSerializer::class)
    val date: LocalDate,
    val entryType: EntryType,
    val amount: Double,
    val description: String,
    val referenceType: String? = null,
    val referenceId: Int? = null,
    @Serializable(with = InstantSerializer::class)
    val createdAt: Instant
)

/**
 * Account balance summary
 */
@Serializable
data class AccountBalance(
    val accountId: Int,
    val accountCode: String,
    val accountName: String,
    val accountType: AccountType,
    val debitTotal: Double,
    val creditTotal: Double,
    val balance: Double // Positive for debit balance, negative for credit balance
)

/**
 * Trial balance (list of all account balances)
 */
@Serializable
data class TrialBalance(
    @Serializable(with = LocalDateSerializer::class)
    val asOfDate: LocalDate,
    val accounts: List<AccountBalance>,
    val totalDebits: Double,
    val totalCredits: Double,
    val isBalanced: Boolean
)

/**
 * Standard chart of accounts codes
 */
object StandardAccounts {
    // Assets (1000-1999)
    const val ACCOUNTS_RECEIVABLE = "1200"
    const val CASH = "1000"
    const val BANK = "1010"

    // Liabilities (2000-2999)
    const val ACCOUNTS_PAYABLE = "2100"
    const val VAT_PAYABLE = "2200"
    const val VAT_RECEIVABLE = "2210"

    // Equity (3000-3999)
    const val RETAINED_EARNINGS = "3100"

    // Revenue (4000-4999)
    const val SALES_REVENUE = "4000"

    // Expenses (5000-5999)
    const val PURCHASES = "5000"
    const val COST_OF_GOODS_SOLD = "5100"
}

/**
 * Helper function to create a balanced journal entry
 */
fun createJournalEntry(
    transactionType: TransactionType,
    date: LocalDate,
    description: String,
    referenceType: String? = null,
    referenceId: Int? = null,
    lines: List<JournalEntryLine>,
    createdBy: String? = null
): Result<JournalEntry> {
    val totalDebits = lines.filter { it.entryType == EntryType.DEBIT }.sumOf { it.amount }
    val totalCredits = lines.filter { it.entryType == EntryType.CREDIT }.sumOf { it.amount }
    val isBalanced = (totalDebits - totalCredits) < 0.01 // Allow for rounding errors

    if (!isBalanced) {
        return Result.failure(
            IllegalArgumentException("Journal entry is not balanced: debits=$totalDebits, credits=$totalCredits")
        )
    }

    val entry = JournalEntry(
        transactionType = transactionType,
        date = date,
        description = description,
        referenceType = referenceType,
        referenceId = referenceId,
        lines = lines,
        totalDebits = totalDebits,
        totalCredits = totalCredits,
        isBalanced = isBalanced,
        createdBy = createdBy
    )

    return Result.success(entry)
}
