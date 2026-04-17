package edu.classproject.review;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * In-memory implementation of ReviewRepository.
 * Uses a HashMap as the primary store (reviewId -> Review),
 * exactly as InMemoryOrderRepository and InMemoryRestaurantRepository do.
 * A secondary index (restaurantId -> List of reviewIds) is maintained
 * by save() so that findByRestaurantId() avoids a full scan.
 */
public class InMemoryReviewRepository implements ReviewRepository {

    private final Map<String, Review> storage = new HashMap<>();
    private final Map<String, List<String>> restaurantIndex = new HashMap<>();

    @Override
    public void save(Review review, String restaurantId) {
        if (review == null) {
            throw new IllegalArgumentException("Review must not be null");
        }
        if (restaurantId == null) {
            throw new IllegalArgumentException("restaurantId must not be null");
        }
        storage.put(review.reviewId(), review);
        restaurantIndex
                .computeIfAbsent(restaurantId, k -> new ArrayList<>())
                .add(review.reviewId());
    }

    @Override
    public Optional<Review> findById(String reviewId) {
        return Optional.ofNullable(storage.get(reviewId));
    }

    @Override
    public List<Review> findByOrderId(String orderId) {
        return storage.values().stream()
                .filter(r -> r.orderId().equals(orderId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Review> findByCustomerId(String customerId) {
        return storage.values().stream()
                .filter(r -> r.customerId().equals(customerId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Review> findByRestaurantId(String restaurantId) {
        List<String> ids = restaurantIndex.getOrDefault(restaurantId, List.of());
        return ids.stream()
                .map(storage::get)
                .filter(r -> r != null)
                .collect(Collectors.toList());
    }

    @Override
    public List<Review> findAll() {
        return new ArrayList<>(storage.values());
    }
}