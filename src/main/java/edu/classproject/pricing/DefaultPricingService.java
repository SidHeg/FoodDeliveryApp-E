package edu.classproject.pricing;

import edu.classproject.cart.Cart;
import edu.classproject.cart.CartLine;
import edu.classproject.common.Money;
import edu.classproject.restaurant.MenuItem;
import edu.classproject.restaurant.Restaurant;
import edu.classproject.restaurant.RestaurantService;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;

/**
 * Default implementation of PricingService.
 * 
 * <p>Pricing Rules (configurable in future versions):
 * <ul>
 *   <li>Tax Rate: 5% of subtotal</li>
 *   <li>Delivery Fee: $5.00 (fixed, waived for empty carts)</li>
 *   <li>Supported Coupons: SAVE10 (10%), SAVE15 (15%), SAVE20 (20%)</li>
 * </ul>
 * 
 * <p><b>Rounding Policy:</b> All monetary calculations delegate to the Money value object,
 * which enforces HALF_UP rounding to 2 decimal places. This ensures consistent currency
 * representation across all pricing operations.
 * 
 * <p><b>Performance:</b> Restaurant lookup is performed once per calculation to minimize
 * service calls.
 * 
 * <p>Invalid coupon codes return zero discount without throwing exceptions.
 */
public class DefaultPricingService implements PricingService {
    private static final BigDecimal TAX_RATE = new BigDecimal("0.05"); // 5% tax (configurable)
    private static final Money DELIVERY_FEE = Money.of(5.00); // Fixed delivery fee (configurable)
    
    private final RestaurantService restaurantService;
    
    // Immutable coupon discount map for thread-safety and clarity
    private final Map<String, BigDecimal> couponDiscounts = Map.of(
        "SAVE10", new BigDecimal("0.10"),  // 10% discount
        "SAVE15", new BigDecimal("0.15"),  // 15% discount
        "SAVE20", new BigDecimal("0.20")   // 20% discount
    );

    public DefaultPricingService(RestaurantService restaurantService) {
        this.restaurantService = Objects.requireNonNull(restaurantService, "RestaurantService cannot be null");
    }

    @Override
    public PriceBreakdown calculate(Cart cart, String couponCode) {
        if (cart == null) {
            throw new IllegalArgumentException("Cart cannot be null");
        }

        // Calculate subtotal (restaurant lookup performed once for efficiency)
        Money subtotal = calculateSubtotal(cart);

        // Calculate delivery fee (waived for empty carts)
        Money deliveryFee = isCartEmpty(subtotal) ? Money.of(0.0) : DELIVERY_FEE;

        // Calculate tax (percentage of subtotal)
        // Note: Money constructor handles HALF_UP rounding to 2 decimal places
        Money tax = calculateTax(subtotal);

        // Calculate discount based on coupon code
        Money discount = calculateDiscount(subtotal, couponCode);

        // Ensure discount doesn't exceed subtotal (business rule)
        if (discount.amount().compareTo(subtotal.amount()) > 0) {
            discount = subtotal;
        }

        // Calculate total: subtotal + deliveryFee + tax - discount
        Money total = calculateTotal(subtotal, deliveryFee, tax, discount);

        return new PriceBreakdown(subtotal, deliveryFee, tax, discount, total);
    }

    /**
     * Calculates the subtotal by summing all cart line items.
     * 
     * <p>Restaurant lookup is performed once per calculation for efficiency.
     * Menu item prices are fetched from the restaurant's menu.
     * 
     * @param cart the shopping cart
     * @return subtotal amount, or Money.of(0.0) if cart is empty
     * @throws IllegalArgumentException if restaurant or menu item is not found
     */
    private Money calculateSubtotal(Cart cart) {
        if (cart.lines() == null || cart.lines().isEmpty()) {
            return Money.of(0.0);
        }

        // Fetch restaurant once for all line items (performance optimization)
        Restaurant restaurant = restaurantService.getRestaurant(cart.restaurantId());
        Money subtotal = Money.of(0.0);

        for (CartLine line : cart.lines()) {
            // Fetch menu item (Restaurant.getMenuItem() validates existence)
            MenuItem menuItem = restaurant.getMenuItem(line.menuItemId());
            
            // Calculate line total: price × quantity
            // Note: Money.multiply() ensures proper rounding
            Money lineTotal = menuItem.price().multiply(line.quantity());
            subtotal = subtotal.add(lineTotal);
        }

        return subtotal;
    }

    /**
     * Calculates tax based on subtotal.
     * 
     * @param subtotal the cart subtotal
     * @return tax amount
     */
    private Money calculateTax(Money subtotal) {
        BigDecimal taxAmount = subtotal.amount().multiply(TAX_RATE);
        return new Money(taxAmount);
    }

    /**
     * Calculates discount based on coupon code.
     * 
     * <p>Invalid or null coupon codes return zero discount without throwing exceptions,
     * allowing the checkout flow to continue gracefully.
     * 
     * @param subtotal the cart subtotal
     * @param couponCode the coupon code (case-insensitive, nullable)
     * @return discount amount, or Money.of(0.0) if coupon is invalid/null
     */
    private Money calculateDiscount(Money subtotal, String couponCode) {
        if (couponCode == null || couponCode.isBlank()) {
            return Money.of(0.0);
        }

        BigDecimal discountRate = couponDiscounts.get(couponCode.toUpperCase());
        if (discountRate == null) {
            // Invalid coupon code - return zero discount without failure (graceful degradation)
            return Money.of(0.0);
        }

        // Apply discount rate to subtotal
        // Note: Money constructor handles HALF_UP rounding to 2 decimal places
        BigDecimal discountAmount = subtotal.amount().multiply(discountRate);
        return new Money(discountAmount);
    }

    /**
     * Calculates the final total amount.
     * 
     * @param subtotal the cart subtotal
     * @param deliveryFee the delivery fee
     * @param tax the tax amount
     * @param discount the discount amount
     * @return total amount
     */
    private Money calculateTotal(Money subtotal, Money deliveryFee, Money tax, Money discount) {
        BigDecimal totalAmount = subtotal.amount()
            .add(deliveryFee.amount())
            .add(tax.amount())
            .subtract(discount.amount());
        return new Money(totalAmount);
    }

    /**
     * Checks if cart is empty based on subtotal.
     * 
     * @param subtotal the cart subtotal
     * @return true if subtotal is zero
     */
    private boolean isCartEmpty(Money subtotal) {
        return subtotal.amount().compareTo(BigDecimal.ZERO) == 0;
    }
}
