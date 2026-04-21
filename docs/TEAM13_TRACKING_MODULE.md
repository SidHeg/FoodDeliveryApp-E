# 🚚 Live Tracking Timeline — Module Synopsis
### FoodDeliveryApp · Team 13 · `edu.classproject.tracking`

> **Object Oriented Analysis and Design — Mini-Project**  
> Dependencies: `order` module · `dispatch` module

---

## Table of Contents
1. [Introduction](#1-introduction)
2. [What the Module Does](#2-what-the-module-does)
3. [Why the Module is Needed](#3-why-the-module-is-needed)
4. [User Requirements](#4-user-requirements)
5. [Working of the Module](#5-working-of-the-module)
6. [System Design Overview](#6-system-design-overview)
7. [Syllabus Concepts Covered](#7-syllabus-concepts-covered)
8. [Assumptions and Constraints](#8-assumptions-and-constraints)
9. [Running the Module](#9-running-the-module)
10. [Conclusion](#10-conclusion)

---

## 1. Introduction

### 1.1 Overview of the FoodDeliveryApp System

FoodDeliveryApp is a modular, object-oriented Java application that simulates the end-to-end workflow of a food delivery platform. It covers user registration, restaurant management, menu browsing, cart management, checkout, payment processing, order orchestration, delivery logistics, and post-order support. The application is designed to mirror real-world operations while serving as a practical exercise in sound software engineering principles.

### 1.2 Role of Modular Architecture

The system is structured as **17 independently owned modules**, each responsible for a distinct bounded context. Modules interact exclusively through well-defined public interfaces, enabling parallel development, independent testing, and future scalability. The dependency graph is one-directional — modules depend only on abstractions, never on the concrete implementations of other teams.

### 1.3 Position of the Tracking Module

The Live Tracking Timeline module occupies the **observability layer** of the system. Positioned downstream of both the Order Orchestration module (Team 9) and the Dispatch Assignment module (Team 12), it ingests lifecycle events from these upstream modules and maintains a chronologically ordered timeline for each order. It serves as the authoritative source for order progress visibility, feeding both the Notifications module (Team 14) and the Analytics module (Team 17).

---

## 2. What the Module Does

The Live Tracking Timeline module records, stores, and exposes the sequence of significant events that occur during the lifecycle of a food delivery order.

| Functionality | Description |
|---|---|
| **Event Recording** | Accepts and persists milestone events with type, message, timestamp, and actor. |
| **Chronological Ordering** | Maintains events in ascending timestamp order. |
| **Milestone Coverage** | Supports 7 milestones across the order lifecycle (see below). |
| **Timeline Querying** | Returns the full ordered event history for any order ID. |
| **Graceful Unknown-Order Handling** | Returns an empty list (not an error) for unknown orders. |
| **Immutable Event Records** | Events are write-once; no modification after recording. |
| **Observer Notifications** | Notifies registered listeners (notifications, analytics) after each event. |

### Supported Milestones

```
ORDER_PLACED → ORDER_CONFIRMED → ORDER_PREPARED → OUT_FOR_DELIVERY → DELIVERED
                                       ↓
                                  CANCELLED → REFUND_INITIATED
```

---

## 3. Why the Module is Needed

### 3.1 Real-Time Tracking Expectation

In modern food delivery platforms, order tracking is not merely a convenience — it is a core user expectation. Without a dedicated tracking mechanism, the application is opaque to end users and incapable of supporting meaningful status communication.

### 3.2 User Experience Benefits
- Reduces anxiety by providing milestone-based progress updates.
- Enables front-end interfaces to display structured progress rather than raw status codes.
- Provides an accurate delivery history for post-delivery verification or disputes.
- Acts as an event source for the Notifications module (Team 14), which dispatches alerts at key milestones.

### 3.3 Operational and Coordination Benefits
- Gives restaurant operators and delivery partners a shared view of order progression.
- Provides the Analytics module (Team 17) with structured event data for performance metrics.
- Creates an auditable event log supporting Support & Refunds (Team 16) during disputes.
- Decouples status visibility from the order state machine — tracking can evolve independently.

---

## 4. User Requirements

### 4.1 Functional Requirements

- **FR-01** — Record a milestone event against an order with type, message, timestamp, and actor ID.
- **FR-02** — Support at least 5 canonical milestones: `ORDER_PLACED`, `ORDER_CONFIRMED`, `ORDER_PREPARED`, `OUT_FOR_DELIVERY`, `DELIVERED`.
- **FR-03** — Retrieve the complete timeline for a given order ID in ascending chronological order.
- **FR-04** — Return an empty list (not null or exception) for unknown order IDs.
- **FR-05** — Enforce state-machine transition rules; reject illegal milestone jumps.
- **FR-06** — Accept events from both the order module and the dispatch module.
- **FR-07** — Expose `TrackingService` interface with at minimum `recordEvent` and `getTimeline` methods.

### 4.2 Non-Functional Requirements

- **NFR-01** — Use an in-memory repository for event storage, accessible only through a defined interface.
- **NFR-02** — All public-facing types (interfaces, enums, value objects) must be documented.
- **NFR-03** — No circular dependencies; depend only on interfaces of upstream modules.
- **NFR-04** — All 15 unit tests pass with `mvn test`.
- **NFR-05** — Insertion into the timeline must be efficient (O(n log n) sort at retrieval; O(1) amortised insertion).

### 4.3 Edge Cases

- Querying a non-existent order ID → empty, non-null list.
- Recording a null or missing timestamp → `NullPointerException` with a clear message.
- Illegal state transition (e.g., `PLACED → DELIVERED`) → `InvalidMilestoneTransitionException`.
- Recording an event after `DELIVERED` or `CANCELLED` → exception.
- Out-of-order event submission → timeline is still sorted correctly at retrieval.

---

## 5. Working of the Module

### 5.1 Step-by-Step Flow

```
1. ORDER PLACED
   └─ Order module calls TrackingService.recordEvent(orderId, ORDER_PLACED, ...)
      └─ State machine validates: first event must be ORDER_PLACED ✓
         └─ TimelineEvent built via Builder → saved to InMemoryRepository
            └─ Observers notified (Console, Analytics)

2. ORDER CONFIRMED / PREPARED
   └─ Order module records ORDER_CONFIRMED, then ORDER_PREPARED
      └─ Each validated against current last milestone in timeline

3. DISPATCH PICKS UP
   └─ DispatchToTrackingAdapter translates DispatchEvent("PICKED_UP")
      → TrackingService.recordEvent(orderId, OUT_FOR_DELIVERY, ...)

4. DELIVERED
   └─ Dispatch module records DELIVERED → terminal state reached

5. QUERY TIMELINE
   └─ Any consumer calls TrackingService.getTimeline(orderId)
      └─ Returns immutable, sorted List<TimelineEvent>
```

### 5.2 Interaction with Other Modules

| Module | Team | Interaction |
|---|---|---|
| Order Orchestration | 9 | Calls `recordEvent` for placed/confirmed/prepared/delivered milestones |
| Dispatch Assignment | 12 | Uses `DispatchToTrackingAdapter` to forward pickup/completion events |
| Notifications | 14 | Registers as `TrackingEventObserver` to react to new events |
| Analytics & Reporting | 17 | Reads timelines read-only; uses `AnalyticsObserver` for counts |

---

## 6. System Design Overview

### 6.1 Package Structure

```
edu.classproject.tracking/
├── Main.java                        # Entry point — full interactive demo
├── domain/
│   ├── OrderMilestone.java          # Enum of lifecycle states
│   └── TimelineEvent.java           # Immutable domain entity + Builder
├── service/
│   ├── TrackingService.java         # Public interface (contract)
│   ├── TrackingServiceImpl.java     # Concrete implementation
│   └── InvalidMilestoneTransitionException.java
├── repository/
│   ├── TrackingRepository.java      # Persistence abstraction
│   └── InMemoryTrackingRepository.java  # Singleton in-memory store
├── observer/
│   ├── TrackingEventObserver.java   # Observer interface
│   ├── ConsoleNotificationObserver.java
│   └── AnalyticsObserver.java
├── command/
│   ├── TrackingCommand.java         # Command interface
│   ├── RecordEventCommand.java      # Concrete command (6-arg constructor)
│   └── TrackingCommandInvoker.java  # Invoker with history stack
├── iterator/
│   └── TimelineIterator.java        # Custom filterable iterator
├── adapter/
│   ├── DispatchEvent.java           # Public adaptee — dispatch module's event format
│   └── DispatchToTrackingAdapter.java  # Bridges dispatch → tracking
└── facade/
    └── TrackingFacade.java          # Simplified entry point for consumers
```

### 6.2 Class Diagram (Text Representation)

```
«interface»                        «interface»
TrackingService ◄─────────── TrackingServiceImpl ──────► TrackingRepository
      │                              │    │                      ▲
      │                    observers │    └── validateTransition  │
      │                    List<TrackingEventObserver>     InMemoryTrackingRepository
      │                                                    (Singleton)
      │
      ▼
TrackingFacade (Façade)
      │
      ├── DispatchToTrackingAdapter (Adapter) ── DispatchEvent (public adaptee)
      ├── TimelineIterator (Iterator)
      └── TrackingCommandInvoker → RecordEventCommand (Command)

TimelineEvent (immutable entity)
      └── Builder (inner static class)

OrderMilestone (enum)
      └── canTransitionTo(OrderMilestone) : boolean
```

### 6.3 Data Flow

```
recordEvent(orderId, milestone, message, timestamp, actorId)
    │
    ├─ validateTransition()   ← checks last event in repository
    │
    ├─ TimelineEvent.Builder.build()   ← constructs immutable entity
    │
    ├─ repository.save(event)   ← persists to ConcurrentHashMap<orderId, List<Event>>
    │
    └─ notifyObservers(event)   ← fires ConsoleNotificationObserver, AnalyticsObserver, ...

getTimeline(orderId)
    │
    └─ repository.findByOrderId(orderId)
           └─ returns unmodifiable sorted list, or Collections.emptyList()
```

---

## 7. Syllabus Concepts Covered

### Unit 1 — Advanced OO, Analysis, and Static/Behaviour Models

| Concept | Where Applied |
|---|---|
| **Use Case Modelling** | `TrackingFacade` methods map directly to use cases: `orderPlaced()`, `outForDelivery()`, etc. |
| **UML Class Diagrams** | Full class diagram included above; each class/interface maps to a UML node |
| **OO Relationships** | `TrackingServiceImpl` *implements* `TrackingService`; *depends on* `TrackingRepository`; *composes* a list of `TrackingEventObserver` |
| **UML State Machine** | `OrderMilestone.canTransitionTo()` encodes the state transition table; `validateTransition()` in the service enforces it |
| **Sequence Diagram subject** | The `recordEvent → validateTransition → save → notifyObservers` flow maps to a sequence diagram |
| **Activity / Behaviour Modelling** | The 5-step flow in Section 5.1 models the activity diagram for the tracking use case |

### Unit 2 — OO Programming and Architecture

| Concept | Where Applied |
|---|---|
| **Abstraction** | `TrackingService` and `TrackingRepository` interfaces abstract away implementation details |
| **Encapsulation** | `TimelineEvent` has private final fields; `InMemoryTrackingRepository` hides its internal `Map` |
| **Composition** | `TrackingServiceImpl` composes `TrackingRepository` and `List<TrackingEventObserver>` |
| **Interface and Implementation** | `TrackingService` / `TrackingServiceImpl`, `TrackingRepository` / `InMemoryTrackingRepository` |
| **Constructor Role** | `TrackingServiceImpl(TrackingRepository)` enforces mandatory collaborator injection |
| **Value Type vs Reference Type** | `TimelineEvent` is a reference type but is designed with value semantics (equality by content, immutable) |
| **Method Overloading** | `TrackingService.recordEvent(...)` has a 5-arg version and a 3-arg convenience default method |
| **Inheritance / Single-Rooted Hierarchy** | `InvalidMilestoneTransitionException extends RuntimeException extends Throwable extends Object` |
| **Abstract Class / Interface** | `TrackingService` (interface), `TrackingEventObserver` (interface) |
| **Collections: Map, List, Stack** | `ConcurrentHashMap<String, List<TimelineEvent>>` in repository; `ArrayDeque` as command history stack |
| **MVC Architectural Pattern** | `TrackingFacade` acts as Controller; `TrackingServiceImpl` is the Model; `ConsoleNotificationObserver` is the View |

### Unit 3 — Design Principles

| Principle / Pattern | Where Applied |
|---|---|
| **GRASP — Information Expert** | `TrackingServiceImpl` owns timeline operations because it has access to the repository |
| **GRASP — Low Coupling** | Service depends on interfaces only; facade is the sole public surface for other teams |
| **GRASP — High Cohesion** | Each class has a single, focused responsibility |
| **GRASP — Controller** | `TrackingFacade` acts as the GRASP Controller for the tracking use case |
| **GRASP — Protected Variations** | `InvalidMilestoneTransitionException` encapsulates the variation point of invalid transitions |
| **SOLID — Single Responsibility** | `TimelineEvent` = data only; `InMemoryTrackingRepository` = storage only; `TrackingServiceImpl` = coordination only |
| **SOLID — Open-Closed** | New milestones added to the enum; new observers or repository adapters added without changing existing code |
| **SOLID — Liskov Substitution** | `InMemoryTrackingRepository` is a full substitution for `TrackingRepository` |
| **SOLID — Interface Segregation** | `TrackingService` and `TrackingRepository` are narrow, focused interfaces |
| **SOLID — Dependency Inversion** | `TrackingServiceImpl` depends on `TrackingRepository` interface; wiring done in `TrackingFacade` |
| **Builder Pattern (Creational)** | `TimelineEvent.Builder` — fluent, safe construction of immutable entity |
| **Singleton Pattern (Creational)** | `InMemoryTrackingRepository.getInstance()` — shared in-memory store |
| **Factory Method (Creational)** | `TrackingFacade.create()` — named factory that assembles and wires all collaborators |

### Unit 4 — Design Patterns and Anti-Patterns

| Pattern | Where Applied |
|---|---|
| **Observer (Behavioural)** | `TrackingEventObserver` interface; `ConsoleNotificationObserver` and `AnalyticsObserver` as concrete observers; `TrackingServiceImpl` as subject |
| **Command (Behavioural)** | `TrackingCommand` interface; `RecordEventCommand` encapsulates a recording operation; `TrackingCommandInvoker` maintains an execution history stack |
| **Iterator (Behavioural)** | `TimelineIterator` provides sequential access to timeline events with optional milestone filtering |
| **Adapter (Structural)** | `DispatchToTrackingAdapter` translates `DispatchEvent` objects (now a separate public class in the `adapter` package) from Team 12's format into `TrackingService` calls |
| **Façade (Structural)** | `TrackingFacade` unifies all module internals behind a single, consumer-friendly surface |
| **Anti-Pattern avoided — God Class** | No single class accumulates all responsibilities; tracking, storage, notification, and iteration are cleanly separated |
| **Anti-Pattern avoided — Tight Coupling** | No module holds a direct reference to another module's concrete class; all cross-module calls go through interfaces |

---

## 8. Assumptions and Constraints

### Assumptions

- Timestamps provided by upstream modules are accurate (generated via `Instant.now()`). The module does not validate timestamp plausibility relative to prior events.
- Each order ID is globally unique and created by the Order Orchestration module before the first tracking event is emitted.
- Upstream modules are responsible for invoking the tracking interface at the correct workflow points; the tracking module does not poll for state changes.
- Events are expected to arrive in broadly chronological order; the module will sort at retrieval to handle minor out-of-order cases.

### Constraints

- **Storage:** All data is in-memory. Data is lost on application restart. A persistence layer (JPA, Redis) can be added without code changes to the service layer by implementing `TrackingRepository`.
- **Concurrency:** The current implementation uses a `ConcurrentHashMap` for thread-safe insertion but does not guarantee atomicity of multi-step operations. Sufficient for single-threaded demo use.
- **Dependency Direction:** The tracking module must not introduce a reverse dependency on modules that depend on it (notifications, analytics).
- **No Event Deletion:** The timeline is an immutable audit log; events cannot be deleted or modified after recording.
- **No Push/Streaming:** Consumers must call `getTimeline()` to retrieve current state; no real-time push is implemented.

---

## 9. Running the Module

```bash
# Build and run all 15 unit tests
mvn test

# Run only tracking tests
mvn test -Dtest=TrackingModuleTest

# Compile only
mvn compile

# Run the full interactive demo (Main.java)
mvn compile exec:java
```

The demo (`Main.java`) walks through 7 scenarios in sequence:

| Demo | What it shows |
|---|---|
| 1 | Happy path — full order lifecycle via the Facade |
| 2 | Cancellation mid-flow |
| 3 | Invalid milestone jump → `InvalidMilestoneTransitionException` |
| 4 | Command pattern — queued event recording with audit history |
| 5 | Adapter pattern — raw `DispatchEvent` translated into tracking events |
| 6 | Iterator pattern — filtering the timeline by milestone type |
| 7 | Analytics observer — milestone frequency report across all orders |

### Quick Integration Example

```java
// Team 9 (Order module) usage
TrackingFacade tracking = TrackingFacade.create();
tracking.orderPlaced("ORD-001");
tracking.orderConfirmed("ORD-001");
tracking.orderPrepared("ORD-001");

// Team 12 (Dispatch module) usage via adapter
// Note: DispatchEvent and createDispatchEvent are public — accessible from any package
DispatchToTrackingAdapter adapter = new DispatchToTrackingAdapter(trackingService);
DispatchEvent evt = DispatchToTrackingAdapter.createDispatchEvent(
        "ORD-001", "DRV-42", Instant.now().toEpochMilli(), "PICKED_UP");
adapter.adapt(evt); // translates PICKED_UP → OUT_FOR_DELIVERY

// Query
List<TimelineEvent> timeline = tracking.getTimeline("ORD-001");
timeline.forEach(System.out::println);

// Command pattern usage
TrackingCommandInvoker invoker = new TrackingCommandInvoker();
invoker.invoke(new RecordEventCommand(
        service, "ORD-001", OrderMilestone.ORDER_PLACED,
        "Order received.", Instant.now(), "system"));
```

---

## 10. Conclusion

The Live Tracking Timeline module plays an indispensable role in the FoodDeliveryApp ecosystem. By maintaining a structured, chronologically ordered record of order lifecycle events, it bridges the gap between the operational modules (order orchestration and dispatch) and the customer-facing visibility layer. Its interface-driven design integrates cleanly without tight coupling, while its milestone-based event model provides a clear and extensible vocabulary for describing order progress.

The module satisfies the academic objectives of the OOAD mini-project by demonstrating sound application of:
- **Unit 1:** State machines, sequence diagrams, use-case modelling, class diagrams
- **Unit 2:** Interfaces, encapsulation, inheritance, collections, MVC
- **Unit 3:** SOLID principles, GRASP, Builder, Singleton, Factory Method
- **Unit 4:** Observer, Command, Iterator, Adapter, Façade patterns

All patterns are exercised end-to-end by `Main.java`, which serves as a runnable demo (`mvn compile exec:java`) covering happy-path delivery, cancellation, invalid transition handling, command queuing, dispatch adapter integration, milestone-filtered iteration, and analytics reporting.

### Future Enhancements

- **Real-Time GPS Tracking** — Record geospatial coordinates at each milestone for map-based delivery tracking.
- **Event Streaming** — Adopt an in-process event bus so the notification module reacts to events without polling.
- **Persistent Storage** — Replace the in-memory repository with a JPA or Redis adapter (zero changes to the service layer).
- **Estimated Time of Arrival (ETA)** — Compute dynamic ETA from historical milestone durations.
- **UI Integration** — Expose timeline data via a REST endpoint for web/mobile front-end consumption.
- **Enhanced Audit Trail** — Capture geolocation, device info, and actor role on each event for richer dispute resolution.

---

*FoodDeliveryApp — Team 13: Live Tracking Timeline · edu.classproject.tracking*
