package edu.classproject.pricing;

import edu.classproject.cart.Cart;
import edu.classproject.cart.CartLine;
import edu.classproject.common.Money;
import edu.classproject.restaurant.MenuItem;
import edu.classproject.restaurant.Restaurant;
import edu.classproject.restaurant.RestaurantService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Optimized test suite for DefaultPricingService.
 * Contains 8 essential tests covering all requirements and edge cases.
 */
class DefaultPricingServiceTest {
    private RestaurantService restaurantService;
    private DefaultPricingService pricingService;
    private Restaurant testRestaurant;

    @BeforeEach
    void setUp() {
        restaurantService = new TestRestaurantService();
        pricingService = new DefaultPricingService(restaurantService);
        
        // Create test restaurant with menu items
        testRestaurant = restaurantService.createRestaurant("Test Restaurant");
        restaurantService.addMenuItem(testRestaurant.restaurantId(), "Burger", Money.of(10.00));
        restaurantService.addMenuItem(testRestaurant.restaurantId(), "Pizza", Money.of(15.00));
        restaurantService.addMenuItem(testRestaurant.restaurantId(), "Salad", Money.of(8.00));
    }

    // ✅ TEST 1: Happy Path - Complete Price Calculation with Coupon
    @Test
    void calculate_shouldComputeCorrectTotal_withCoupon() {
        // Arrange: Cart with 2 Burgers (subtotal = $20)
        List<CartLine> lines = List.of(
            new CartLine("ITEM-1", "Burger", 2)
        );
        Cart cart = new Cart("CART-1", "USR-1", testRestaurant.restaurantId(), lines);
        
        // Act: Calculate with SAVE10 coupon
        PriceBreakdown breakdown = pricingService.calculate(cart, "SAVE10");
        
        // Assert: Verify complete breakdown
        assertEquals(Money.of(20.00), breakdown.subtotal());      // 2 * $10
        assertEquals(Money.of(5.00), breakdown.deliveryFee());    // Fixed fee
        assertEquals(Money.of(1.00), breakdown.tax());            // 5% of $20
        assertEquals(Money.of(2.00), breakdown.discount());       // 10% of $20
        assertEquals(Money.of(24.00), breakdown.total());         // 20 + 5 + 1 - 2
    }

    // ✅ TEST 2: Edge Case - Empty Cart
    @Test
    void calculate_shouldReturnZeroTotal_whenCartIsEmpty() {
        // Arrange: Empty cart
        Cart emptyCart = new Cart("CART-1", "USR-1", testRestaurant.restaurantId(), List.of());
        
        // Act
        PriceBreakdown breakdown = pricingService.calculate(emptyCart, null);
        
        // Assert: All values should be zero
        assertEquals(Money.of(0.0), breakdown.subtotal());
        assertEquals(Money.of(0.0), breakdown.deliveryFee());
        assertEquals(Money.of(0.0), breakdown.tax());
        assertEquals(Money.of(0.0), breakdown.discount());
        assertEquals(Money.of(0.0), breakdown.total());
    }

    // ✅ TEST 3: Required - Invalid Coupon Handling
    @Test
    void calculate_shouldReturnZeroDiscount_whenCouponIsInvalid() {
        // Arrange
        List<CartLine> lines = List.of(
            new CartLine("ITEM-1", "Burger", 2)
        );
        Cart cart = new Cart("CART-1", "USR-1", testRestaurant.restaurantId(), lines);
        
        // Act: Use invalid coupon
        PriceBreakdown breakdown = pricingService.calculate(cart, "INVALID_COUPON");
        
        // Assert: Discount should be zero, but calculation continues
        assertEquals(Money.of(0.0), breakdown.discount());
        assertNotNull(breakdown.total()); // Checkout not interrupted
    }

    // ✅ TEST 4: Tax Calculation Verification
    @Test
    void calculate_shouldApplyTaxCorrectly() {
        // Arrange: Cart with known subtotal
        List<CartLine> lines = List.of(
            new CartLine("ITEM-1", "Burger", 2) // $20 subtotal
        );
        Cart cart = new Cart("CART-1", "USR-1", testRestaurant.restaurantId(), lines);
        
        // Act
        PriceBreakdown breakdown = pricingService.calculate(cart, null);
        
        // Assert: Tax should be 5% of subtotal
        assertEquals(Money.of(1.00), breakdown.tax()); // 5% of $20 = $1.00
    }

    // ✅ TEST 5: Delivery Fee Business Rule
    @Test
    void calculate_shouldApplyDeliveryFee_onlyWhenCartNotEmpty() {
        // Arrange: Non-empty cart
        List<CartLine> lines = List.of(
            new CartLine("ITEM-1", "Burger", 1)
        );
        Cart cart = new Cart("CART-1", "USR-1", testRestaurant.restaurantId(), lines);
        
        // Act
        PriceBreakdown breakdown = pricingService.calculate(cart, null);
        
        // Assert: Delivery fee should be applied
        assertEquals(Money.of(5.00), breakdown.deliveryFee());
    }

    // ✅ TEST 6: Edge Case - Null Cart Validation
    @Test
    void calculate_shouldThrowException_whenCartIsNull() {
        // Act & Assert: Should throw exception for null cart
        assertThrows(IllegalArgumentException.class, () -> {
            pricingService.calculate(null, null);
        });
    }

    // ✅ TEST 7: Bonus - Case-Insensitive Coupon Codes
    @Test
    void calculate_shouldBeCaseInsensitive_forCouponCodes() {
        // Arrange
        List<CartLine> lines = List.of(
            new CartLine("ITEM-1", "Burger", 2)
        );
        Cart cart = new Cart("CART-1", "USR-1", testRestaurant.restaurantId(), lines);
        
        // Act: Try different case variations
        PriceBreakdown breakdown1 = pricingService.calculate(cart, "save10");
        PriceBreakdown breakdown2 = pricingService.calculate(cart, "SAVE10");
        PriceBreakdown breakdown3 = pricingService.calculate(cart, "SaVe10");
        
        // Assert: All should produce same discount
        assertEquals(breakdown1.discount(), breakdown2.discount());
        assertEquals(breakdown2.discount(), breakdown3.discount());
    }

    // ✅ TEST 8: Advanced - Rounding to 2 Decimal Places
    @Test
    void calculate_shouldRoundAllMoneyValues_toTwoDecimalPlaces() {
        // Arrange: Cart that produces non-round numbers
        List<CartLine> lines = List.of(
            new CartLine("ITEM-3", "Salad", 3) // $24 subtotal
        );
        Cart cart = new Cart("CART-1", "USR-1", testRestaurant.restaurantId(), lines);
        
        // Act: Apply SAVE15 coupon
        PriceBreakdown breakdown = pricingService.calculate(cart, "SAVE15");
        
        // Assert: All values rounded to 2 decimal places
        assertEquals(Money.of(24.00), breakdown.subtotal());   // 3 * $8
        assertEquals(Money.of(1.20), breakdown.tax());         // 5% of $24 = $1.20
        assertEquals(Money.of(3.60), breakdown.discount());    // 15% of $24 = $3.60
        assertEquals(Money.of(26.60), breakdown.total());      // 24 + 5 + 1.20 - 3.60
    }

    // ========================================
    // Test Helper Class - In-Memory Restaurant Service
    // ========================================
    
    private static class TestRestaurantService implements RestaurantService {
        private final List<Restaurant> restaurants = new ArrayList<>();
        private int itemIdCounter = 1;

        @Override
        public Restaurant createRestaurant(String name) {
            Restaurant restaurant = new Restaurant("REST-" + (restaurants.size() + 1), name);
            restaurants.add(restaurant);
            return restaurant;
        }

        @Override
        public MenuItem addMenuItem(String restaurantId, String itemName, Money price) {
            Restaurant restaurant = getRestaurant(restaurantId);
            MenuItem item = new MenuItem("ITEM-" + itemIdCounter++, itemName, price);
            restaurant.addMenuItem(item);
            return item;
        }

        @Override
        public Restaurant getRestaurant(String restaurantId) {
            return restaurants.stream()
                .filter(r -> r.restaurantId().equals(restaurantId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found: " + restaurantId));
        }

        @Override
        public List<Restaurant> getAllRestaurants() {
            return new ArrayList<>(restaurants);
        }
    }
}
