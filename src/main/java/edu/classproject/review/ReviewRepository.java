package edu.classproject.review;

import java.util.List;
import java.util.Optional;

/**
 * Repository contract for Review persistence.
 * Mirrors the pattern used by OrderRepository and RestaurantRepository.
 * The two-argument save() accepts a restaurantId so the repository can
 * maintain a secondary index for findByRestaurantId().
 */
public interface ReviewRepository {

    void save(Review review, String restaurantId);

    Optional<Review> findById(String reviewId);

    List<Review> findByOrderId(String orderId);

    List<Review> findByCustomerId(String customerId);

    List<Review> findByRestaurantId(String restaurantId);

    List<Review> findAll();
}