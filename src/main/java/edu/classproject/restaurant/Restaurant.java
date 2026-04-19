package edu.classproject.restaurant;

import java.util.*;

public class Restaurant {
    private final String restaurantId;
    private final String name;
    private final Map<String, MenuItem> menuById = new HashMap<>();

    public Restaurant(String restaurantId, String name) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Restaurant name cannot be empty");
        }

        this.restaurantId = restaurantId;
        this.name = name;
    }

    public String restaurantId() {
        return restaurantId;
    }

    public String name() {
        return name;
    }

    public void addMenuItem(MenuItem item) {
        menuById.put(item.itemId(), item);
    }

    public MenuItem getMenuItem(String itemId) {
        MenuItem item = menuById.get(itemId);
        if (item == null) {
            throw new IllegalArgumentException("Menu item not found: " + itemId);
        }
        return item;
    }

    public void updateMenuItem(String itemId, MenuItem updatedItem) {
        if (!menuById.containsKey(itemId)) {
            throw new IllegalArgumentException("Menu item not found: " + itemId);
        }
        menuById.put(itemId, updatedItem);
    }

    public void deleteMenuItem(String itemId) {
        if (!menuById.containsKey(itemId)) {
            throw new IllegalArgumentException("Menu item not found: " + itemId);
        }
        menuById.remove(itemId);
    }

    // ✅ IMPORTANT FIX: return List instead of Map
    public List<MenuItem> menu() {
        return new ArrayList<>(menuById.values());
    }
}