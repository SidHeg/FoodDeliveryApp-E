package edu.classproject.review;

import edu.classproject.review.ReviewModerationDTOs.FlaggedReview;
import edu.classproject.review.ReviewModerationDTOs.ModerationView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Student D — Use Case: Review Moderation
 *
 * Owns the complete moderation workflow:
 *   - Flag: any user can report a review as inappropriate with a reason.
 *   - Inspect: a moderator can fetch any review by ID for examination.
 *   - Hide / Unhide: a moderator can hide or restore a review.
 *   - List flagged reviews: retrieve all reviews awaiting moderation.
 *
 * Moderation state (flagged reasons, hidden status) is maintained in this
 * service's own in-memory maps rather than on the Review record itself,
 * keeping the domain record immutable and free of operational concerns.
 *
 * Dependencies (one-way, interface-based):
 *   ReviewModerationService -> ReviewRepository (review module interface)
 */
public class ReviewModerationService {

    private final ReviewRepository reviewRepository;

    /** reviewId -> flag reason submitted by a reporter */
    private final Map<String, String> flaggedReasons = new HashMap<>();

    /** reviewId -> true if hidden by a moderator */
    private final Map<String, Boolean> hiddenStatus = new HashMap<>();

    public ReviewModerationService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    /**
     * Flags a review as potentially inappropriate.
     *
     * @throws ReviewNotFoundException  if no review exists with that ID
     * @throws IllegalArgumentException if reason is null or blank
     * @throws IllegalStateException    if the review is already flagged
     */
    public void flagReview(String reviewId, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Flag reason must not be blank.");
        }
        reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ReviewNotFoundException(reviewId));

        if (flaggedReasons.containsKey(reviewId)) {
            throw new IllegalStateException("Review " + reviewId + " is already flagged.");
        }
        flaggedReasons.put(reviewId, reason);
    }

    /**
     * Hides a review from public listings.
     * Clears it from the moderation queue once actioned.
     *
     * @throws ReviewNotFoundException if no review exists with that ID
     * @throws IllegalStateException   if the review is already hidden
     */
    public void hideReview(String reviewId) {
        reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ReviewNotFoundException(reviewId));

        if (Boolean.TRUE.equals(hiddenStatus.get(reviewId))) {
            throw new IllegalStateException("Review " + reviewId + " is already hidden.");
        }
        hiddenStatus.put(reviewId, true);
        flaggedReasons.remove(reviewId);
    }

    /**
     * Restores a previously hidden review to public visibility.
     *
     * @throws ReviewNotFoundException if no review exists with that ID
     * @throws IllegalStateException   if the review is not currently hidden
     */
    public void unhideReview(String reviewId) {
        reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ReviewNotFoundException(reviewId));

        if (!Boolean.TRUE.equals(hiddenStatus.get(reviewId))) {
            throw new IllegalStateException("Review " + reviewId + " is not currently hidden.");
        }
        hiddenStatus.remove(reviewId);
    }

    /**
     * Returns all reviews currently flagged and awaiting moderator action.
     */
    public List<FlaggedReview> listFlaggedReviews() {
        return flaggedReasons.entrySet().stream()
                .map(entry -> {
                    Review r = reviewRepository.findById(entry.getKey()).orElse(null);
                    return r == null ? null : new FlaggedReview(r, entry.getValue());
                })
                .filter(fr -> fr != null)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a specific review with its full moderation state for inspection.
     *
     * @throws ReviewNotFoundException if no review exists with that ID
     */
    public ModerationView getReviewForModeration(String reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ReviewNotFoundException(reviewId));

        boolean isHidden  = Boolean.TRUE.equals(hiddenStatus.get(reviewId));
        boolean isFlagged = flaggedReasons.containsKey(reviewId);
        String  reason    = flaggedReasons.getOrDefault(reviewId, null);

        return new ModerationView(review, isFlagged, reason, isHidden);
    }

    /**
     * Returns true if the review is currently hidden from public view.
     */
    public boolean isHidden(String reviewId) {
        return Boolean.TRUE.equals(hiddenStatus.get(reviewId));
    }
}