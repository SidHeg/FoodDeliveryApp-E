package edu.classproject.search;

import edu.classproject.restaurant.Restaurant;
import edu.classproject.restaurant.RestaurantService;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

public class DefaultSearchService implements SearchService {
    private static final String MATCH_PREFIX = "NAME_PREFIX";
    private static final String MATCH_CONTAINS = "NAME_CONTAINS";
    private static final String MATCH_FOOD_PREFIX = "FOOD_ITEM_PREFIX";
    private static final String MATCH_FOOD_CONTAINS = "FOOD_ITEM_CONTAINS";

    private final RestaurantService restaurantService;

    public DefaultSearchService(RestaurantService restaurantService) {
        this.restaurantService = Objects.requireNonNull(restaurantService, "restaurantService must not be null");
    }

    @Override
    public List<SearchResult> searchRestaurants(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }

        String normalizedQuery = normalize(query);

        Comparator<SearchResult> stableRankComparator = Comparator
            .comparingInt(this::rankRestaurant)
                .thenComparing(SearchResult::restaurantName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(SearchResult::restaurantId);

        Stream<SearchResult> matches = restaurantService.getAllRestaurants().stream()
                .map(restaurant -> toSearchResult(restaurant, normalizedQuery))
                .flatMap(result -> result == null ? Stream.empty() : Stream.of(result));

        return matches
                .sorted(stableRankComparator)
                .toList();
    }

    @Override
    public List<SearchResult> searchRestaurantsIncludingFoodItems(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }

        Comparator<SearchResult> stableRankComparator = Comparator
                .comparingInt(this::rankRestaurant)
                .thenComparing(SearchResult::restaurantName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(SearchResult::restaurantId);

        Map<String, SearchResult> uniqueByRestaurantId = new LinkedHashMap<>();
        for (SearchResult result : searchRestaurants(query)) {
            uniqueByRestaurantId.put(result.restaurantId(), result);
        }

        for (FoodSearchResult result : searchFoodItems(query)) {
            uniqueByRestaurantId.putIfAbsent(
                    result.restaurantId(),
                    new SearchResult(
                            result.restaurantId(),
                            result.restaurantName(),
                            toRestaurantFoodMatch(result.matchedBy())
                    )
            );
        }

        return uniqueByRestaurantId.values().stream()
                .sorted(stableRankComparator)
                .toList();
    }

        @Override
        public List<FoodSearchResult> searchFoodItems(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }

        String normalizedQuery = normalize(query);

        Comparator<FoodSearchResult> stableRankComparator = Comparator
            .comparingInt(this::rankFood)
            .thenComparing(FoodSearchResult::itemName, String.CASE_INSENSITIVE_ORDER)
            .thenComparing(FoodSearchResult::restaurantName, String.CASE_INSENSITIVE_ORDER)
            .thenComparing(FoodSearchResult::restaurantId)
            .thenComparing(FoodSearchResult::itemId);

        Stream<FoodSearchResult> matches = restaurantService.getAllRestaurants().stream()
            .flatMap(restaurant -> restaurant.menu().values().stream()
                .map(menuItem -> toFoodSearchResult(restaurant, menuItem.itemId(), menuItem.name(), normalizedQuery))
                .flatMap(result -> result == null ? Stream.empty() : Stream.of(result)));

        return matches
            .sorted(stableRankComparator)
            .toList();
        }

    private SearchResult toSearchResult(Restaurant restaurant, String normalizedQuery) {
        String name = restaurant.name();
        String normalizedName = normalize(name);

        if (normalizedName.startsWith(normalizedQuery)) {
            return new SearchResult(restaurant.restaurantId(), name, MATCH_PREFIX);
        }

        if (normalizedName.contains(normalizedQuery)) {
            return new SearchResult(restaurant.restaurantId(), name, MATCH_CONTAINS);
        }

        return null;
    }

    private int rankRestaurant(SearchResult result) {
        if (MATCH_PREFIX.equals(result.matchedBy())) {
            return 0;
        }
        if (MATCH_CONTAINS.equals(result.matchedBy())) {
            return 1;
        }
        if (MATCH_FOOD_PREFIX.equals(result.matchedBy())) {
            return 2;
        }
        if (MATCH_FOOD_CONTAINS.equals(result.matchedBy())) {
            return 3;
        }
        return 1;
    }

    private int rankFood(FoodSearchResult result) {
        if (MATCH_PREFIX.equals(result.matchedBy())) {
            return 0;
        }
        return 1;
    }

    private FoodSearchResult toFoodSearchResult(Restaurant restaurant, String itemId, String itemName, String normalizedQuery) {
        String normalizedName = normalize(itemName);

        if (normalizedName.startsWith(normalizedQuery)) {
            return new FoodSearchResult(itemId, itemName, restaurant.restaurantId(), restaurant.name(), MATCH_PREFIX);
        }

        if (normalizedName.contains(normalizedQuery)) {
            return new FoodSearchResult(itemId, itemName, restaurant.restaurantId(), restaurant.name(), MATCH_CONTAINS);
        }

        return null;
    }

    private String toRestaurantFoodMatch(String foodMatchType) {
        if (MATCH_PREFIX.equals(foodMatchType)) {
            return MATCH_FOOD_PREFIX;
        }
        return MATCH_FOOD_CONTAINS;
    }

    private String normalize(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }
}