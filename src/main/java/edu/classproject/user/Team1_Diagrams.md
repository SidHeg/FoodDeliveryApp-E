# Team 1 — User Identity and Roles

## Module Overview

Package: `edu.classproject.user`
Dependencies: `edu.classproject.common` (IdGenerator only)

This module handles user registration, identity storage, and role assignment for the food-delivery platform.

---

## Class Diagram

```mermaid
classDiagram
    class UserRole {
        <<enumeration>>
        CUSTOMER
        RESTAURANT_OWNER
        DRIVER
        ADMIN
    }

    class User {
        -String userId
        -String name
        -String email
        -UserRole role
        +userId() String
        +name() String
        +email() String
        +role() UserRole
        +equals(Object) boolean
        +hashCode() int
        +toString() String
    }
    User --> UserRole : has

    class UserService {
        <<interface>>
        +registerUser(String, String, UserRole) User
        +registerCustomer(String, String) User
        +registerRestaurantOwner(String, String) User
        +registerDriver(String, String) User
        +getUser(String) User
        +getUserByEmail(String) User
        +getAllUsers() List~User~
    }

    class DefaultUserService {
        -UserRepository userRepository
        +registerUser(String, String, UserRole) User
        +registerCustomer(String, String) User
        +registerRestaurantOwner(String, String) User
        +registerDriver(String, String) User
        +getUser(String) User
        +getUserByEmail(String) User
        +getAllUsers() List~User~
        -validateInputs(String, String, UserRole) void
    }
    DefaultUserService ..|> UserService : implements
    DefaultUserService --> UserRepository : uses

    class UserRepository {
        <<interface>>
        +save(User) void
        +findById(String) Optional~User~
        +findByEmail(String) Optional~User~
        +findAll() List~User~
    }

    class InMemoryUserRepository {
        -Map~String, User~ storage
        +save(User) void
        +findById(String) Optional~User~
        +findByEmail(String) Optional~User~
        +findAll() List~User~
    }
    InMemoryUserRepository ..|> UserRepository : implements

    class DuplicateEmailException {
        +DuplicateEmailException(String)
    }
    DuplicateEmailException --|> RuntimeException

    class UserNotFoundException {
        +UserNotFoundException(String)
    }
    UserNotFoundException --|> RuntimeException

    DefaultUserService ..> DuplicateEmailException : throws
    DefaultUserService ..> UserNotFoundException : throws
    DefaultUserService ..> User : creates
```

---

## Sequence Diagram — User Registration (Happy Path + Duplicate Check)

```mermaid
sequenceDiagram
    actor Client
    participant US as DefaultUserService
    participant UR as UserRepository
    participant ID as IdGenerator

    Client->>US: registerCustomer("Alice", "alice@example.com")
    US->>US: validateInputs(name, email, role)
    US->>UR: findByEmail("alice@example.com")
    UR-->>US: Optional.empty()
    US->>ID: nextId("USR")
    ID-->>US: "USR-a1b2c3d4"
    US->>US: new User("USR-a1b2c3d4", "Alice", "alice@example.com", CUSTOMER)
    US->>UR: save(user)
    UR-->>US: void
    US-->>Client: User{userId='USR-a1b2c3d4', role=CUSTOMER}

    Note over Client,UR: --- Duplicate email attempt ---

    Client->>US: registerDriver("Bob", "alice@example.com")
    US->>US: validateInputs(name, email, role)
    US->>UR: findByEmail("alice@example.com")
    UR-->>US: Optional[User{Alice}]
    US--xClient: throws DuplicateEmailException
```

---

## Sequence Diagram — User Lookup (Not Found)

```mermaid
sequenceDiagram
    actor Client
    participant US as DefaultUserService
    participant UR as UserRepository

    Client->>US: getUser("USR-nonexistent")
    US->>UR: findById("USR-nonexistent")
    UR-->>US: Optional.empty()
    US--xClient: throws UserNotFoundException("User not found: USR-nonexistent")
```

---

## Assumptions

1. **Email uniqueness is global** — no two users (regardless of role) can share the same email address.
2. **Email comparison is case-insensitive** — `Alice@Example.COM` and `alice@example.com` are treated as the same email.
3. **Emails are stored in lowercase** — the service normalises email to lowercase before persisting.
4. **User IDs are immutable** — once generated via `IdGenerator.nextId("USR")`, a user's ID never changes.
5. **In-memory storage is sufficient for this phase** — `InMemoryUserRepository` is used for demos and tests; a persistent implementation can be swapped in via the `UserRepository` interface.
6. **No password storage in this module** — authentication (passwords, sessions) is handled by Team 2 (`auth` module). This module only manages identity and roles.
7. **UserRole.ADMIN exists** but is not exposed via a convenience method; it can be registered via the generic `registerUser()` method.

## Integration Points

| Consuming Module                           | What they use                                | Interface                                               |
| ------------------------------------------ | -------------------------------------------- | ------------------------------------------------------- |
| **Team 2 — Auth Sessions** (`auth`)        | Looks up users by email/id for login         | `UserService.getUserByEmail()`, `UserService.getUser()` |
| **Team 3 — Customer Profile** (`profile`)  | Verifies user exists before creating profile | `UserService.getUser()`                                 |
| **Team 8 — Checkout/Payment** (`payment`)  | Retrieves user for payment context           | `UserService.getUser()`                                 |
| **Team 9 — Order Orchestration** (`order`) | Validates customer exists when placing order | `UserService.getUser()`                                 |
| **Bootstrap / Demo** (`bootstrap`)         | Registers demo users                         | `UserService.registerCustomer()`                        |

All consumers depend only on the `UserService` **interface**, not the `DefaultUserService` implementation, ensuring loose coupling.

## How to Run Tests

```powershell
Set-Location "C:\Users\Sarana Gnanojval\Desktop\OOAD Lab\OOAD_Project\FoodDeliveryApp"
mvn test
mvn -q exec:java "-Dexec.mainClass=edu.classproject.bootstrap.DemoApplication"
```