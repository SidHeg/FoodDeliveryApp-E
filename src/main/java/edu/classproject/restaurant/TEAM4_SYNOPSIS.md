# Restaurant Registry & Menu Module – Synopsis

## Overview
This module is part of the Food Delivery Application and handles restaurant management and menu operations. It supports creating restaurants, managing menu items, enforcing validation rules, and handling errors.

The system is designed using object-oriented principles with a clean layered architecture and in-memory data storage.

---

## Key Features
- Create and retrieve restaurants
- Add, update, delete menu items
- Fetch individual menu items and full menus
- Enforce validation (non-empty names, positive price)
- Handle invalid operations using exceptions
- Fully tested using JUnit 5

---

## Architecture Summary
The system follows a layered architecture:

- **Entity Layer**: Restaurant, MenuItem (core data models)
- **Service Layer**: Business logic (RestaurantService, DefaultRestaurantService)
- **Repository Layer**: In-memory storage (HashMap-based)
- **Test Layer**: Unit tests for validation and correctness

---

## Files and Their Responsibilities

### Restaurant.java
- Represents a restaurant
- Manages menu items internally
- Provides CRUD operations on menu items

### MenuItem.java
- Represents a menu item
- Stores id, name, and price
- Performs validation checks

### RestaurantService.java
- Defines the API contract for all operations

### DefaultRestaurantService.java
- Implements business logic
- Interacts with repository and entities

### RestaurantRepository.java
- Interface for data storage operations

### InMemoryRestaurantRepository.java
- Stores restaurant data using HashMap

### RestaurantServiceTest.java
- Contains unit tests (25 test cases)
- Covers CRUD, validation, and edge cases

---

## Design Concepts Used
- Separation of concerns
- Encapsulation
- Dependency inversion
- Layered architecture

---

## How to Run the Project

### Prerequisites
- Java 17 or higher
- Maven installed

---

### Build and Test
```bash
mvn clean test
```

---

### Run Demo Application
```bash
mvn -q exec:java -Dexec.mainClass=edu.classproject.bootstrap.DemoApplication
```


