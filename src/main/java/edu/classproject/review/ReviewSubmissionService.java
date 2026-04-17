package edu.classproject.review;

import edu.classproject.common.IdGenerator;
import edu.classproject.common.OrderStatus;
import edu.classproject.order.Order;
import edu.classproject.order.OrderRepository;

import java.util.List;

/**
 * Student A — Use Case: Submit a Review
 *
 * Implements the full submit flow:
 *   1. Look up the order via OrderRepository.
 *   2. Validate all business rules (delivered, rating range, ownership,
 *      no duplicate, non-null comment).
 *   3. Assign a system-generated review ID.
 *   4. Persist via ReviewRepository.
 *   5. Return the saved Review.
 *
 * Also provides listByRestaurant() to fully satisfy the ReviewService contract.
 *
 * Team 15 acceptance criteria enforced:
 *   - Submission requires a DELIVERED order.
 *   - Rating must be in range 1-5 inclusive.
 *
 * Dependencies (one-way, interface-based):
 *   ReviewSubmissionService -> OrderRepository (order module interface)
 *   ReviewSubmissionService -> ReviewRepository (review module interface)
 */
public class ReviewSubmissionService implements ReviewService {

    public static final int MIN_RATING = 1;
    public static final int MAX_RATING = 5;

    private final ReviewRepository reviewRepository;
    private final OrderRepository orderRepository;

    public ReviewSubmissionService(ReviewRepository reviewRepository,
                                   OrderRepository orderRepository) {
        this.reviewRepository = reviewRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    public Review submit(Review review) {
        // Step 1: resolve the order
        Order order = orderRepository.findById(review.orderId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Order not found: " + review.orderId()));

        // Step 2: validate all business rules
        validateRating(review.rating());
        validateOrderDelivered(order);
        validateOwnership(review, order);
        validateNoDuplicate(review.orderId());
        validateComment(review.comment());

        // Step 3: assign a system ID (caller-supplied ID is discarded)
        Review toSave = new Review(
                IdGenerator.nextId("REV"),
                review.orderId(),
                review.customerId(),
                review.rating(),
                review.comment()
        );

        // Step 4: persist with the restaurant context from the order
        reviewRepository.save(toSave, order.restaurantId());

        return toSave;
    }

    @Override
    public List<Review> listByRestaurant(String restaurantId) {
        return reviewRepository.findByRestaurantId(restaurantId);
    }

    private void validateRating(int rating) {
        if (rating < MIN_RATING || rating > MAX_RATING) {
            throw new IllegalArgumentException(
                    "Rating must be between " + MIN_RATING + " and " + MAX_RATING
                    + ", but was: " + rating);
        }
    }

    private void validateOrderDelivered(Order order) {
        if (order.status() != OrderStatus.DELIVERED) {
            throw new IllegalStateException(
                    "Reviews can only be submitted for delivered orders. "
                    + "Order " + order.orderId() + " has status: " + order.status());
        }
    }

    private void validateOwnership(Review review, Order order) {
        if (!review.customerId().equals(order.customerId())) {
            throw new IllegalArgumentException(
                    "Customer " + review.customerId()
                    + " did not place order " + review.orderId());
        }
    }

    private void validateNoDuplicate(String orderId) {
        if (!reviewRepository.findByOrderId(orderId).isEmpty()) {
            throw new IllegalStateException(
                    "Order " + orderId + " has already been reviewed.");
        }
    }

    private void validateComment(String comment) {
        if (comment == null) {
            throw new IllegalArgumentException("Review comment must not be null.");
        }
    }
}