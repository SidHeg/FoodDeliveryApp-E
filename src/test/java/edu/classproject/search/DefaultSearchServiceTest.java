package edu.classproject.search;

import edu.classproject.common.Money;
import edu.classproject.restaurant.DefaultRestaurantService;
import edu.classproject.restaurant.InMemoryRestaurantRepository;
import edu.classproject.restaurant.Restaurant;
import edu.classproject.restaurant.RestaurantService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultSearchServiceTest {
    private RestaurantService restaurantService;
    private SearchService searchService;

    @BeforeEach
    void setUp() {
        restaurantService = new DefaultRestaurantService(new InMemoryRestaurantRepository());
        searchService = new DefaultSearchService(restaurantService);
    }

    @Test
    void searchRestaurants_shouldMatchCaseInsensitiveAndRankPrefixBeforeContains() {
        Restaurant alphaKitchen = restaurantService.createRestaurant("Alpha Kitchen");
        Restaurant metroAlpha = restaurantService.createRestaurant("Metro Alpha House");

        List<SearchResult> results = searchService.searchRestaurants("ALPHA");

        assertEquals(2, results.size());
        assertEquals(alphaKitchen.restaurantId(), results.get(0).restaurantId());
        assertEquals("NAME_PREFIX", results.get(0).matchedBy());
        assertEquals(metroAlpha.restaurantId(), results.get(1).restaurantId());
        assertEquals("NAME_CONTAINS", results.get(1).matchedBy());
    }

    @Test
    void searchRestaurants_shouldMatchPrefixIgnoringCase() {
        Restaurant alphaKitchen = restaurantService.createRestaurant("Alpha Kitchen");

        List<SearchResult> results = searchService.searchRestaurants("alp");

        assertEquals(1, results.size());
        assertEquals(alphaKitchen.restaurantId(), results.get(0).restaurantId());
        assertEquals("NAME_PREFIX", results.get(0).matchedBy());
    }

    @Test
    void searchRestaurants_shouldMatchContainsIgnoringCase() {
        Restaurant alphaKitchen = restaurantService.createRestaurant("Alpha Kitchen");

        List<SearchResult> results = searchService.searchRestaurants("PHA");

        assertEquals(1, results.size());
        assertEquals(alphaKitchen.restaurantId(), results.get(0).restaurantId());
        assertEquals("NAME_CONTAINS", results.get(0).matchedBy());
    }

    @Test
    void searchRestaurants_shouldReturnStableOrderForSameRank() {
        restaurantService.createRestaurant("Biryani Hub");
        restaurantService.createRestaurant("Burger Point");
        restaurantService.createRestaurant("Bento Bowl");

        List<SearchResult> results = searchService.searchRestaurants("b");

        assertEquals(3, results.size());
        assertEquals("Bento Bowl", results.get(0).restaurantName());
        assertEquals("Biryani Hub", results.get(1).restaurantName());
        assertEquals("Burger Point", results.get(2).restaurantName());
    }

    @Test
    void searchRestaurants_shouldOrderSameNameMatchesByRestaurantId() {
        restaurantService.createRestaurant("Alpha Spot");
        restaurantService.createRestaurant("Alpha Spot");

        List<SearchResult> results = searchService.searchRestaurants("alpha");

        assertEquals(2, results.size());
        assertEquals("Alpha Spot", results.get(0).restaurantName());
        assertEquals("Alpha Spot", results.get(1).restaurantName());
        assertTrue(results.get(0).restaurantId().compareTo(results.get(1).restaurantId()) < 0);
    }

    @Test
    void searchRestaurants_shouldReturnEmptyListWhenNoMatch() {
        restaurantService.createRestaurant("Sushi Corner");

        List<SearchResult> results = searchService.searchRestaurants("pizza");

        assertTrue(results.isEmpty());
    }

    @Test
    void searchRestaurants_shouldReturnEmptyListForNullQuery() {
        restaurantService.createRestaurant("Wrap Station");

        assertTrue(searchService.searchRestaurants(null).isEmpty());
    }

    @Test
    void searchRestaurants_shouldReturnEmptyListForBlankQuery() {
        restaurantService.createRestaurant("Wrap Station");

        assertTrue(searchService.searchRestaurants("   ").isEmpty());
    }

    @Test
    void searchRestaurants_shouldTrimLeadingAndTrailingWhitespace() {
        Restaurant restaurant = restaurantService.createRestaurant("Campus Bites");
        restaurantService.createRestaurant("Downtown Diner");

        List<SearchResult> results = searchService.searchRestaurants("  campus  ");

        assertEquals(1, results.size());
        assertEquals(restaurant.restaurantId(), results.get(0).restaurantId());
        assertEquals("NAME_PREFIX", results.get(0).matchedBy());
    }

    @Test
    void searchRestaurants_shouldMarkPrefixMatchesWithNamePrefix() {
        Restaurant restaurant = restaurantService.createRestaurant("Campus Bites");

        List<SearchResult> results = searchService.searchRestaurants("campus");

        assertEquals(1, results.size());
        assertEquals(restaurant.restaurantId(), results.get(0).restaurantId());
        assertEquals("NAME_PREFIX", results.get(0).matchedBy());
    }

    @Test
    void searchRestaurants_shouldMarkContainsMatchesWithNameContains() {
        Restaurant restaurant = restaurantService.createRestaurant("Downtown Campus Bites");

        List<SearchResult> results = searchService.searchRestaurants("campus");

        assertEquals(1, results.size());
        assertEquals(restaurant.restaurantId(), results.get(0).restaurantId());
        assertEquals("NAME_CONTAINS", results.get(0).matchedBy());
    }

    @Test
    void searchRestaurantsIncludingFoodItems_shouldReturnRestaurantFromFoodMatch() {
        Restaurant restaurant = restaurantService.createRestaurant("Campus Bites");
        restaurantService.addMenuItem(restaurant.restaurantId(), "Chicken Biryani", Money.of(11.0));

        List<SearchResult> results = searchService.searchRestaurantsIncludingFoodItems("biryani");

        assertEquals(1, results.size());
        assertEquals("Campus Bites", results.get(0).restaurantName());
        assertEquals("FOOD_ITEM_CONTAINS", results.get(0).matchedBy());
    }

    @Test
    void searchRestaurantsIncludingFoodItems_shouldNotDuplicateWhenRestaurantAndFoodBothMatch() {
        Restaurant restaurant = restaurantService.createRestaurant("Burger Barn");
        restaurantService.addMenuItem(restaurant.restaurantId(), "Burger Deluxe", Money.of(12.0));

        List<SearchResult> results = searchService.searchRestaurantsIncludingFoodItems("burger");

        assertEquals(1, results.size());
        assertEquals("Burger Barn", results.get(0).restaurantName());
        assertEquals("NAME_PREFIX", results.get(0).matchedBy());
    }

    @Test
    void searchFoodItems_shouldReturnEmptyListForNullOrBlankQuery() {
        assertTrue(searchService.searchFoodItems(null).isEmpty());
        assertTrue(searchService.searchFoodItems("   ").isEmpty());
    }

    @Test
    void searchFoodItems_shouldMatchCaseInsensitiveAndRankPrefixBeforeContains() {
        Restaurant restaurant = restaurantService.createRestaurant("Campus Bites");
        restaurantService.addMenuItem(restaurant.restaurantId(), "Burger", Money.of(8.0));
        restaurantService.addMenuItem(restaurant.restaurantId(), "Cheese Burger", Money.of(9.0));

        List<FoodSearchResult> results = searchService.searchFoodItems("BURGER");

        assertEquals(2, results.size());
        assertEquals("Burger", results.get(0).itemName());
        assertEquals("NAME_PREFIX", results.get(0).matchedBy());
        assertEquals("Cheese Burger", results.get(1).itemName());
        assertEquals("NAME_CONTAINS", results.get(1).matchedBy());
    }

    @Test
    void searchFoodItems_shouldReturnMatchingRestaurantWithItem() {
        Restaurant firstRestaurant = restaurantService.createRestaurant("Campus Bites");
        Restaurant secondRestaurant = restaurantService.createRestaurant("Downtown Eats");
        restaurantService.addMenuItem(firstRestaurant.restaurantId(), "Paneer Wrap", Money.of(7.0));
        restaurantService.addMenuItem(secondRestaurant.restaurantId(), "Paneer Wrap", Money.of(7.5));

        List<FoodSearchResult> results = searchService.searchFoodItems("paneer");

        assertEquals(2, results.size());
        assertEquals("Paneer Wrap", results.get(0).itemName());
        assertEquals("Campus Bites", results.get(0).restaurantName());
        assertEquals("Paneer Wrap", results.get(1).itemName());
        assertEquals("Downtown Eats", results.get(1).restaurantName());
    }

    @Test
    void searchFoodItems_shouldReturnStableOrderForSameRank() {
        Restaurant restaurant = restaurantService.createRestaurant("Campus Bites");
        restaurantService.addMenuItem(restaurant.restaurantId(), "Biryani", Money.of(10.0));
        restaurantService.addMenuItem(restaurant.restaurantId(), "Burger", Money.of(8.0));
        restaurantService.addMenuItem(restaurant.restaurantId(), "Bento", Money.of(9.0));

        List<FoodSearchResult> results = searchService.searchFoodItems("b");

        assertEquals(3, results.size());
        assertEquals("Bento", results.get(0).itemName());
        assertEquals("Biryani", results.get(1).itemName());
        assertEquals("Burger", results.get(2).itemName());
    }

    @Test
    void searchFoodItems_shouldTrimQueryAndReturnContainsMatches() {
        Restaurant restaurant = restaurantService.createRestaurant("Campus Bites");
        restaurantService.addMenuItem(restaurant.restaurantId(), "Chicken Biryani", Money.of(11.0));

        List<FoodSearchResult> results = searchService.searchFoodItems("  biryani  ");

        assertEquals(1, results.size());
        assertEquals("Chicken Biryani", results.get(0).itemName());
        assertEquals("NAME_CONTAINS", results.get(0).matchedBy());
    }
     
    @Test
    void searchFoodItems_shouldReturnEmptyListWhenNoFoodMatches() {
        Restaurant restaurant = restaurantService.createRestaurant("Campus Bites");
        restaurantService.addMenuItem(restaurant.restaurantId(), "Burger", Money.of(8.0));

        List<FoodSearchResult> results = searchService.searchFoodItems("ramen");

        assertTrue(results.isEmpty());
    }
}