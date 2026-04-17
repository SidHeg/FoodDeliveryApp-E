package edu.classproject.review;

import edu.classproject.restaurant.RestaurantService;

import java.util.Collections;
import java.util.List;

/**
 * Student B — Use Case: Browse Restaurant Reviews and Ratings
 *
 * Owns the complete browse experience for a restaurant's reviews:
 *   - List all reviews for a given restaurant (sorted highest rating first).
 *   - Compute the aggregate average rating.
 *   - Produce a RestaurantReviewSummary DTO combining name, reviews,
 *     total count, and average rating in one call.
 *
 * Satisfies Team-15 acceptance criterion:
 *   "Restaurant review listing returns aggregate average."
 *
 * Validates that the restaurant exists before returning data.
 *
 * Dependencies (one-way, interface-based):
 *   RestaurantReviewService -> ReviewRepository (review module interface)
 *   RestaurantReviewService -> RestaurantService (restaurant module interface)
 */
public class RestaurantReviewService {

    private final ReviewRepository reviewRepository;
    private final RestaurantService restaurantService;

    public RestaurantReviewService(ReviewRepository reviewRepository,
                                   RestaurantService restaurantService) {
        this.reviewRepository = reviewRepository;
        this.restaurantService = restaurantService;
    }

    /**
     * Returns all reviews for the restaurant, sorted by rating descending.
     *
     * @throws IllegalArgumentException if the restaurant does not exist
     */
    public List<Review> listReviews(String restaurantId) {
        validateRestaurantExists(restaurantId);
        List<Review> reviews = reviewRepository.findByRestaurantId(restaurantId);
        reviews.sort((a, b) -> Integer.compare(b.rating(), a.rating()));
        return Collections.unmodifiableList(reviews);
    }

    /**
     * Computes the aggregate average rating for a restaurant.
     * Returns 0.0 when the restaurant has no reviews.
     *
     * @throws IllegalArgumentException if the restaurant does not exist
     */
    public double averageRating(String restaurantId) {
        validateRestaurantExists(restaurantId);
        List<Review> reviews = reviewRepository.findByRestaurantId(restaurantId);
        if (reviews.isEmpty()) return 0.0;
        double avg = reviews.stream().mapToInt(Review::rating).average().orElse(0.0);
        return Math.round(avg * 100.0) / 100.0;
    }

    /**
     * Produces a full RestaurantReviewSummary for a restaurant.
     *
     * @throws IllegalArgumentException if the restaurant does not exist
     */
    public RestaurantReviewSummary getSummary(String restaurantId) {
        String name = restaurantService.getRestaurant(restaurantId).name();
        List<Review> reviews = reviewRepository.findByRestaurantId(restaurantId);
        return RestaurantReviewSummary.of(restaurantId, name, reviews);
    }

    private void validateRestaurantExists(String restaurantId) {
        restaurantService.getRestaurant(restaurantId);
    }
}