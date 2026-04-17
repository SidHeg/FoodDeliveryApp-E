package edu.classproject.review;

/**
 * Student D — Minor Feature: Moderation DTOs
 *
 * Two small records that carry the output of ReviewModerationService
 * without coupling the moderator dashboard to internal state maps.
 *
 * FlaggedReview: pairs a Review with the reason it was flagged.
 *   Returned by ReviewModerationService.listFlaggedReviews().
 *
 * ModerationView: a read-only snapshot of a review's moderation state
 *   (flagged, flag reason, hidden).
 *   Returned by ReviewModerationService.getReviewForModeration().
 */
public final class ReviewModerationDTOs {

    private ReviewModerationDTOs() {}

    /**
     * A review reported as potentially inappropriate, paired with the
     * reporter's stated reason (e.g. "spam", "offensive language").
     */
    public record FlaggedReview(Review review, String reason) {
        public FlaggedReview {
            if (review == null) throw new IllegalArgumentException("review must not be null");
            if (reason == null) throw new IllegalArgumentException("reason must not be null");
        }
    }

    /**
     * A full moderator-facing view of a review combining its content
     * with its current moderation state.
     *
     * @param review     the review being inspected
     * @param isFlagged  whether the review is in the flag queue
     * @param flagReason the reason it was flagged (null if not flagged)
     * @param isHidden   whether the review is hidden from public listings
     */
    public record ModerationView(
            Review  review,
            boolean isFlagged,
            String  flagReason,
            boolean isHidden
    ) {}
}