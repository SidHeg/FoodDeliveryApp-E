# FoodDeliveryApp

Framework-free Java starter for an Object Oriented Analysis and Design mini-project.

## Stack
- Java 17+
- Maven
- JUnit 5
- In-memory repositories/adapters

## Current structure
- Core shared: `src/main/java/edu/classproject/common`
- Existing implemented modules:
  - `user`
  - `restaurant`
  - `order`
  - `payment`
- Team starter contract modules:
  - `auth`, `profile`, `search`, `cart`, `pricing`, `restaurantops`,
  - `delivery`, `dispatch`, `tracking`, `review`, `support`, `analytics`
  - `notification` (interface-only; team-owned implementation)

## Team-ready planning
- Full 17-team split and acceptance criteria:
  - `docs/TEAM_MODULE_SPLIT.md`

## Team 5: Search and Discovery (edu.classproject.search)
- Public contract:
  - `SearchService#searchRestaurants(String query)` returns `List<SearchResult>`.
- Behavior:
  - Case-insensitive restaurant-name matching.
  - Returns empty list for null/blank queries and no-match scenarios.
  - Deterministic ranking and sorting:
    - Ranking rule: `NAME_PREFIX` matches rank above `NAME_CONTAINS` matches.
    - Stable ordering for ties: case-insensitive restaurant name, then restaurant id.
- Integration points:
  - Depends only on `restaurant` module through `RestaurantService#getAllRestaurants()`.
  - Returns immutable value objects (`SearchResult`) for downstream consumers.
- Assumptions:
  - Discovery scope is currently restaurant-name based only.
  - Query trimming is enabled; leading/trailing whitespace is ignored.
  - Future ranking extensions (ratings, distance, popularity) can be added without changing `SearchService` interface.

See module diagrams and notes in `docs/search/SEARCH_DISCOVERY.md`.

## Build and test
```bash
mvn test
```

## Run demo
```bash
mvn -q exec:java -Dexec.mainClass=edu.classproject.bootstrap.DemoApplication
```

## Suggested extension rules
1. Depend on interfaces, not implementations.
2. Keep domain entities free of infra concerns.
3. Add tests for every behavior change.
4. Keep module APIs explicit and stable.
