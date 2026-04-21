# Search and Discovery Module (Team 5)

## Scope
- Package: `edu.classproject.search`
- Owner: Team 5
- Upstream dependency: `edu.classproject.restaurant`
- Supports both restaurant search and food-item search.

## Ranking rule
- `NAME_PREFIX` ranks before `NAME_CONTAINS`.
- Tie-breakers are deterministic: restaurant name (case-insensitive), then restaurant id.
- For food-item search, tie-breakers are deterministic: item name (case-insensitive),
    then restaurant name (case-insensitive), then restaurant id, then item id.

## Integrated flow
- Query is first applied to restaurant discovery.
- If restaurant matches exist, restaurant results are shown and client can optionally
    request food-item search for the same query.
- If no restaurant matches exist, food-item search results are shown directly with
    corresponding restaurant context.

## Sequence diagram
```mermaid
sequenceDiagram
    actor Client
    participant SearchService as DefaultSearchService
    participant RestaurantService

    Client->>SearchService: searchRestaurants(query)
    alt query is null or blank
        SearchService-->>Client: []
    else valid query
        SearchService->>RestaurantService: getAllRestaurants()
        RestaurantService-->>SearchService: List<Restaurant>
        SearchService->>SearchService: case-insensitive match + ranking
        SearchService-->>Client: List<SearchResult>
    end
```

## Class diagram
```mermaid
classDiagram
    class SearchService {
        <<interface>>
        +searchRestaurants(query: String) List~SearchResult~
    }

    class DefaultSearchService {
        -restaurantService: RestaurantService
        +searchRestaurants(query: String) List~SearchResult~
    }

    class SearchResult {
        +restaurantId: String
        +restaurantName: String
        +matchedBy: String
    }

    class RestaurantService {
        <<interface>>
        +getAllRestaurants() List~Restaurant~
    }

    SearchService <|.. DefaultSearchService
    DefaultSearchService --> RestaurantService : depends on
    DefaultSearchService ..> SearchResult : returns
```

## Assumptions and integration points
- Search is intentionally read-only and does not mutate restaurant data.
- Data freshness is based on `RestaurantService` implementation.
- The search API remains stable while ranking logic can evolve internally.