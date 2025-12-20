package com.invoicing

import com.invoicing.domain.*
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class StatusTransitionsTest : DescribeSpec({
    describe("Purchase Invoice Status Transitions") {
        describe("Valid transitions from Received") {
            it("allows Received -> Unfinished") {
                val result = validatePurchaseTransition(
                    PurchaseInvoiceStatus.RECEIVED,
                    PurchaseInvoiceStatus.UNFINISHED
                )
                result.shouldBeInstanceOf<TransitionResult.Allowed>()
            }

            it("allows Received -> Rejected") {
                val result = validatePurchaseTransition(
                    PurchaseInvoiceStatus.RECEIVED,
                    PurchaseInvoiceStatus.REJECTED
                )
                result.shouldBeInstanceOf<TransitionResult.Allowed>()
            }

            it("denies Received -> Approved") {
                val result = validatePurchaseTransition(
                    PurchaseInvoiceStatus.RECEIVED,
                    PurchaseInvoiceStatus.APPROVED
                )
                result.shouldBeInstanceOf<TransitionResult.Denied>()
            }
        }

        describe("Valid transitions from Unfinished") {
            it("allows Unfinished -> InApproval") {
                val result = validatePurchaseTransition(
                    PurchaseInvoiceStatus.UNFINISHED,
                    PurchaseInvoiceStatus.IN_APPROVAL
                )
                result.shouldBeInstanceOf<TransitionResult.Allowed>()
            }
        }

        describe("Terminal states") {
            it("denies Paid -> anything except Paid") {
                val result = validatePurchaseTransition(
                    PurchaseInvoiceStatus.PAID,
                    PurchaseInvoiceStatus.APPROVED
                )
                result.shouldBeInstanceOf<TransitionResult.Denied>()
            }

            it("allows Paid -> Paid (idempotent)") {
                val result = validatePurchaseTransition(
                    PurchaseInvoiceStatus.PAID,
                    PurchaseInvoiceStatus.PAID
                )
                result.shouldBeInstanceOf<TransitionResult.Allowed>()
            }
        }
    }

    describe("Sales Invoice Status Transitions") {
        describe("Valid transitions from Draft") {
            it("allows Draft -> Sent") {
                val result = validateSalesTransition(
                    SalesInvoiceStatus.DRAFT,
                    SalesInvoiceStatus.SENT
                )
                result.shouldBeInstanceOf<TransitionResult.Allowed>()
            }

            it("denies Draft -> Open") {
                val result = validateSalesTransition(
                    SalesInvoiceStatus.DRAFT,
                    SalesInvoiceStatus.OPEN
                )
                result.shouldBeInstanceOf<TransitionResult.Denied>()
            }
        }

        describe("Valid transitions from Sent") {
            it("allows Sent -> Open") {
                val result = validateSalesTransition(
                    SalesInvoiceStatus.SENT,
                    SalesInvoiceStatus.OPEN
                )
                result.shouldBeInstanceOf<TransitionResult.Allowed>()
            }
        }
    }

    describe("Authorization") {
        val admin = User("admin", "Admin User", UserRole.ADMIN)
        val approver = User("approver", "Approver User", UserRole.APPROVER)
        val clerk = User("clerk", "Clerk User", UserRole.ACCOUNTING_CLERK)
        val viewer = User("viewer", "Viewer User", UserRole.VIEWER)

        describe("Purchase Invoice Authorization") {
            it("allows admin to do anything") {
                val result = canTransitionPurchaseInvoice(
                    admin,
                    PurchaseInvoiceStatus.RECEIVED,
                    PurchaseInvoiceStatus.PAID
                )
                result.isSuccess shouldBe true
            }

            it("allows approver to approve invoices") {
                val result = canTransitionPurchaseInvoice(
                    approver,
                    PurchaseInvoiceStatus.IN_APPROVAL,
                    PurchaseInvoiceStatus.APPROVED
                )
                result.isSuccess shouldBe true
            }

            it("denies approver from processing invoices") {
                val result = canTransitionPurchaseInvoice(
                    approver,
                    PurchaseInvoiceStatus.RECEIVED,
                    PurchaseInvoiceStatus.UNFINISHED
                )
                result.isFailure shouldBe true
            }

            it("allows clerk to process invoices") {
                val result = canTransitionPurchaseInvoice(
                    clerk,
                    PurchaseInvoiceStatus.RECEIVED,
                    PurchaseInvoiceStatus.UNFINISHED
                )
                result.isSuccess shouldBe true
            }

            it("denies clerk from approving invoices") {
                val result = canTransitionPurchaseInvoice(
                    clerk,
                    PurchaseInvoiceStatus.IN_APPROVAL,
                    PurchaseInvoiceStatus.APPROVED
                )
                result.isFailure shouldBe true
            }

            it("denies viewer from any modifications") {
                val result = canTransitionPurchaseInvoice(
                    viewer,
                    PurchaseInvoiceStatus.RECEIVED,
                    PurchaseInvoiceStatus.UNFINISHED
                )
                result.isFailure shouldBe true
            }
        }
    }
})
