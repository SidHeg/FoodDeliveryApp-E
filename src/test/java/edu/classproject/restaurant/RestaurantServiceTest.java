package edu.classproject.restaurant;

import edu.classproject.common.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RestaurantServiceTest {

    private RestaurantService restaurantService;
    private RestaurantRepository restaurantRepository;

    @BeforeEach
    void setUp() {
        restaurantRepository = new InMemoryRestaurantRepository();
        restaurantService = new DefaultRestaurantService(restaurantRepository);
    }

    // -------------------- RESTAURANT TESTS --------------------

    @Test
    void testCreateRestaurant() {
        Restaurant restaurant = restaurantService.createRestaurant("The Burger Place");
        assertNotNull(restaurant);
        assertEquals("The Burger Place", restaurant.name());
        assertTrue(restaurant.restaurantId().startsWith("RST-"));
    }

    @Test
    void testCreateRestaurantWithEmptyName() {
        assertThrows(IllegalArgumentException.class, () ->
                restaurantService.createRestaurant("")
        );
    }

    @Test
    void testCreateRestaurantWithNullName() {
        assertThrows(IllegalArgumentException.class, () ->
                restaurantService.createRestaurant(null)
        );
    }

    @Test
    void testGetRestaurant() {
        Restaurant created = restaurantService.createRestaurant("Pizza Palace");
        Restaurant retrieved = restaurantService.getRestaurant(created.restaurantId());
        assertEquals(created.restaurantId(), retrieved.restaurantId());
        assertEquals("Pizza Palace", retrieved.name());
    }

    @Test
    void testGetMissingRestaurant() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> restaurantService.getRestaurant("RST-nonexistent")
        );
        assertEquals("Restaurant not found: RST-nonexistent", exception.getMessage());
    }

    @Test
    void testGetAllRestaurants() {
        restaurantService.createRestaurant("Restaurant A");
        restaurantService.createRestaurant("Restaurant B");
        restaurantService.createRestaurant("Restaurant C");

        List<Restaurant> all = restaurantService.getAllRestaurants();
        assertEquals(3, all.size());
    }

    // -------------------- MENU ITEM CREATE TESTS --------------------

    @Test
    void testAddMenuItem() {
        Restaurant restaurant = restaurantService.createRestaurant("Sushi House");
        MenuItem item = restaurantService.addMenuItem(
                restaurant.restaurantId(),
                "California Roll",
                Money.of(12.99)
        );

        assertNotNull(item);
        assertEquals("California Roll", item.name());
        assertEquals(Money.of(12.99), item.price());
        assertTrue(item.itemId().startsWith("ITM-"));
    }

    @Test
    void testAddMenuItemWithPositivePrice() {
        Restaurant restaurant = restaurantService.createRestaurant("Taco Bell");
        MenuItem item = restaurantService.addMenuItem(
                restaurant.restaurantId(),
                "Tacos",
                Money.of(0.01)
        );
        assertEquals(Money.of(0.01), item.price());
    }

    @Test
    void testAddMenuItemWithNegativePrice() {
        Restaurant restaurant = restaurantService.createRestaurant("Bad Restaurant");
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> restaurantService.addMenuItem(
                        restaurant.restaurantId(),
                        "Item",
                        Money.of(-5.00)
                )
        );
        assertEquals("Menu item price must be positive", exception.getMessage());
    }

    @Test
    void testAddMenuItemWithZeroPrice() {
        Restaurant restaurant = restaurantService.createRestaurant("Free Food");
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> restaurantService.addMenuItem(
                        restaurant.restaurantId(),
                        "Item",
                        Money.of(0.00)
                )
        );
        assertEquals("Menu item price must be positive", exception.getMessage());
    }

    @Test
    void testAddMenuItemWithEmptyName() {
        Restaurant restaurant = restaurantService.createRestaurant("Test");

        assertThrows(IllegalArgumentException.class, () ->
                restaurantService.addMenuItem(
                        restaurant.restaurantId(),
                        "",
                        Money.of(10)
                )
        );
    }

    @Test
    void testAddMenuItemWithNullName() {
        Restaurant restaurant = restaurantService.createRestaurant("Test");

        assertThrows(IllegalArgumentException.class, () ->
                restaurantService.addMenuItem(
                        restaurant.restaurantId(),
                        null,
                        Money.of(10)
                )
        );
    }

    @Test
    void testAddMenuItemToMissingRestaurant() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> restaurantService.addMenuItem(
                        "RST-missing",
                        "Item",
                        Money.of(10.00)
                )
        );
        assertEquals("Restaurant not found: RST-missing", exception.getMessage());
    }

    // -------------------- MENU RETRIEVAL TESTS --------------------

    @Test
    void testGetMenuItem() {
        Restaurant restaurant = restaurantService.createRestaurant("Pasta Place");
        MenuItem added = restaurantService.addMenuItem(
                restaurant.restaurantId(),
                "Spaghetti",
                Money.of(15.00)
        );

        MenuItem retrieved = restaurantService.getMenuItem(
                restaurant.restaurantId(),
                added.itemId()
        );
        assertEquals(added.itemId(), retrieved.itemId());
        assertEquals("Spaghetti", retrieved.name());
    }

    @Test
    void testGetMissingMenuItem() {
        Restaurant restaurant = restaurantService.createRestaurant("Empty Restaurant");
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> restaurantService.getMenuItem(
                        restaurant.restaurantId(),
                        "ITM-missing"
                )
        );
        assertEquals("Menu item not found: ITM-missing", exception.getMessage());
    }

    @Test
    void testGetMenuItemFromMissingRestaurant() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> restaurantService.getMenuItem(
                        "RST-missing",
                        "ITM-missing"
                )
        );
        assertEquals("Restaurant not found: RST-missing", exception.getMessage());
    }

    @Test
    void testGetMenu() {
        Restaurant restaurant = restaurantService.createRestaurant("MenuTest");

        restaurantService.addMenuItem(restaurant.restaurantId(), "Item1", Money.of(5));
        restaurantService.addMenuItem(restaurant.restaurantId(), "Item2", Money.of(10));

        List<MenuItem> menu = restaurantService.getMenu(restaurant.restaurantId());

        assertEquals(2, menu.size());
    }

    // -------------------- UPDATE TESTS --------------------

    @Test
    void testUpdateMenuItem() {
        Restaurant restaurant = restaurantService.createRestaurant("Steakhouse");
        MenuItem item = restaurantService.addMenuItem(
                restaurant.restaurantId(),
                "Steak",
                Money.of(25.00)
        );

        MenuItem updated = restaurantService.updateMenuItem(
                restaurant.restaurantId(),
                item.itemId(),
                "Premium Steak",
                Money.of(35.00)
        );

        assertEquals(item.itemId(), updated.itemId());
        assertEquals("Premium Steak", updated.name());
        assertEquals(Money.of(35.00), updated.price());
    }

    @Test
    void testUpdateMenuItemWithInvalidPrice() {
        Restaurant restaurant = restaurantService.createRestaurant("Restaurant");
        MenuItem item = restaurantService.addMenuItem(
                restaurant.restaurantId(),
                "Item",
                Money.of(10.00)
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> restaurantService.updateMenuItem(
                        restaurant.restaurantId(),
                        item.itemId(),
                        "Item",
                        Money.of(-10.00)
                )
        );
        assertEquals("Menu item price must be positive", exception.getMessage());
    }

    @Test
    void testUpdateMissingMenuItem() {
        Restaurant restaurant = restaurantService.createRestaurant("Restaurant");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> restaurantService.updateMenuItem(
                        restaurant.restaurantId(),
                        "ITM-missing",
                        "Item",
                        Money.of(10.00)
                )
        );
        assertEquals("Menu item not found: ITM-missing", exception.getMessage());
    }

    @Test
    void testUpdateMenuItemInWrongRestaurant() {
        Restaurant r1 = restaurantService.createRestaurant("R1");
        Restaurant r2 = restaurantService.createRestaurant("R2");

        MenuItem item = restaurantService.addMenuItem(
                r1.restaurantId(),
                "Item",
                Money.of(10)
        );

        assertThrows(IllegalArgumentException.class, () ->
                restaurantService.updateMenuItem(
                        r2.restaurantId(),
                        item.itemId(),
                        "Updated",
                        Money.of(20)
                )
        );
    }

    // -------------------- DELETE TESTS --------------------

    @Test
    void testDeleteMenuItem() {
        Restaurant restaurant = restaurantService.createRestaurant("Diner");
        MenuItem item = restaurantService.addMenuItem(
                restaurant.restaurantId(),
                "Burger",
                Money.of(8.99)
        );

        restaurantService.deleteMenuItem(restaurant.restaurantId(), item.itemId());

        assertThrows(IllegalArgumentException.class, () ->
                restaurantService.getMenuItem(restaurant.restaurantId(), item.itemId())
        );
    }

    @Test
    void testDeleteMissingMenuItem() {
        Restaurant restaurant = restaurantService.createRestaurant("Restaurant");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> restaurantService.deleteMenuItem(
                        restaurant.restaurantId(),
                        "ITM-missing"
                )
        );
        assertEquals("Menu item not found: ITM-missing", exception.getMessage());
    }

    @Test
    void testDeleteMenuItemFromWrongRestaurant() {
        Restaurant r1 = restaurantService.createRestaurant("R1");
        Restaurant r2 = restaurantService.createRestaurant("R2");

        MenuItem item = restaurantService.addMenuItem(
                r1.restaurantId(),
                "Item",
                Money.of(10)
        );

        assertThrows(IllegalArgumentException.class, () ->
                restaurantService.deleteMenuItem(
                        r2.restaurantId(),
                        item.itemId()
                )
        );
    }

    // -------------------- MULTIPLE ITEMS --------------------

    @Test
    void testMultipleMenuItems() {
        Restaurant restaurant = restaurantService.createRestaurant("Multi Menu Restaurant");

        MenuItem item1 = restaurantService.addMenuItem(
                restaurant.restaurantId(),
                "Appetizer",
                Money.of(5.00)
        );
        MenuItem item2 = restaurantService.addMenuItem(
                restaurant.restaurantId(),
                "Main Course",
                Money.of(20.00)
        );
        MenuItem item3 = restaurantService.addMenuItem(
                restaurant.restaurantId(),
                "Dessert",
                Money.of(8.00)
        );

        Restaurant fetched = restaurantService.getRestaurant(restaurant.restaurantId());

        assertEquals(3, fetched.menu().size());
        assertEquals(Money.of(5.00), fetched.getMenuItem(item1.itemId()).price());
        assertEquals(Money.of(20.00), fetched.getMenuItem(item2.itemId()).price());
        assertEquals(Money.of(8.00), fetched.getMenuItem(item3.itemId()).price());
    }
}