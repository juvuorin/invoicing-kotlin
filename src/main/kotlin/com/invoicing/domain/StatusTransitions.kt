package com.invoicing.domain

/**
 * Result of a status transition validation
 */
sealed class TransitionResult {
    data class Allowed(val reason: String) : TransitionResult()
    data class Denied(val reason: String) : TransitionResult()
}

/**
 * Type-safe purchase invoice status transition validation
 * Purchase invoice state machine: Received -> Unfinished -> InApproval -> Approved/Rejected -> Paid
 */
fun validatePurchaseTransition(
    from: PurchaseInvoiceStatus,
    to: PurchaseInvoiceStatus
): TransitionResult {
    // Check terminal states first
    if (from == PurchaseInvoiceStatus.PAID && to != PurchaseInvoiceStatus.PAID) {
        return TransitionResult.Denied("Cannot transition from paid status")
    }
    if (from == PurchaseInvoiceStatus.REJECTED && to != PurchaseInvoiceStatus.REJECTED) {
        return TransitionResult.Denied("Cannot transition from rejected status")
    }

    return when (from to to) {
        // Received transitions
        PurchaseInvoiceStatus.RECEIVED to PurchaseInvoiceStatus.RECEIVED ->
            TransitionResult.Allowed("Status unchanged")
        PurchaseInvoiceStatus.RECEIVED to PurchaseInvoiceStatus.UNFINISHED ->
            TransitionResult.Allowed("Purchase invoice processing started")
        PurchaseInvoiceStatus.RECEIVED to PurchaseInvoiceStatus.REJECTED ->
            TransitionResult.Allowed("Purchase invoice rejected upon receipt")

        // Unfinished transitions
        PurchaseInvoiceStatus.UNFINISHED to PurchaseInvoiceStatus.UNFINISHED ->
            TransitionResult.Allowed("Status unchanged")
        PurchaseInvoiceStatus.UNFINISHED to PurchaseInvoiceStatus.IN_APPROVAL ->
            TransitionResult.Allowed("Purchase invoice submitted for approval")
        PurchaseInvoiceStatus.UNFINISHED to PurchaseInvoiceStatus.RECEIVED ->
            TransitionResult.Allowed("Purchase invoice returned to received status")
        PurchaseInvoiceStatus.UNFINISHED to PurchaseInvoiceStatus.REJECTED ->
            TransitionResult.Allowed("Unfinished purchase invoice rejected")

        // InApproval transitions
        PurchaseInvoiceStatus.IN_APPROVAL to PurchaseInvoiceStatus.IN_APPROVAL ->
            TransitionResult.Allowed("Status unchanged")
        PurchaseInvoiceStatus.IN_APPROVAL to PurchaseInvoiceStatus.APPROVED ->
            TransitionResult.Allowed("Purchase invoice approved")
        PurchaseInvoiceStatus.IN_APPROVAL to PurchaseInvoiceStatus.REJECTED ->
            TransitionResult.Allowed("Purchase invoice rejected during approval")
        PurchaseInvoiceStatus.IN_APPROVAL to PurchaseInvoiceStatus.UNFINISHED ->
            TransitionResult.Allowed("Purchase invoice returned to unfinished for corrections")

        // Approved transitions
        PurchaseInvoiceStatus.APPROVED to PurchaseInvoiceStatus.APPROVED ->
            TransitionResult.Allowed("Status unchanged")
        PurchaseInvoiceStatus.APPROVED to PurchaseInvoiceStatus.PAID ->
            TransitionResult.Allowed("Purchase invoice marked as paid")
        PurchaseInvoiceStatus.APPROVED to PurchaseInvoiceStatus.REJECTED ->
            TransitionResult.Allowed("Approved purchase invoice rejected (exceptional case)")

        // Paid transitions (terminal state)
        PurchaseInvoiceStatus.PAID to PurchaseInvoiceStatus.PAID ->
            TransitionResult.Allowed("Status unchanged")

        // Rejected transitions (terminal state)
        PurchaseInvoiceStatus.REJECTED to PurchaseInvoiceStatus.REJECTED ->
            TransitionResult.Allowed("Status unchanged")

        // Invalid transitions
        else -> TransitionResult.Denied("Invalid purchase invoice status transition")
    }
}

/**
 * Type-safe sales invoice status transition validation
 * Sales invoice state machine: Draft -> Sent -> Open -> Paid/Cancelled
 */
fun validateSalesTransition(
    from: SalesInvoiceStatus,
    to: SalesInvoiceStatus
): TransitionResult {
    // Check terminal state
    if (from == SalesInvoiceStatus.CANCELLED && to != SalesInvoiceStatus.CANCELLED) {
        return TransitionResult.Denied("Cannot transition from cancelled status")
    }

    return when (from to to) {
        // Draft transitions
        SalesInvoiceStatus.DRAFT to SalesInvoiceStatus.DRAFT ->
            TransitionResult.Allowed("Status unchanged")
        SalesInvoiceStatus.DRAFT to SalesInvoiceStatus.SENT ->
            TransitionResult.Allowed("Sales invoice sent to customer")
        SalesInvoiceStatus.DRAFT to SalesInvoiceStatus.CANCELLED ->
            TransitionResult.Allowed("Draft sales invoice cancelled")

        // Sent transitions
        SalesInvoiceStatus.SENT to SalesInvoiceStatus.SENT ->
            TransitionResult.Allowed("Status unchanged")
        SalesInvoiceStatus.SENT to SalesInvoiceStatus.OPEN ->
            TransitionResult.Allowed("Sales invoice marked as open (awaiting payment)")
        SalesInvoiceStatus.SENT to SalesInvoiceStatus.PAID ->
            TransitionResult.Allowed("Sales invoice paid immediately")
        SalesInvoiceStatus.SENT to SalesInvoiceStatus.DRAFT ->
            TransitionResult.Allowed("Sales invoice returned to draft for corrections")
        SalesInvoiceStatus.SENT to SalesInvoiceStatus.CANCELLED ->
            TransitionResult.Allowed("Sent sales invoice cancelled")

        // Open transitions
        SalesInvoiceStatus.OPEN to SalesInvoiceStatus.OPEN ->
            TransitionResult.Allowed("Status unchanged")
        SalesInvoiceStatus.OPEN to SalesInvoiceStatus.PAID ->
            TransitionResult.Allowed("Open invoice marked as paid")
        SalesInvoiceStatus.OPEN to SalesInvoiceStatus.CANCELLED ->
            TransitionResult.Allowed("Open invoice cancelled")

        // Paid transitions
        SalesInvoiceStatus.PAID to SalesInvoiceStatus.PAID ->
            TransitionResult.Allowed("Status unchanged")
        SalesInvoiceStatus.PAID to SalesInvoiceStatus.CANCELLED ->
            TransitionResult.Allowed("Paid invoice cancelled (refund scenario)")

        // Cancelled transitions (terminal state)
        SalesInvoiceStatus.CANCELLED to SalesInvoiceStatus.CANCELLED ->
            TransitionResult.Allowed("Status unchanged")

        // Invalid transitions
        else -> TransitionResult.Denied("Invalid sales invoice status transition")
    }
}

/**
 * Check if a purchase invoice transition is allowed
 */
fun canPurchaseTransitionTo(
    from: PurchaseInvoiceStatus,
    to: PurchaseInvoiceStatus
): Boolean = validatePurchaseTransition(from, to) is TransitionResult.Allowed

/**
 * Check if a sales invoice transition is allowed
 */
fun canSalesTransitionTo(
    from: SalesInvoiceStatus,
    to: SalesInvoiceStatus
): Boolean = validateSalesTransition(from, to) is TransitionResult.Allowed
