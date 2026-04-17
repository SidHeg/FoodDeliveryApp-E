package edu.classproject.review;

import java.util.Collections;
import java.util.List;

/**
 * Student B — Minor Feature: Restaurant Review Summary DTO
 *
 * Immutable aggregate snapshot of all reviews for a single restaurant.
 * Produced by RestaurantReviewService.getSummary() and consumed by any
 * UI or reporting layer that needs a one-stop view of a restaurant's reputation.
 *
 * Satisfies the Team-15 acceptance criterion:
 *   "Restaurant review listing returns aggregate average."
 *
 * Use the factory method of() — it computes the average so callers don't have to.
 */
public final class RestaurantReviewSummary {

    private final String restaurantId;
    private final String restaurantName;
    private final int totalReviews;
    private final double averageRating;
    private final List<Review> reviews;

    private RestaurantReviewSummary(String restaurantId,
                                    String restaurantName,
                                    int totalReviews,
                                    double averageRating,
                                    List<Review> reviews) {
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.totalReviews = totalReviews;
        this.averageRating = averageRating;
        this.reviews = Collections.unmodifiableList(reviews);
    }

    /**
     * Builds a summary by computing the average from the supplied review list.
     *
     * @param restaurantId   the restaurant being summarised
     * @param restaurantName display name of the restaurant
     * @param reviews        all reviews for this restaurant (may be empty)
     * @return a fully populated summary with computed average
     */
    public static RestaurantReviewSummary of(String restaurantId,
                                             String restaurantName,
                                             List<Review> reviews) {
        if (reviews == null) reviews = List.of();
        int count = reviews.size();
        double avg = count == 0
                ? 0.0
                : reviews.stream().mapToInt(Review::rating).average().orElse(0.0);
        double rounded = Math.round(avg * 100.0) / 100.0;
        return new RestaurantReviewSummary(restaurantId, restaurantName, count, rounded, reviews);
    }

    public String restaurantId()   { return restaurantId; }
    public String restaurantName() { return restaurantName; }
    public int totalReviews()      { return totalReviews; }
    public double averageRating()  { return averageRating; }
    public List<Review> reviews()  { return reviews; }

    @Override
    public String toString() {
        return "RestaurantReviewSummary{"
                + "restaurantId='" + restaurantId + '\''
                + ", restaurantName='" + restaurantName + '\''
                + ", totalReviews=" + totalReviews
                + ", averageRating=" + averageRating
                + '}';
    }
}