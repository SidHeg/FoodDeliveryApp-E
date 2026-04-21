package edu.classproject.search;

public record FoodSearchResult(
        String itemId,
        String itemName,
        String restaurantId,
        String restaurantName,
        String matchedBy
) {
}
