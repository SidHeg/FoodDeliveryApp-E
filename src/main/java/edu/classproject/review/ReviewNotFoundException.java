package edu.classproject.review;

public class ReviewNotFoundException extends IllegalArgumentException {

    private final String reviewId;

    public ReviewNotFoundException(String reviewId) {
        super("Review not found: " + reviewId);
        this.reviewId = reviewId;
    }

    public ReviewNotFoundException(String reviewId, String message) {
        super(message);
        this.reviewId = reviewId;
    }

    public String getReviewId() {
        return reviewId;
    }
}