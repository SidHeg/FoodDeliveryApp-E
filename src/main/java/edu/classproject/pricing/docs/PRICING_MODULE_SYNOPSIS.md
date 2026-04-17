# OOAD Mini Project - Pricing and Promotions

## Team Details: TEAM 8 - TEAM SMASHER

- **SAMEER** - PES1UG23AM264
- **SANJEEV RAO** - PES1UG23AM271
- **PUNEETH YK** - PES1UG24AM811
- **Rohit** - PES1UG23AM243

**Package:** `edu.classproject.pricing`

---

## 1. Executive Summary

The Pricing and Promotions module is responsible for calculating the final payable amount for a customer's cart. The module computes the full price breakdown including subtotal, delivery fee, tax, discount, and total payable amount. It also applies promotional discounts based on coupon codes and ensures that invalid coupons do not interrupt the checkout process.

The module is designed as a stateless service that integrates with the Cart module and provides pricing details to the Checkout and Payment module.

---

## 2. Requirements to Satisfy

To ensure proper functionality and adherence to system architecture, the following requirements must be met:

• Price breakdown must include:
  - Subtotal
  - Delivery Fee
  - Tax
  - Discount
  - Total

• Invalid coupon must not crash checkout; discount should be zero.

• Currency rounding behavior must be documented and tested.

• Module must integrate with Cart and Checkout modules.

• Module must expose a clear service interface.

• Unit tests must cover normal and failure cases.

---

## 3. Proposed Implementation

The implementation follows a clean architecture pattern within the package: `edu.classproject.pricing`

### 3.1 Components

• **PricingService (Interface)**
  Defines pricing calculation contract.

• **DefaultPricingService (Implementation)**
  Contains business logic for pricing calculation, tax, delivery fee, and discount rules.

• **PriceBreakdown (Record)**
  Represents final pricing details returned to checkout.

• **CouponPolicy (Utility/Rule Class)**
  Handles coupon validation and discount calculation.

### 3.2 Contract Types (DTOs)

**PriceBreakdown**
- subtotal
- deliveryFee
- tax
- discount
- total

### 3.3 Dependencies

• Cart → To calculate subtotal

• Checkout → To send final total amount

• Promotions/Coupon rules → To calculate discount

---

## 4. Functional Behavior

| Feature | Description |
|---------|-------------|
| calculate(cart, couponCode) | Calculates full price breakdown |
| success case | Returns full PriceBreakdown |
| invalid coupon | Discount = 0 |
| empty cart | Returns zero total |
| rounding | Currency rounded to 2 decimal places |

---

## 5. Validation Rules

| Field | Validation Requirement |
|-------|------------------------|
| Cart | Must not be null |
| Subtotal | Sum of all cart items |
| Delivery Fee | Fixed or rule-based |
| Tax | Applied as percentage of subtotal |
| Coupon Code | If invalid → discount = 0 |
| Discount | Cannot exceed subtotal |
| Total | subtotal + deliveryFee + tax - discount |
| Rounding | Round to 2 decimal places |
| Currency | Use Money class |

---

## 6. Test and Demo Plan

### 6.1 Unit Tests

**Test Cases:**

1. **Price Calculation Success**
   - Cart with items → correct subtotal, tax, delivery fee, total.

2. **Invalid Coupon**
   - Invalid coupon → discount = 0.

3. **Valid Coupon**
   - Discount applied correctly.

4. **Edge Case – Empty Cart**
   - Total = 0.

5. **Rounding Test**
   - Ensure currency rounding to 2 decimal places.

### 6.2 Demo Scenario

1. Create cart with items:
   - Item A = 100
   - Item B = 50
   - Subtotal = 150

2. Apply coupon: SAVE10
   - Discount = 10% = 15

3. Tax = 5% = 7.5

4. Delivery Fee = 20

**Total = 150 + 20 + 7.5 − 15 = 162.5**

System returns full PriceBreakdown.

---

## Design Patterns Used

### Primary Patterns

1. **Strategy Pattern** - `PricingService` interface with `DefaultPricingService` implementation
2. **Dependency Injection** - Constructor injection of `RestaurantService`
3. **Value Object Pattern** - `Money` and `PriceBreakdown` immutable objects
4. **Template Method Pattern** - Fixed calculation sequence in `calculate()` method

### SOLID Principles

- ✅ **Single Responsibility** - Each class has one clear purpose
- ✅ **Open/Closed** - Open for extension, closed for modification
- ✅ **Liskov Substitution** - Any `PricingService` implementation is interchangeable
- ✅ **Interface Segregation** - Minimal, focused interfaces
- ✅ **Dependency Inversion** - Depends on abstractions, not concrete implementations

---

## Implementation Details

### Pricing Rules (Configurable)

- **Tax Rate:** 5% of subtotal
- **Delivery Fee:** $5.00 (fixed, waived for empty carts)
- **Supported Coupons:** SAVE10 (10%), SAVE15 (15%), SAVE20 (20%)

### Rounding Policy

All monetary calculations delegate to the Money value object, which enforces HALF_UP rounding to 2 decimal places.

### Performance Optimization

Restaurant lookup is performed once per calculation to minimize service calls.

### Error Handling

- Invalid coupons return zero discount (graceful degradation)
- Null cart throws `IllegalArgumentException`
- Missing menu items throw `IllegalArgumentException`

---

## Diagrams

See separate files:
- `CLASS_DIAGRAM.md` - Class structure and relationships
- `SEQUENCE_DIAGRAM.md` - Interaction flow during price calculation

---

**Module Status:** ✅ Complete and Tested
