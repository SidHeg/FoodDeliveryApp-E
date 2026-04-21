package edu.classproject.bootstrap;

import edu.classproject.common.Money;
import edu.classproject.restaurant.DefaultRestaurantService;
import edu.classproject.restaurant.InMemoryRestaurantRepository;
import edu.classproject.restaurant.Restaurant;
import edu.classproject.restaurant.RestaurantService;
import edu.classproject.search.DefaultSearchService;
import edu.classproject.search.FoodSearchResult;
import edu.classproject.search.SearchResult;
import edu.classproject.search.SearchService;

import java.util.List;
import java.util.Scanner;

public class DemoApplication {
    public static void main(String[] args) {
        String defaultQuery = (args != null && args.length > 0 && args[0] != null)
                ? args[0]
                : "campus";

        RestaurantService restaurantService = new DefaultRestaurantService(new InMemoryRestaurantRepository());
        SearchService searchService = new DefaultSearchService(restaurantService);

        Restaurant campusBites = restaurantService.createRestaurant("Campus Bites");
        Restaurant downtownCampusBites = restaurantService.createRestaurant("Downtown Campus Bites");
        Restaurant campusCurryHouse = restaurantService.createRestaurant("Campus Curry House");
        Restaurant burgerCampusCorner = restaurantService.createRestaurant("Burger Campus Corner");
        Restaurant theCampusGrill = restaurantService.createRestaurant("The Campus Grill");
        Restaurant bistroCentral = restaurantService.createRestaurant("Bistro Central");

        restaurantService.addMenuItem(campusBites.restaurantId(), "Chicken Biryani", Money.of(12.50));
        restaurantService.addMenuItem(campusBites.restaurantId(), "Veg Burger", Money.of(8.00));
        restaurantService.addMenuItem(downtownCampusBites.restaurantId(), "Paneer Wrap", Money.of(7.50));
        restaurantService.addMenuItem(campusCurryHouse.restaurantId(), "Butter Chicken", Money.of(11.00));
        restaurantService.addMenuItem(campusCurryHouse.restaurantId(), "Chicken Tikka", Money.of(10.00));
        restaurantService.addMenuItem(burgerCampusCorner.restaurantId(), "Cheese Burger", Money.of(9.25));
        restaurantService.addMenuItem(theCampusGrill.restaurantId(), "Grilled Sandwich", Money.of(6.75));
        restaurantService.addMenuItem(bistroCentral.restaurantId(), "Pasta Alfredo", Money.of(10.50));

        try (Scanner scanner = new Scanner(System.in)) {
            String mode = resolveMode(args, scanner);
            String searchQuery = resolveQuery(args, defaultQuery, scanner);

            if ("food".equalsIgnoreCase(mode)) {
                runFoodSearch(searchService, searchQuery);
            } else {
                runRestaurantSearch(searchService, searchQuery, scanner);
            }
        }
    }

    private static void runRestaurantSearch(SearchService searchService, String searchQuery, Scanner scanner) {
        System.out.println("\nRestaurant search results for '" + searchQuery + "':");
        List<SearchResult> searchResults = searchService.searchRestaurants(searchQuery);

        if (searchResults.isEmpty()) {
            System.out.println("- No restaurants found");
            System.out.println("Showing food-item matches for the same query:");
            printFoodResults(searchService.searchFoodItems(searchQuery));
            return;
        }

        int position = 1;
        for (SearchResult result : searchResults) {
            System.out.println(position + ". " + result.restaurantName() + " [" + result.matchedBy() + "]");
            position++;
        }

        System.out.println("\nDo you also want to search food items? (yes/no)");
        String answer = scanner.hasNextLine() ? scanner.nextLine() : "no";
        if (isYes(answer)) {
            System.out.println("Enter food query (press Enter to reuse restaurant query):");
            String foodQuery = searchQuery;
            if (scanner.hasNextLine()) {
                String typedFoodQuery = scanner.nextLine();
                if (!typedFoodQuery.isBlank()) {
                    foodQuery = typedFoodQuery;
                }
            }
            printFoodResults(searchService.searchFoodItems(foodQuery));
        }
    }

    private static void runFoodSearch(SearchService searchService, String searchQuery) {
        System.out.println("\nFood search results for '" + searchQuery + "':");
        printFoodResults(searchService.searchFoodItems(searchQuery));
    }

    private static String resolveMode(String[] args, Scanner scanner) {
        if (args != null && args.length > 1 && args[1] != null && !args[1].isBlank()) {
            String modeFromArgs = args[1].trim().toLowerCase();
            if ("food".equals(modeFromArgs) || "restaurant".equals(modeFromArgs)) {
                return modeFromArgs;
            }
        }

        System.out.println("Choose search type: restaurant or food");
        if (scanner.hasNextLine()) {
            String typedMode = scanner.nextLine().trim().toLowerCase();
            if ("food".equals(typedMode)) {
                return "food";
            }
        }
        return "restaurant";
    }

    private static String resolveQuery(String[] args, String defaultQuery, Scanner scanner) {
        if (args != null && args.length > 0 && args[0] != null && !args[0].isBlank()) {
            return args[0];
        }

        System.out.println("Enter search query:");
        if (scanner.hasNextLine()) {
            String typedQuery = scanner.nextLine();
            if (!typedQuery.isBlank()) {
                return typedQuery;
            }
        }
        return defaultQuery;
    }

    private static boolean isYes(String value) {
        return "yes".equalsIgnoreCase(value) || "y".equalsIgnoreCase(value);
    }

    private static void printFoodResults(List<FoodSearchResult> foodResults) {
        System.out.println("\nFood results:");
        if (foodResults.isEmpty()) {
            System.out.println("- No food items found");
            return;
        }

        int position = 1;
        for (FoodSearchResult result : foodResults) {
            System.out.println(position + ". " + result.itemName()
                    + " @ " + result.restaurantName()
                    + " [" + result.matchedBy() + "]");
            position++;
        }
    }
}
