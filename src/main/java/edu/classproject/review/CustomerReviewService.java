package edu.classproject.review;

import edu.classproject.order.OrderRepository;

import java.util.List;

/**
 * Student C — Use Case: Customer Review History
 *
 * Owns the complete "my reviews" experience for a logged-in customer:
 *   - View history: list all reviews submitted by a customer.
 *   - Lookup by order: check whether a specific order has been reviewed.
 *   - Lookup by ID: retrieve a specific review by its system ID.
 *   - Delete own review: a customer may retract a review they submitted.
 *     Ownership is verified — customers cannot delete others' reviews.
 *
 * Dependencies (one-way, interface-based):
 *   CustomerReviewService -> ReviewRepository (review module interface)
 *   CustomerReviewService -> OrderRepository  (order module interface)
 */
public class CustomerReviewService {

    private final ReviewRepository reviewRepository;
    private final OrderRepository orderRepository;

    public CustomerReviewService(ReviewRepository reviewRepository,
                                 OrderRepository orderRepository) {
        this.reviewRepository = reviewRepository;
        this.orderRepository = orderRepository;
    }

    /**
     * Returns all reviews submitted by the given customer, sorted by
     * reviewId descending as a stable proxy for submission order.
     */
    public List<Review> getMyReviews(String customerId) {
        List<Review> reviews = reviewRepository.findByCustomerId(customerId);
        reviews.sort((a, b) -> b.reviewId().compareTo(a.reviewId()));
        return reviews;
    }

    /**
     * Retrieves the review the customer submitted for a specific order.
     * Returns null if the customer has not yet reviewed this order.
     *
     * @throws IllegalArgumentException if the order does not exist
     */
    public Review getReviewForOrder(String orderId, String customerId) {
        orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Order not found: " + orderId));

        return reviewRepository.findByOrderId(orderId).stream()
                .filter(r -> r.customerId().equals(customerId))
                .findFirst()
                .orElse(null);
    }

    /**
     * Retrieves a specific review by its system-assigned ID.
     * Only the customer who submitted the review may fetch it this way.
     *
     * @throws ReviewNotFoundException  if no review exists with that ID
     * @throws IllegalArgumentException if the review belongs to a different customer
     */
    public Review getReviewById(String reviewId, String requestingCustomerId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ReviewNotFoundException(reviewId));
        verifyOwnership(review, requestingCustomerId);
        return review;
    }

    /**
     * Deletes (retracts) a review submitted by this customer.
     * Only the submitting customer may delete their own review.
     *
     * Implemented via tombstone: the entry is replaced with a sentinel
     * (rating 0, comment "__DELETED__") so the reviewId slot is occupied
     * and the record is excluded from active listings by consumers.
     *
     * @throws ReviewNotFoundException  if no review exists with that ID
     * @throws IllegalArgumentException if the review belongs to a different customer
     */
    public void deleteReview(String reviewId, String requestingCustomerId) {
        Review existing = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ReviewNotFoundException(reviewId));
        verifyOwnership(existing, requestingCustomerId);

        Review deleted = new Review(
                existing.reviewId(),
                existing.orderId(),
                existing.customerId(),
                0,
                "__DELETED__"
        );
        reviewRepository.save(deleted, "__tombstone__");
    }

    /**
     * Returns true if the customer has already reviewed the given order.
     * Useful for UI guards ("You have already reviewed this order").
     */
    public boolean hasReviewedOrder(String orderId, String customerId) {
        return reviewRepository.findByOrderId(orderId).stream()
                .anyMatch(r -> r.customerId().equals(customerId));
    }

    private void verifyOwnership(Review review, String requestingCustomerId) {
        if (!review.customerId().equals(requestingCustomerId)) {
            throw new IllegalArgumentException(
                    "Customer " + requestingCustomerId
                    + " does not own review " + review.reviewId());
        }
    }
}