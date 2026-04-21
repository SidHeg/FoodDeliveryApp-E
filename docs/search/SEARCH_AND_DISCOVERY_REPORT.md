# Search and Discovery Module – Project Report

## Team Details: TEAM 5
- Package: `edu.classproject.search`
- Implementation based on approved requirements in SEARCH_DISCOVERY.md

---

## 1. Executive Summary

This document outlines the design and implementation of the **Search and Discovery module**. The primary goal of this module is to provide intelligent search capabilities that enable users to discover restaurants and food items based on flexible keyword queries.

The system enforces **deterministic ranking rules**, **case-insensitive matching**, and **integrated discovery paths** where users can search for both restaurants and food items seamlessly. The module integrates with the restaurant module to enable unified discovery across both entity types.

---

## 2. Requirements to Satisfy

To ensure proper functionality and adherence to system architecture, the following requirements must be met:

- **Case-Insensitive Matching**: All search queries must be normalized and matched case-insensitively.
- **Deterministic Ranking**: Prefix matches rank before contains matches consistently.
- **Cardinality Control**: Restaurant-name matches return one result per restaurant (no duplicates).
- **Integrated Search**: Combined search discovers restaurants from both restaurant names and food-item matches.
- **Null/Blank Handling**: Null or blank queries return empty results without exceptions.
- **Stable Tie-Breaking**: When multiple results have the same rank, they are ordered deterministically by name and ID.
- **Integration**: Must work seamlessly with Restaurant and MenuItem modules.
- **Compliance**: Must pass all unit tests and expose clear service contracts.

---

## 3. Proposed Implementation

The implementation follows a clean architecture pattern within the package:

```
edu.classproject.search
```

### 3.1 Components

- **SearchService (Interface):**
  Defines the contract for restaurant and food discovery operations.

- **DefaultSearchService (Implementation):**
  Contains the core business logic for matching, ranking, and sorting across both entity types.

- **SearchResult (Record):**
  Represents a restaurant discovery result with origin metadata.

- **FoodSearchResult (Record):**
  Represents a food-item discovery result with restaurant context.

- **Dependencies:**
  - `RestaurantService` → to fetch restaurants and their menu items
  - `Restaurant` → to access restaurant metadata and menu
  - `MenuItem` → to inspect food items

### 3.2 Contract Types (DTOs)

#### SearchResult
```
restaurantId: String    (unique restaurant identifier)
restaurantName: String  (restaurant display name)
matchedBy: String       (match type: NAME_PREFIX, NAME_CONTAINS, FOOD_ITEM_PREFIX, FOOD_ITEM_CONTAINS)
```

#### FoodSearchResult
```
itemId: String          (unique food item identifier)
itemName: String        (food item display name)
restaurantId: String    (restaurant that serves this item)
restaurantName: String  (restaurant display name)
matchedBy: String       (match type: NAME_PREFIX, NAME_CONTAINS)
```

### 3.3 Service Methods

The SearchService interface exposes three main methods:

```java
List<SearchResult> searchRestaurants(String query);
List<FoodSearchResult> searchFoodItems(String query);
List<SearchResult> searchRestaurantsIncludingFoodItems(String query);
```

---

## 4. Functional Behavior

| Feature | Description |
|---------|-------------|
| searchRestaurants | Searches only restaurant names; returns restaurants matching the query |
| searchFoodItems | Searches only food item names across all restaurants; returns food items with restaurant context |
| searchRestaurantsIncludingFoodItems | Searches both restaurant names and food items; returns unique restaurants resolved from both paths |
| Case Sensitivity | All queries are normalized to lowercase before matching |
| Prefix vs Contains | PREFIX matches (query starts name) rank higher than CONTAINS matches (query within name) |
| Tie Breaking | Results with same rank are ordered by: name (case-insensitive), then ID (lexicographic) |
| Query Trimming | Leading and trailing whitespace is removed before matching |
| Empty Result | Returns empty list for null, blank, or non-matching queries |

---

## 5. Matching Rules

### Restaurant Search Behavior

1. **Input Validation**: If query is null or blank, return empty list.
2. **Normalization**: Query is trimmed and converted to lowercase.
3. **Matching**: Each restaurant name is compared:
   - If normalized name **starts with** normalized query → `NAME_PREFIX` match
   - Else if normalized name **contains** normalized query → `NAME_CONTAINS` match
   - Else → no match
4. **Ranking**: `NAME_PREFIX` (rank 0) sorts before `NAME_CONTAINS` (rank 1).
5. **Tie Breaking**: For same rank, sort by restaurant name (case-insensitive), then restaurant ID.

### Food Item Search Behavior

1. **Input Validation**: If query is null or blank, return empty list.
2. **Normalization**: Query is trimmed and converted to lowercase.
3. **Iteration**: For each restaurant, iterate through its menu items.
4. **Matching**: Each item name is compared:
   - If normalized name **starts with** normalized query → `NAME_PREFIX` match
   - Else if normalized name **contains** normalized query → `NAME_CONTAINS` match
   - Else → no match
5. **Result Composition**: Each match includes item ID, item name, restaurant ID, and restaurant name.
6. **Ranking**: `NAME_PREFIX` (rank 0) sorts before `NAME_CONTAINS` (rank 1).
7. **Tie Breaking**: For same rank, sort by: item name (case-insensitive), restaurant name (case-insensitive), restaurant ID, item ID.

### Combined Search Behavior

1. **Deduplication**: Uses LinkedHashMap keyed by restaurant ID to prevent duplicates.
2. **Priority**: Direct restaurant-name matches take precedence over food-derived restaurant results.
3. **Fallback**: Restaurants discovered via food-item matches are marked with `FOOD_ITEM_PREFIX` or `FOOD_ITEM_CONTAINS`.
4. **Ranking**: Restaurant-name prefix > restaurant-name contains > food-item prefix > food-item contains.

---

## 6. Validation Rules

| Field | Validation Requirement |
|-------|-----|
| Query String | Can be null or blank; returns empty list if so. Non-null/non-blank queries must be strings. |
| Restaurant Name | Must exist and be non-empty in the restaurant entity. |
| Food Item Name | Must exist and be non-empty in the menu item entity. |
| Restaurant ID | Must be unique, non-null, and match a real restaurant in the system. |
| Query Trimming | All queries are trimmed of leading and trailing whitespace before matching. |
| Match Type | Must be one of: NAME_PREFIX, NAME_CONTAINS, FOOD_ITEM_PREFIX, FOOD_ITEM_CONTAINS. |
| Result Ordering | Given the same query and data, results must appear in the same order every time. |
| Case Sensitivity | Matching must be case-insensitive; output preserves original case from entity names. |

---

## 7. Test and Demo Plan

### 7.1 Unit Tests

**Restaurant Search Tests:**
- ✅ `searchRestaurants_shouldMatchCaseInsensitiveAndRankPrefixBeforeContains`
- ✅ `searchRestaurants_shouldMatchPrefixIgnoringCase`
- ✅ `searchRestaurants_shouldMatchContainsIgnoringCase`
- ✅ `searchRestaurants_shouldReturnStableOrderForSameRank`
- ✅ `searchRestaurants_shouldOrderSameNameMatchesByRestaurantId`
- ✅ `searchRestaurants_shouldReturnEmptyListWhenNoMatch`
- ✅ `searchRestaurants_shouldReturnEmptyListForNullQuery`
- ✅ `searchRestaurants_shouldReturnEmptyListForBlankQuery`
- ✅ `searchRestaurants_shouldTrimLeadingAndTrailingWhitespace`
- ✅ `searchRestaurants_shouldMarkPrefixMatchesWithNamePrefix`
- ✅ `searchRestaurants_shouldMarkContainsMatchesWithNameContains`

**Food Item Search Tests:**
- ✅ `searchFoodItems_shouldReturnEmptyListForNullOrBlankQuery`
- ✅ `searchFoodItems_shouldMatchCaseInsensitiveAndRankPrefixBeforeContains`
- ✅ `searchFoodItems_shouldReturnMatchingRestaurantWithItem`
- ✅ `searchFoodItems_shouldReturnStableOrderForSameRank`
- ✅ `searchFoodItems_shouldTrimQueryAndReturnContainsMatches`
- ✅ `searchFoodItems_shouldReturnEmptyListWhenNoFoodMatches`

**Combined Search Tests:**
- ✅ `searchRestaurantsIncludingFoodItems_shouldReturnRestaurantFromFoodMatch`
- ✅ `searchRestaurantsIncludingFoodItems_shouldNotDuplicateWhenRestaurantAndFoodBothMatch`

**Total: 20 automated test cases - All passing**

### 7.2 Demo Scenarios

**Scenario 1: Restaurant Search**
```
Input: restaurant
Expected: Restaurant search results shown
Interactive: Optional follow-up food search with custom query
Output: 
- Restaurant results displayed
- Prompt to search food items
- Custom food query input (optional)
```

**Scenario 2: Food Search**
```
Input: food
Expected: Food search results with restaurant context
Output:
- Food items listed with their restaurant names
- Match type indicators (PREFIX/CONTAINS)
```

**Scenario 3: Query with No Restaurant Match, Food Match Exists**
```
Input: biryani (searching for food, no restaurant named this)
Expected: System detects no restaurant match, shows matching food items with restaurant
Output:
- Restaurant results (discovered via food match)
- Food results
```

**Scenario 4: Empty Result**
```
Input: chocolate (non-existent product)
Expected: Empty lists for both restaurant and food
Output:
- No restaurants found
- No food items found
```

---

## 8. Proposed Class Diagram

```
┌─────────────────────────────────┐
│      <<interface>>              │
│    SearchService                │
├─────────────────────────────────┤
│ +searchRestaurants(query)       │
│ +searchFoodItems(query)         │
│ +searchRestaurantsIncluding...()│
└────────────────┬────────────────┘
                 △
                 │ implements
                 │
┌─────────────────────────────────────────┐
│    DefaultSearchService                 │
├─────────────────────────────────────────┤
│ -restaurantService: RestaurantService   │
├─────────────────────────────────────────┤
│ +searchRestaurants(query)               │
│ +searchFoodItems(query)                 │
│ +searchRestaurantsIncludingFoodItems()  │
│ -rankRestaurant(result)                 │
│ -rankFood(result)                       │
│ -toSearchResult(restaurant, query)      │
│ -toFoodSearchResult(restaurant, item...)│
│ -normalize(value)                       │
└────────┬────────────────────────────────┘
         │
         │ returns        uses
         │                │
    ┌────▼───────┐    ┌───▼──────────────────┐
    │ SearchResult │    │ RestaurantService    │
    ├─────────────┤    ├──────────────────────┤
    │ restaurantId│    │ +getAllRestaurants() │
    │ name        │    │ +getRestaurant()     │
    │ matchedBy   │    └──────────────────────┘
    └─────────────┘              △
                                 │ uses
         ┌───────────────────────┴─────────────┐
         │                                      │
    ┌────┴──────────────┐              ┌──────┴────────┐
    │   Restaurant      │              │   MenuItem     │
    ├───────────────────┤              ├────────────────┤
    │ restaurantId      │              │ itemId         │
    │ name              │              │ name           │
    │ menu              │              │ price          │
    └───────────────────┘              └────────────────┘
         
     ┌──────────────────────┐
     │ FoodSearchResult     │
     ├──────────────────────┤
     │ itemId               │
     │ itemName             │
     │ restaurantId         │
     │ restaurantName       │
     │ matchedBy            │
     └──────────────────────┘
```

---

## 9. Integration Points

### Upstream Dependencies
- **RestaurantService**: Provides list of all restaurants and their menu items
- **Restaurant Entity**: Provides restaurant metadata and access to menu
- **MenuItem Entity**: Provides food item details

### Downstream Consumers
- **DemoApplication**: Interactive search with mode selection (restaurant/food)
- **Future Modules**: Can consume SearchService to integrate discovery into their workflows

### Data Flow
1. **Initialization**: DefaultSearchService receives RestaurantService dependency via constructor injection
2. **Query Processing**: User provides query string; service normalizes it
3. **Restaurant Discovery**: Service iterates through all restaurants, applies matching rules
4. **Food Discovery**: Service iterates through all restaurants' menus, applies matching rules
5. **Result Composition**: Results are ranked and sorted according to rules
6. **Output**: User receives SearchResult or FoodSearchResult records

---

## 10. Assumptions and Design Decisions

- **Read-Only**: Search module does not mutate restaurant or menu data.
- **Data Freshness**: Results reflect current state of RestaurantService implementation.
- **Memory-Based**: Current implementation (with InMemoryRestaurantRepository) is suitable for small datasets; scalability may require indexing for large datasets.
- **Case Preservation**: Original casing of entity names is preserved in results; matching is case-insensitive.
- **Determinism**: Given identical inputs and data, results are always identical (no randomization).
- **Cardinality**: Restaurant-name matches guarantee one result per restaurant; food matches can return multiple items per restaurant.

---

## 11. Suggested Extensions

1. **Ranking Weights**: Add user ratings, distance, or popularity as ranking factors without breaking the interface.
2. **Fuzzy Matching**: Support typo tolerance via edit-distance algorithms.
3. **Filtering**: Add filters by restaurant category, cuisine, price range, etc.
4. **Pagination**: Implement offset/limit for large result sets.
5. **Analytics**: Track popular searches and user click-through rates.
6. **Caching**: Cache results of frequent queries for performance.
7. **Advanced Sorting**: Support sort-order selection (e.g., by popularity, distance, price).

---

## 12. Compliance Checklist

- ✅ Code follows clean architecture principles
- ✅ Service exposes clear contract (interface)
- ✅ All requirements from SEARCH_DISCOVERY.md are implemented
- ✅ 20 unit tests, all passing
- ✅ Case-insensitive matching verified
- ✅ Deterministic ranking and tie-breaking verified
- ✅ Null/blank query handling verified
- ✅ Integration with RestaurantService verified
- ✅ Interactive demo with mode selection working
- ✅ Food item discovery with restaurant context working

---

**Report Generated**: April 17, 2026  
**Status**: Implementation Complete and Tested
