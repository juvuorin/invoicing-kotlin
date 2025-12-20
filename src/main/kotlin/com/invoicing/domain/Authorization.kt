package com.invoicing.domain

import kotlinx.serialization.Serializable

/**
 * User roles with different permission levels
 */
@Serializable
enum class UserRole {
    ADMIN,              // Full access to all operations
    APPROVER,           // Can approve/reject purchase invoices
    ACCOUNTING_CLERK,   // Can process invoices but not approve
    SALES_MANAGER,      // Can manage sales invoices
    VIEWER              // Read-only access
}

/**
 * User representation
 */
@Serializable
data class User(
    val id: String,
    val name: String,
    val role: UserRole
)

/**
 * Authorization errors
 */
sealed class AuthorizationError {
    data class InsufficientPermissions(val message: String) : AuthorizationError()
    data class InvalidTransition(val message: String) : AuthorizationError()
}

/**
 * Check if a user can perform a purchase invoice status transition
 */
fun canTransitionPurchaseInvoice(
    user: User,
    currentStatus: PurchaseInvoiceStatus,
    targetStatus: PurchaseInvoiceStatus
): Result<Unit> {
    return when (user.role) {
        UserRole.ADMIN -> Result.success(Unit) // Admins can do anything

        UserRole.APPROVER -> when (currentStatus to targetStatus) {
            // Approvers can approve or reject invoices in approval
            PurchaseInvoiceStatus.IN_APPROVAL to PurchaseInvoiceStatus.APPROVED,
            PurchaseInvoiceStatus.IN_APPROVAL to PurchaseInvoiceStatus.REJECTED,
            // Approvers can also reject approved invoices (exceptional case)
            PurchaseInvoiceStatus.APPROVED to PurchaseInvoiceStatus.REJECTED,
            // Approvers can mark approved invoices as paid
            PurchaseInvoiceStatus.APPROVED to PurchaseInvoiceStatus.PAID ->
                Result.success(Unit)
            else -> Result.failure(
                AuthorizationException(
                    "Approvers can only approve/reject invoices in approval status or mark approved invoices as paid. User: ${user.name}"
                )
            )
        }

        UserRole.ACCOUNTING_CLERK -> when (currentStatus to targetStatus) {
            // Accounting clerks can process received invoices
            PurchaseInvoiceStatus.RECEIVED to PurchaseInvoiceStatus.UNFINISHED,
            PurchaseInvoiceStatus.RECEIVED to PurchaseInvoiceStatus.REJECTED,
            // They can submit for approval
            PurchaseInvoiceStatus.UNFINISHED to PurchaseInvoiceStatus.IN_APPROVAL,
            // They can return to received
            PurchaseInvoiceStatus.UNFINISHED to PurchaseInvoiceStatus.RECEIVED,
            // They can reject unfinished invoices
            PurchaseInvoiceStatus.UNFINISHED to PurchaseInvoiceStatus.REJECTED,
            // They can process corrections from approval
            PurchaseInvoiceStatus.IN_APPROVAL to PurchaseInvoiceStatus.UNFINISHED ->
                Result.success(Unit)
            else -> Result.failure(
                AuthorizationException(
                    "Accounting clerks can only process and submit invoices, not approve or mark as paid. User: ${user.name}"
                )
            )
        }

        UserRole.SALES_MANAGER -> Result.failure(
            AuthorizationException(
                "Sales managers cannot modify purchase invoices. User: ${user.name}"
            )
        )

        UserRole.VIEWER -> Result.failure(
            AuthorizationException(
                "Viewers have read-only access. User: ${user.name}"
            )
        )
    }
}

/**
 * Check if a user can perform a sales invoice status transition
 */
fun canTransitionSalesInvoice(
    user: User,
    currentStatus: SalesInvoiceStatus,
    targetStatus: SalesInvoiceStatus
): Result<Unit> {
    return when (user.role) {
        UserRole.ADMIN -> Result.success(Unit) // Admins can do anything

        UserRole.SALES_MANAGER -> Result.success(Unit) // Sales managers have full control over sales invoices

        UserRole.ACCOUNTING_CLERK -> when (currentStatus to targetStatus) {
            // Accounting clerks can mark sales invoices as paid
            SalesInvoiceStatus.SENT to SalesInvoiceStatus.PAID,
            SalesInvoiceStatus.OPEN to SalesInvoiceStatus.PAID,
            // They can process refunds
            SalesInvoiceStatus.PAID to SalesInvoiceStatus.CANCELLED ->
                Result.success(Unit)
            else -> Result.failure(
                AuthorizationException(
                    "Accounting clerks can only mark sales invoices as paid or process refunds. User: ${user.name}"
                )
            )
        }

        UserRole.APPROVER -> Result.failure(
            AuthorizationException(
                "Approvers cannot modify sales invoices. User: ${user.name}"
            )
        )

        UserRole.VIEWER -> Result.failure(
            AuthorizationException(
                "Viewers have read-only access. User: ${user.name}"
            )
        )
    }
}

class AuthorizationException(message: String) : Exception(message)
