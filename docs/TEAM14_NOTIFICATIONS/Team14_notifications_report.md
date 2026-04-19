# Object Oriented Analysis and Design
## Food Delivery Application — Notifications Module
### Synopsis

---

## 1. Module Overview

The Notifications Module is responsible for sending alerts to users about important events related to their orders and payments in the Food Delivery Application. It ensures users are informed about the current status of their transactions and deliveries.

The module uses an abstract notification channel so that messages can be delivered through different mechanisms such as console output, mock services, or email stubs.

---

## 2. Functional Requirements

The module performs the following functions:

- Send a notification when an order is confirmed.
- Send a notification when a payment fails.
- Send a notification when the order is out for delivery.
- Send a notification when the order is delivered.
- Support a notification channel abstraction that allows notifications to be delivered through different channels (console, mock system, email stub).
- Handle delivery failures gracefully without affecting the main application flow.

---

## 3. Inputs

The Notifications Module receives event triggers from other system components such as:

| Event | Source Module |
|---|---|
| Order Confirmation Event | Order Module |
| Payment Failure Event | Payment Module |
| Order Status Update (Out for Delivery) | Tracking / Order Module |
| Order Delivery Completion Event | Tracking / Order Module |

These events act as triggers to generate notifications.

---

## 4. Processing

When an event occurs, the module:

1. Detects the triggered event from the respective module.
2. Generates a notification message corresponding to the event.
3. Routes the message through the notification channel abstraction.
4. Attempts to deliver the notification using the configured channel.
5. Handles any delivery failures without interrupting the core system workflow.

---

## 5. Outputs

The module produces notifications such as:

| Event | Notification Message |
|---|---|
| Order Confirmed | "Your order has been confirmed." |
| Payment Failed | "Payment failed. Please try again." |
| Out for Delivery | "Your order is out for delivery." |
| Order Delivered | "Your order has been delivered." |

These notifications may appear through:

- **Console messages** — printed to standard output via `ConsoleNotificationChannel`
- **Mock notification system** — captured in memory via `MockNotificationChannel` (used in tests and as an email/SMS stub)
- **Email stub** — placeholder for future email integration, extensible via the `NotificationChannel` interface

---

## 6. Expected Outcome

- Users receive timely notifications about important order events.
- The system remains stable even if notification delivery fails.
- The notification system remains extensible, allowing new channels to be added in the future.

---
 

## 8. Key Design Decisions

### Channel Abstraction (`NotificationChannel` interface)
The `NotificationChannel` interface decouples message delivery from message generation. Any new channel (SMS, push notification, email) can be added by implementing a single method — `deliver(userId, message)` — without touching the service layer.

### Graceful Failure Handling (`safeDeliver`)
All delivery attempts are wrapped in a `try-catch` inside `safeDeliver()`. A failing or throwing channel never propagates an exception to `OrderService` or `PaymentService`, keeping the core application flow unaffected.

### Backward Compatibility (`notifyUser`)
The legacy `notifyUser(userId, message)` method on `NotificationService` is preserved so existing callers (`DefaultOrderService`) require zero changes. The new structured `notify(userId, orderId, NotificationEvent)` method coexists alongside it.

### Constructor Injection
`ConsoleNotificationService` supports both a no-arg constructor (default `ConsoleNotificationChannel`) and a channel-injecting constructor, enabling easy testing and runtime channel swapping without a DI framework.

---

## 9. Test Coverage Summary

| Test Class | Tests | Coverage Area |
|---|---|---|
| `DefaultNotificationServiceTest` | 13 | All 4 events, channel abstraction, failure handling, backward compat |
| `DefaultOrderServiceTest` | 2 | Order confirm + payment fail integration |
| `MockPaymentServiceTest` | 2 | Payment approval + decline |
| **Total** | **17** | **0 failures, 0 errors** |