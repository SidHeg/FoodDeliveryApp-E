package edu.classproject.restaurant;

import edu.classproject.common.Money;
import java.util.List;

public interface RestaurantService {
    Restaurant createRestaurant(String name);

    MenuItem addMenuItem(String restaurantId, String itemName, Money price);

    MenuItem updateMenuItem(String restaurantId, String itemId, String itemName, Money price);

    void deleteMenuItem(String restaurantId, String itemId);

    MenuItem getMenuItem(String restaurantId, String itemId);

    // ✅ ADD THIS
    List<MenuItem> getMenu(String restaurantId);

    Restaurant getRestaurant(String restaurantId);

    List<Restaurant> getAllRestaurants();
}