# OOAD Mini Project — Support and Refunds Management System

**Team No:** 17 UNI3

| Name | USN |
|---|---|
| Manohar Narayan B | PES1UG24AM808 |
| Shaik MD Manzar Ali | PES1UG23AM277 |
| Samarth M | PES1UG23AM259 |

---

## 1. Executive Summary

This document presents the design and implementation of the **Support and Refund Management System**, a module responsible for handling customer support requests and processing refund operations efficiently.

The system ensures structured complaint handling, transparent refund processing, and proper validation of requests. It provides a clear workflow from issue submission to resolution while maintaining system consistency and reliability.

The module enforces strict validation rules, ensures accountability in refund approvals, and provides explicit failure handling for invalid or rejected requests. It is designed to integrate seamlessly with user accounts, transaction services, and order management modules.

---

## 2. Requirements

- **Request Validation:** Only valid support or refund requests should be processed.
- **User Authentication:** Requests must be associated with a valid user.
- **Refund Eligibility Check:** Refunds should only be processed for eligible transactions/orders.
- **Failure Handling:** Clear reasons must be provided for rejected requests.
- **Deterministic Processing:** The system must produce consistent results for the same inputs.
- **Integration:** Must work with Order, Payment, and User modules.
- **Compliance:** Must pass unit tests and follow defined service contracts.

---

## 3. Design and Architecture

Package: `edu.classproject.supportrefund`

### 3.1 Components

| Component | Type | Description |
|---|---|---|
| `SupportService` | Interface | Defines the contract for handling customer support requests |
| `RefundService` | Interface | Defines operations related to refund processing |
| `DefaultSupportService` | Implementation | Handles complaint registration, tracking, and resolution |
| `DefaultRefundService` | Implementation | Contains core business logic for validating and processing refunds |
| `SupportRequest` | Class/Record | Represents a customer issue or complaint |
| `RefundRequest` | Class/Record | Represents a refund request with relevant details |

**Dependencies:**
- `UserService` → Validates user identity
- `OrderService` → Verifies order details
- `PaymentService` → Confirms transaction status

### 3.2 Contract Types (DTOs)

**SupportRequest**
- `requestId`
- `userId`
- `issueDescription`
- `status`

**RefundRequest**
- `refundId`
- `orderId`
- `userId`
- `amount`
- `reason`
- `status`

### 3.3 Utilities

- `RequestValidator` — Ensures all required fields are valid before processing.
- `RefundCalculator` — Calculates eligible refund amount based on business rules.
- `StatusManager` — Handles request lifecycle states: Pending, Approved, Rejected, Completed.

---

## 4. Functional Behavior

**Success Cases**
- Valid request → processed successfully
- Refund approved → amount returned

**Failure Cases**
- Invalid user/order → request rejected
- Refund not eligible → failure reason returned

| Feature | Description |
|---|---|
| `createSupportRequest` | Registers a new customer issue |
| `resolveSupportRequest` | Marks issue as resolved |
| `requestRefund` | Initiates a refund request |
| `processRefund` | Validates and processes refund |

---

## 5. Test and Demo Plan

### 5.1 Unit Tests

- **Support Request Creation:** Verify valid request is stored correctly.
- **Refund Success:** Ensure refund is processed for eligible orders.
- **Refund Failure:** Verify rejection when conditions are not met.
- **Validation Check:** Ensure invalid inputs are handled properly.
- **Edge Case:** Null inputs or invalid IDs should return failure.

### 5.2 Demo Scenario

1. Create a user account
2. Place an order
3. Raise a support request
4. Submit a refund request
5. System validates eligibility
6. If valid → refund processed
7. If invalid → failure message displayed

---

## 6. Validation Rules

| Field | Validation Requirement |
|---|---|
| User ID | Must be non-null and exist in the system |
| Order ID | Must be valid and linked to the user |
| Refund Amount | Must be positive and within allowed limit |
| Issue Description | Must not be empty |
| Request Status | Must follow valid lifecycle states |
| Refund Eligibility | Only completed/valid orders are eligible |
| Failure Condition | If invalid → return reason like "Refund not eligible" |
