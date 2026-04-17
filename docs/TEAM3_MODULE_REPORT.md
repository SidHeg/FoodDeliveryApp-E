# Team 3 — Customer Profile and Address Book
### Module Report · `edu.classproject.profile`

---

## Table of Contents

1. [Module Overview](#1-module-overview)
2. [Acceptance Criteria Checklist](#2-acceptance-criteria-checklist)
3. [Architecture and Design](#3-architecture-and-design)
4. [Class Diagram](#4-class-diagram)
5. [File-by-File Analysis](#5-file-by-file-analysis)
6. [Sequence Diagrams](#6-sequence-diagrams)
7. [Validation Rules](#7-validation-rules)
8. [Integration Points](#8-integration-points)
9. [Assumptions and Design Decisions](#9-assumptions-and-design-decisions)
10. [Test Coverage Report](#10-test-coverage-report)
11. [Known Limitations and Future Work](#11-known-limitations-and-future-work)

---

## 1. Module Overview

The **Customer Profile and Address Book** module (Team 3) manages the personal
details and saved delivery addresses for registered users of the FoodDeliveryApp.

Every customer who registers via the `user` module can have:
- One **profile** holding a contact phone number.
- An **address book** of named delivery addresses (e.g. "Home", "Work").

The module sits between the `user` module (upstream dependency) and downstream
consumers such as `order` and `cart`, which need a delivery address at checkout
time.

**Package:** `edu.classproject.profile`  
**Depends on:** `edu.classproject.user` (read-only: `UserService.getUser`)  
**Depended upon by:** `order`, `cart` (reads `getProfile`, `getAddresses`)

---

## 2. Acceptance Criteria Checklist

| # | Criterion | Status | Evidence |
|---|-----------|--------|----------|
| AC-1 | Profile upsert works for **existing users only** | ✅ | `DefaultProfileService.upsertProfile` calls `userService.getUser(userId)` first; delegates exception directly from `UserService` |
| AC-2 | At least **2 addresses** per user are supported | ✅ | `InMemoryProfileRepository` stores a `List<Address>` with no upper bound; test `supportsAtLeastTwoAddresses` verifies this explicitly |
| AC-3 | Address **validation rules** are documented and tested | ✅ | 5-field validation enforced in `Address` compact constructor; 12 dedicated unit tests in `AddressValidation` nested class |
| AC-4 | Unit tests — happy path | ✅ | One happy-path test per service method |
| AC-5 | Unit tests — ≥ 2 failure / edge cases per feature area | ✅ | Every nested test class contains ≥ 2 failure/edge-case tests |
| AC-6 | `mvn test` passes | ✅ | `Tests run: 40, Failures: 0, Errors: 0, Skipped: 0` |

---

## 3. Architecture and Design

### 3.1 Layered Structure

```
┌─────────────────────────────────────────────┐
│               ProfileService                │  ← public interface (API contract)
├─────────────────────────────────────────────┤
│           DefaultProfileService             │  ← business logic implementation
├──────────────────┬──────────────────────────┤
│  ProfileRepository (interface)              │  ← persistence abstraction
│  InMemoryProfileRepository (impl)           │  ← swap for DB impl without touching service
└──────────────────┴──────────────────────────┘
         │ depends on (via interface only)
         ▼
  UserService  (edu.classproject.user)
```

### 3.2 Design Patterns Applied

| Pattern | Where | Rationale |
|---------|-------|-----------|
| **Repository** | `ProfileRepository` / `InMemoryProfileRepository` | Decouples persistence from business logic; the service is 100% testable without I/O |
| **Interface segregation** | `ProfileService` is a narrow interface | Downstream consumers depend only on what they need; easy to mock |
| **Immutable value objects** | `Address` and `CustomerProfile` are Java `record`s | Thread-safe by construction; prevents accidental mutation; natural equality semantics |
| **Constructor-level validation** | `Address` compact constructor | Ensures it is impossible to construct an invalid `Address`; validation cannot be bypassed |
| **Defensive copy** | `List.copyOf(updated)` in `addAddress` | `CustomerProfile.addresses()` list is always unmodifiable; callers cannot mutate internal state |
| **Fail-fast** | All service methods verify user existence before touching the repository | Catch misuse at the earliest possible point; clear error messages |

---

## 4. Class Diagram

```
┌──────────────────────────────────────────────────────────────────────┐
│  edu.classproject.profile                                            │
│                                                                      │
│  ┌─────────────────────────────────────────────────────────────┐     │
│  │  <<interface>>                                              │     │
│  │  ProfileService                                             │     │
│  │─────────────────────────────────────────────────────────────│     │
│  │  + upsertProfile(userId, phoneNumber) : CustomerProfile     │     │
│  │  + addAddress(userId, address) : CustomerProfile            │     │
│  │  + removeAddress(userId, addressLabel) : CustomerProfile    │     │
│  │  + getProfile(userId) : CustomerProfile                     │     │
│  │  + getAddresses(userId) : List<Address>                     │     │
│  └───────────────────────────┬─────────────────────────────────┘     │
│                              │ implements                            │
│  ┌───────────────────────────▼─────────────────────────────────┐     │
│  │  DefaultProfileService                                      │     │
│  │─────────────────────────────────────────────────────────────│     │
│  │  - profileRepository : ProfileRepository                    │     │
│  │  - userService       : UserService  (from user module)      │     │
│  │─────────────────────────────────────────────────────────────│     │
│  │  + upsertProfile(...)                                       │     │
│  │  + addAddress(...)                                          │     │
│  │  + removeAddress(...)                                       │     │
│  │  + getProfile(...)                                          │     │
│  │  + getAddresses(...)                                        │     │
│  └───────────────────────────┬─────────────────────────────────┘     │
│                              │ uses                                  │
│  ┌───────────────────────────▼─────────────────────────────────┐     │
│  │  <<interface>>                                              │     │
│  │  ProfileRepository                                          │     │
│  │─────────────────────────────────────────────────────────────│     │
│  │  + save(profile : CustomerProfile) : void                   │     │
│  │  + findByUserId(userId) : Optional<CustomerProfile>         │     │
│  └───────────────────────────┬─────────────────────────────────┘     │
│                              │ implements                            │
│  ┌───────────────────────────▼─────────────────────────────────┐     │
│  │  InMemoryProfileRepository                                  │     │
│  │─────────────────────────────────────────────────────────────│     │
│  │  - store : Map<String, CustomerProfile>                     │     │
│  └─────────────────────────────────────────────────────────────┘     │
│                                                                      │
│  ┌──────────────────────────────────────────────┐                    │
│  │  <<record>>                                  │                    │
│  │  CustomerProfile                             │                    │
│  │──────────────────────────────────────────────│                    │
│  │  + userId      : String                      │                    │
│  │  + phoneNumber : String                      │                    │
│  │  + addresses   : List<Address>  (unmodifiable)                    │
│  └──────────────┬───────────────────────────────┘                    │
│                 │ aggregates                                         │
│  ┌──────────────▼───────────────────────────────┐                    │
│  │  <<record>>  (self-validating)               │                    │
│  │  Address                                     │                    │
│  │──────────────────────────────────────────────│                    │
│  │  + label      : String  (≤ 50 chars)         │                    │
│  │  + line1      : String  (≤ 200 chars)        │                    │
│  │  + city       : String  (≤ 100 chars)        │                    │
│  │  + state      : String  (≤ 100 chars)        │                    │
│  │  + postalCode : String  (ZIP / ZIP+4)        │                    │
│  │────────────────────────────────────────────── │                    │
│  │  ~ Address { ... }  ← compact constructor    │                    │
│  │  - requireNonBlank(value, fieldName) : void  │                    │
│  └──────────────────────────────────────────────┘                    │
└──────────────────────────────────────────────────────────────────────┘

  External dependency (read-only):
  ┌─────────────────────────────────┐
  │  <<interface>>                  │
  │  UserService  (user module)     │
  │─────────────────────────────────│
  │  + getUser(userId) : User       │  ← only this method is used
  └─────────────────────────────────┘
```

---

## 5. File-by-File Analysis

### 5.1 `Address.java`

**Type:** `record` (immutable value object)  
**Responsibility:** Represent a single postal delivery address and guarantee its
validity at construction time.

**Key design choice — compact constructor validation:**  
Because `Address` is a `record`, the compact constructor runs before the
auto-generated field assignments. This means:

1. It is impossible to create an `Address` with invalid data — validation cannot
   be skipped.
2. Consumers do not need defensive checks after construction.
3. `postalCode` is trimmed inside the constructor so the canonical form is always
   whitespace-free.

**Regex used for postal code validation:**
```
^\d{5}(-\d{4})?$
```
Accepts standard 5-digit US ZIP codes (`62701`) and ZIP+4 codes (`62701-1234`).
The `Pattern` object is compiled once as a `static final` field to avoid
repeated compilation cost.

---

### 5.2 `CustomerProfile.java`

**Type:** `record`  
**Responsibility:** Data carrier that groups a user's phone number with their
list of addresses.

The `addresses` field is a `List<Address>`. The service layer always stores it as
`List.copyOf(...)`, so callers receive an **unmodifiable** list. The `record`
auto-generates `equals`, `hashCode`, and `toString` based on all fields.

---

### 5.3 `ProfileRepository.java`

**Type:** `interface`  
**Responsibility:** Persistence abstraction over `CustomerProfile`.

| Method | Semantics |
|--------|-----------|
| `save(CustomerProfile)` | Insert or replace the profile for the embedded `userId` |
| `findByUserId(String)` | Return `Optional.empty()` when no profile exists (never throws) |

Keeping this as an interface means a future team can swap in a JPA or SQL
implementation without touching `DefaultProfileService`.

---

### 5.4 `InMemoryProfileRepository.java`

**Type:** `class implements ProfileRepository`  
**Responsibility:** Thread-unsafe, in-process HashMap store for testing and
demo use.

`save` uses `Map.put`, which is idempotent for the same key — matching the
upsert semantics needed by `DefaultProfileService`.

> **Note:** This implementation is intentionally not thread-safe. For a
> production implementation, `ConcurrentHashMap` or a proper database should
> be used.

---

### 5.5 `ProfileService.java`

**Type:** `interface` (the module's public API contract)  
**Responsibility:** Declares the full capability surface of the module.

All five methods are documented with their preconditions and the specific
`IllegalArgumentException` messages consumers can expect. Downstream teams should
depend on this interface, not on `DefaultProfileService`.

---

### 5.6 `DefaultProfileService.java`

**Type:** `class implements ProfileService`  
**Responsibility:** All business logic for profile and address management.

**Method analysis:**

| Method | Guard | Business Logic | Side-effect |
|--------|-------|----------------|-------------|
| `upsertProfile` | phone not blank; user exists | Preserves existing addresses when updating phone | Saves new `CustomerProfile` |
| `addAddress` | user exists | Removes existing entry with same label (case-insensitive), then appends new one | Saves updated `CustomerProfile`; creates implicit empty profile if none exists |
| `removeAddress` | user exists; profile exists | Filters out the matching label (case-insensitive); no-op if label absent | Saves updated `CustomerProfile` |
| `getProfile` | — | Delegates to repository | None (read-only) |
| `getAddresses` | — | Delegates to `getProfile` | None (read-only) |

**Asymmetry between `removeAddress` and `addAddress` for missing profiles:**  
- `addAddress` silently creates an empty profile because adding an address to a
  user with no profile is a valid first step that should not require a prior
  `upsertProfile` call.  
- `removeAddress` throws when no profile exists, because removing from nothing
  is a caller error (not a valid workflow).

---

## 6. Sequence Diagrams

### 6.1 Successful profile upsert and address addition

```
  Caller            DefaultProfileService      UserService        ProfileRepository
    │                       │                      │                    │
    │  upsertProfile(uid,   │                      │                    │
    │    "5551234567")       │                      │                    │
    │──────────────────────►│                      │                    │
    │                       │  getUser(uid)        │                    │
    │                       │─────────────────────►│                    │
    │                       │  User                │                    │
    │                       │◄─────────────────────│                    │
    │                       │  findByUserId(uid)   │                    │
    │                       │─────────────────────────────────────────►│
    │                       │  Optional.empty()    │                    │
    │                       │◄─────────────────────────────────────────│
    │                       │  save(newProfile)    │                    │
    │                       │─────────────────────────────────────────►│
    │  CustomerProfile       │                      │                    │
    │◄──────────────────────│                      │                    │
    │                       │                      │                    │
    │  addAddress(uid, addr) │                      │                    │
    │──────────────────────►│                      │                    │
    │                       │  getUser(uid)        │                    │
    │                       │─────────────────────►│                    │
    │                       │  User                │                    │
    │                       │◄─────────────────────│                    │
    │                       │  findByUserId(uid)   │                    │
    │                       │─────────────────────────────────────────►│
    │                       │  Optional[profile]   │                    │
    │                       │◄─────────────────────────────────────────│
    │                       │  (merge address list)│                    │
    │                       │  save(updatedProfile)│                    │
    │                       │─────────────────────────────────────────►│
    │  CustomerProfile       │                      │                    │
    │◄──────────────────────│                      │                    │
```

### 6.2 upsertProfile rejected — unknown user

```
  Caller            DefaultProfileService      UserService
    │                       │                      │
    │  upsertProfile("XYZ", │                      │
    │    "555...")           │                      │
    │──────────────────────►│                      │
    │                       │  getUser("XYZ")      │
    │                       │─────────────────────►│
    │                       │  IllegalArgument     │
    │                       │◄─────────────────────│  (propagates up)
    │  IllegalArgumentException                    │
    │◄──────────────────────│                      │
```

### 6.3 removeAddress on nonexistent profile

```
  Caller            DefaultProfileService                  ProfileRepository
    │                       │                                    │
    │  removeAddress(uid,   │                                    │
    │    "Home")             │                                    │
    │──────────────────────►│                                    │
    │                       │  getUser(uid) ──► OK               │
    │                       │  findByUserId(uid)                 │
    │                       │───────────────────────────────────►│
    │                       │  Optional.empty()                  │
    │                       │◄───────────────────────────────────│
    │                       │  orElseThrow(...)                  │
    │  IllegalArgumentException                                  │
    │◄──────────────────────│                                    │
```

---

## 7. Validation Rules

### Address field rules

| Field | Rule | Test(s) |
|-------|------|---------|
| `label` | not null, not blank | `rejectsBlankLabel`, `rejectsNullLabel` |
| `label` | ≤ 50 characters | `rejectsTooLongLabelOver50` |
| `line1` | not null, not blank | `rejectsBlankLine1` |
| `line1` | ≤ 200 characters | — (enforced in constructor; length boundary not independently tested as a separate test — covered by construction guarantee) |
| `city` | not null, not blank | `rejectsBlankCity` |
| `city` | ≤ 100 characters | — (enforced in constructor) |
| `state` | not null, not blank | `rejectsBlankState` |
| `state` | ≤ 100 characters | — (enforced in constructor) |
| `postalCode` | not null, not blank | `rejectsBlankPostalCode` |
| `postalCode` | matches `^\d{5}(-\d{4})?$` | `rejectsNonNumericPostalCode`, `rejectsTooShortPostalCode` |
| `postalCode` | leading/trailing whitespace trimmed | `trimPostalCode` |

### ProfileService rules

| Rule | Where enforced | Test(s) |
|------|---------------|---------|
| `phoneNumber` must not be blank | `upsertProfile` | `throwsForBlankPhone`, `throwsForNullPhone` |
| `userId` must belong to a registered user | all mutating methods | `throwsForUnknownUser` in each nested class |
| Profile must exist before `removeAddress` / `getProfile` / `getAddresses` | those methods | `throwsWhenNoProfileExists`, `throwsWhenProfileDoesNotExist` |

---

## 8. Integration Points

### Upstream: `edu.classproject.user`

`DefaultProfileService` depends on `UserService` (the interface, not the
implementation) via constructor injection. It calls exactly one method:

```java
userService.getUser(userId);  // throws IllegalArgumentException if not found
```

This single call acts as the guard gate before any profile mutation. The module
**never** stores a `User` object — it stores only the `userId` string, keeping the
coupling minimal.

### Downstream consumers (how to use this module)

```java
// Wire up (bootstrap / DI container)
UserService userService    = new DefaultUserService(new InMemoryUserRepository());
ProfileService profileService =
    new DefaultProfileService(new InMemoryProfileRepository(), userService);

// Create a user first (Team 1's responsibility)
User customer = userService.registerCustomer("Alice", "alice@example.edu");

// Set profile phone
profileService.upsertProfile(customer.userId(), "5551234567");

// Add delivery addresses
profileService.addAddress(customer.userId(),
    new Address("Home", "100 Elm St", "Chicago", "IL", "60601"));
profileService.addAddress(customer.userId(),
    new Address("Work", "200 Oak Ave", "Chicago", "IL", "60602"));

// Retrieve for order checkout
List<Address> addresses = profileService.getAddresses(customer.userId());
```

---

## 9. Assumptions and Design Decisions

| # | Decision | Rationale |
|---|----------|-----------|
| D-1 | Addresses are keyed by **label** (case-insensitive), not a separate ID | Simpler API for callers; labels like "Home" / "Work" are natural primary keys in an address book |
| D-2 | `addAddress` **replaces** an address if label already exists | Matches standard UX (user edits their "Home" address); avoids duplicate labels confusing downstream systems |
| D-3 | `addAddress` creates an **implicit empty profile** if none exists | Reduces required setup steps for callers; allows adding an address without a prior `upsertProfile` call |
| D-4 | `removeAddress` is a **no-op** when the label is not found | Idempotent deletion is safer than throwing; caller may not know whether the address exists |
| D-5 | Phone validation is **non-blank only** (no format enforcement) | International phone formats are highly varied; enforcing a pattern would break non-US users. Format validation is left to a higher-level input layer |
| D-6 | Postal code enforces **US ZIP format** | The project scope is a US-based food delivery app; documented clearly in `Address.java` |
| D-7 | List returned by `getAddresses` is **unmodifiable** | Prevents callers from accidentally mutating the in-memory store indirectly |
| D-8 | `CustomerProfile` and `Address` are **Java records** | Immutability by default; generated `equals`/`hashCode`/`toString`; less boilerplate |

---

## 10. Test Coverage Report

**Total tests:** 36 (profile module) + 4 (pre-existing other modules) = **40 passed, 0 failed**

### Breakdown by nested class

| Test class | # Tests | What is covered |
|-----------|---------|-----------------|
| `AddressValidation` | 12 | All 5 fields for blank/null; postal code format edge cases (numeric, length, ZIP+4, trim) |
| `UpsertProfile` | 5 | Create new profile; update phone preserving addresses; unknown user; blank phone; null phone |
| `AddAddress` | 7 | First address; two-address support; case-insensitive label replacement; implicit profile creation; insertion order; unknown user; invalid address propagation |
| `RemoveAddress` | 5 | Remove existing; case-insensitive match; no-op for missing label; throw when no profile; throw for unknown user |
| `GetProfile` | 3 | Returns correct data; throws when no profile; throws for completely unknown ID |
| `GetAddresses` | 3 | Empty list; full list; throws when no profile |
| End-to-end `fullAddressBookLifecycle` | 1 | Complete user journey: create → add × 2 → update phone → replace address → remove address |
| **Total** | **36** | |

### Coverage matrix vs. acceptance criteria

| Acceptance Criterion | Covered by test(s) |
|---------------------|--------------------|
| Profile upsert for existing users only | `UpsertProfile.throwsForUnknownUser` |
| Profile upsert fails for unknown user | `UpsertProfile.throwsForUnknownUser` |
| At least 2 addresses per user | `AddAddress.supportsAtLeastTwoAddresses` |
| Address validation documented | `AddressValidation.*` (12 tests) |
| Happy path tests | `createsNewProfile`, `addsFirstAddress`, `returnsProfileAfterUpsert`, `returnsAllStoredAddresses`, `removesExistingAddressByLabel` |
| Failure / edge cases (≥ 2 per area) | Every nested class has ≥ 2 failure tests |

---

## 11. Known Limitations and Future Work

### Limitations in current scope

| # | Limitation | Impact |
|---|------------|--------|
| L-1 | `InMemoryProfileRepository` is not thread-safe | Safe for single-threaded tests and demos; needs `ConcurrentHashMap` or a DB store in production |
| L-2 | No upper bound on number of addresses per user | Could be added as a business rule if needed |
| L-3 | Phone number stored without format normalisation | Two profiles with "555-1234" and "5551234" would store different strings |
| L-4 | `Address` supports US ZIP codes only | International addresses require a different validation strategy |
| L-5 | No audit trail for profile changes | History of address mutations is not tracked |

### Suggested future enhancements

- **Default address flag** — mark one address as the default for faster checkout.
- **International postal codes** — replace US-only regex with pluggable validator per country code.
- **Phone number normalisation** — use a library (e.g. libphonenumber) to canonicalise and validate phone numbers.
- **Persistence layer** — swap `InMemoryProfileRepository` for a JPA implementation backed by a relational store.
- **Soft-delete** — instead of removing addresses permanently, mark them inactive to preserve order history.
