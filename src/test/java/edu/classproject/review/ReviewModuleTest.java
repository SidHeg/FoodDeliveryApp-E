package edu.classproject.review;

import edu.classproject.common.IdGenerator;
import edu.classproject.common.Money;
import edu.classproject.common.OrderStatus;
import edu.classproject.order.InMemoryOrderRepository;
import edu.classproject.order.Order;
import edu.classproject.order.OrderItem;
import edu.classproject.order.OrderRepository;
import edu.classproject.restaurant.DefaultRestaurantService;
import edu.classproject.restaurant.InMemoryRestaurantRepository;
import edu.classproject.restaurant.MenuItem;
import edu.classproject.restaurant.Restaurant;
import edu.classproject.restaurant.RestaurantService;
import edu.classproject.review.ReviewModerationDTOs.FlaggedReview;
import edu.classproject.review.ReviewModerationDTOs.ModerationView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReviewModuleTest {

    // ── shared state ──────────────────────────────────────────────────────────

    private InMemoryReviewRepository reviewRepository;
    private OrderRepository          orderRepository;
    private RestaurantService        restaurantService;

    private ReviewSubmissionService  submissionService;
    private RestaurantReviewService  restaurantReviewService;
    private CustomerReviewService    customerReviewService;
    private ReviewModerationService  moderationService;

    private Restaurant restaurant;
    private MenuItem   burger;

    // fixed customer IDs used as concrete examples throughout
    private static final String ALICE   = "USR-alice";
    private static final String BOB     = "USR-bob";
    private static final String CHARLIE = "USR-charlie";

    @BeforeEach
    void setUp() {
        restaurantService = new DefaultRestaurantService(new InMemoryRestaurantRepository());
        orderRepository   = new InMemoryOrderRepository();
        reviewRepository  = new InMemoryReviewRepository();

        submissionService       = new ReviewSubmissionService(reviewRepository, orderRepository);
        restaurantReviewService = new RestaurantReviewService(reviewRepository, restaurantService);
        customerReviewService   = new CustomerReviewService(reviewRepository, orderRepository);
        moderationService       = new ReviewModerationService(reviewRepository);

        restaurant = restaurantService.createRestaurant("Campus Bites");
        burger     = restaurantService.addMenuItem(
                restaurant.restaurantId(), "Burger", Money.of(8.50));
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    /** Creates an order with DELIVERED status and saves it. */
    private Order deliveredOrder(String customerId) {
        Order order = new Order(
                IdGenerator.nextId("ORD"), customerId, restaurant.restaurantId(),
                List.of(new OrderItem(burger.itemId(), burger.name(), burger.price(), 1))
        );
        order.setStatus(OrderStatus.DELIVERED);
        orderRepository.save(order);
        return order;
    }

    /** Creates an order with CONFIRMED status (not yet delivered) and saves it. */
    private Order confirmedOrder(String customerId) {
        Order order = new Order(
                IdGenerator.nextId("ORD"), customerId, restaurant.restaurantId(),
                List.of(new OrderItem(burger.itemId(), burger.name(), burger.price(), 1))
        );
        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);
        return order;
    }

    // =========================================================================
    // STUDENT A — ReviewSubmissionService
    // =========================================================================

    @Test
    void submit_shouldSaveReview_whenAliceRatesFiveStarsOnDeliveredOrder() {
        // Example: Alice's burger order was delivered; she gives 5 stars
        Order order = deliveredOrder(ALICE);

        Review saved = submissionService.submit(
                new Review(null, order.orderId(), ALICE, 5, "Absolutely loved the burger!"));

        assertNotNull(saved.reviewId(), "System should auto-generate a review ID");
        assertTrue(saved.reviewId().startsWith("REV-"), "ID should have REV- prefix");
        assertEquals(order.orderId(), saved.orderId());
        assertEquals(ALICE, saved.customerId());
        assertEquals(5,     saved.rating());
        assertEquals("Absolutely loved the burger!", saved.comment());
    }

    @Test
    void submit_shouldAcceptMinimumRatingOfOne_whenCharlieIsDisappointed() {
        // Example: Charlie had a bad experience and gives the lowest rating
        Order order = deliveredOrder(CHARLIE);

        Review saved = submissionService.submit(
                new Review(null, order.orderId(), CHARLIE, 1, "Very disappointed."));

        assertEquals(1, saved.rating());
    }

    @Test
    void submit_shouldAcceptMaximumRatingOfFive() {
        Order order = deliveredOrder(ALICE);

        Review saved = submissionService.submit(
                new Review(null, order.orderId(), ALICE, 5, "Perfect!"));

        assertEquals(5, saved.rating());
    }

    @Test
    void submit_shouldAcceptEmptyComment() {
        // Example: Bob submits a rating with no written comment
        Order order = deliveredOrder(BOB);

        Review saved = submissionService.submit(
                new Review(null, order.orderId(), BOB, 4, ""));

        assertEquals("", saved.comment());
    }

    @Test
    void submit_shouldDiscardCallerSuppliedId_andGenerateNewId() {
        // Caller should never control the reviewId — system always generates it
        Order order = deliveredOrder(ALICE);

        Review saved = submissionService.submit(
                new Review("MY-OWN-ID", order.orderId(), ALICE, 4, "Good"));

        assertNotEquals("MY-OWN-ID", saved.reviewId());
        assertTrue(saved.reviewId().startsWith("REV-"));
    }

    @Test
    void submitReviewRequest_toReview_shouldProduceReviewWithNullId() {
        // Example: using the SubmitReviewRequest DTO (mirrors OrderRequest pattern)
        SubmitReviewRequest req = new SubmitReviewRequest(
                "ORD-abc123", ALICE, 4, "Great service!");

        Review review = req.toReview();

        assertNull(review.reviewId(), "reviewId must be null — assigned by service, not caller");
        assertEquals("ORD-abc123",     review.orderId());
        assertEquals(ALICE,            review.customerId());
        assertEquals(4,                review.rating());
        assertEquals("Great service!", review.comment());
    }

    @Test
    void submit_shouldThrow_whenAlicesOrderIsConfirmedNotDelivered() {
        // Example: Alice tries to review too early — order not delivered yet
        Order order = confirmedOrder(ALICE);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                submissionService.submit(
                        new Review(null, order.orderId(), ALICE, 5, "Too early")));

        assertTrue(ex.getMessage().contains("delivered"));
    }

    @Test
    void submit_shouldThrow_whenRatingIsZero() {
        // Example: rating of 0 is below the allowed minimum of 1
        Order order = deliveredOrder(BOB);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                submissionService.submit(
                        new Review(null, order.orderId(), BOB, 0, "Zero stars")));

        assertTrue(ex.getMessage().contains("Rating must be between 1 and 5"));
        assertTrue(ex.getMessage().contains("was: 0"));
    }

    @Test
    void submit_shouldThrow_whenRatingIsSix() {
        // Example: rating of 6 is above the allowed maximum of 5
        Order order = deliveredOrder(BOB);

        assertThrows(IllegalArgumentException.class, () ->
                submissionService.submit(
                        new Review(null, order.orderId(), BOB, 6, "Six stars!")));
    }

    @Test
    void submit_shouldThrow_whenAliceTriesToReviewSameOrderTwice() {
        // Example: Alice already reviewed this order; second attempt must fail
        Order order = deliveredOrder(ALICE);
        submissionService.submit(
                new Review(null, order.orderId(), ALICE, 5, "First review"));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                submissionService.submit(
                        new Review(null, order.orderId(), ALICE, 2, "Changed my mind")));

        assertTrue(ex.getMessage().contains("already been reviewed"));
    }

    @Test
    void submit_shouldThrow_whenCharlieTriesToReviewBobsOrder() {
        // Example: Charlie cannot review an order that Bob placed
        Order order = deliveredOrder(BOB);

        assertThrows(IllegalArgumentException.class, () ->
                submissionService.submit(
                        new Review(null, order.orderId(), CHARLIE, 5, "Not my order")));
    }

    @Test
    void submit_shouldThrow_whenCommentIsNull() {
        Order order = deliveredOrder(ALICE);

        assertThrows(IllegalArgumentException.class, () ->
                submissionService.submit(
                        new Review(null, order.orderId(), ALICE, 4, null)));
    }

    @Test
    void submit_shouldThrow_whenOrderDoesNotExist() {
        assertThrows(IllegalArgumentException.class, () ->
                submissionService.submit(
                        new Review(null, "ORD-ghost", ALICE, 5, "Ghost order")));
    }

    @Test
    void submitReviewRequest_shouldThrow_whenOrderIdIsBlank() {
        assertThrows(IllegalArgumentException.class, () ->
                new SubmitReviewRequest("", ALICE, 3, "ok"));
    }

    @Test
    void submitReviewRequest_shouldThrow_whenCommentIsNull() {
        assertThrows(IllegalArgumentException.class, () ->
                new SubmitReviewRequest("ORD-abc", ALICE, 3, null));
    }

    // =========================================================================
    // STUDENT B — RestaurantReviewService
    // =========================================================================

    @Test
    void listReviews_shouldReturnThreeReviews_sortedHighestRatingFirst() {
        // Example: Alice=5, Bob=3, Charlie=1 → sorted 5, 3, 1
        Order oA = deliveredOrder(ALICE);
        Order oB = deliveredOrder(BOB);
        Order oC = deliveredOrder(CHARLIE);
        submissionService.submit(new Review(null, oA.orderId(), ALICE,   5, "Loved it!"));
        submissionService.submit(new Review(null, oB.orderId(), BOB,     3, "It was okay."));
        submissionService.submit(new Review(null, oC.orderId(), CHARLIE, 1, "Disappointed."));

        List<Review> reviews = restaurantReviewService.listReviews(restaurant.restaurantId());

        assertEquals(3, reviews.size());
        assertEquals(5, reviews.get(0).rating(), "Highest rating should come first");
        assertEquals(3, reviews.get(1).rating());
        assertEquals(1, reviews.get(2).rating(), "Lowest rating should come last");
    }

    @Test
    void listReviews_shouldReturnEmptyList_whenNoReviewsExist() {
        List<Review> reviews = restaurantReviewService.listReviews(restaurant.restaurantId());

        assertNotNull(reviews);
        assertTrue(reviews.isEmpty());
    }

    @Test
    void averageRating_shouldReturnFourPointZero_forRatingsFiveThreeFour() {
        // Example: Alice=5, Bob=3, Alice again=4 → (5+3+4)/3 = 4.0
        Order oA  = deliveredOrder(ALICE);
        Order oB  = deliveredOrder(BOB);
        Order oA2 = deliveredOrder(ALICE);
        submissionService.submit(new Review(null, oA.orderId(),  ALICE, 5, "Great"));
        submissionService.submit(new Review(null, oB.orderId(),  BOB,   3, "OK"));
        submissionService.submit(new Review(null, oA2.orderId(), ALICE, 4, "Good"));

        double avg = restaurantReviewService.averageRating(restaurant.restaurantId());

        assertEquals(4.0, avg, 0.01);
    }

    @Test
    void averageRating_shouldReturnZero_whenNoReviewsExist() {
        assertEquals(0.0,
                restaurantReviewService.averageRating(restaurant.restaurantId()), 0.001);
    }

    @Test
    void averageRating_shouldReturnExactValue_whenOnlyOneReview() {
        Order order = deliveredOrder(ALICE);
        submissionService.submit(new Review(null, order.orderId(), ALICE, 4, "Solid"));

        assertEquals(4.0,
                restaurantReviewService.averageRating(restaurant.restaurantId()), 0.001);
    }

    @Test
    void getSummary_shouldReturnCorrectNameCountAndAverage_forCampusBites() {
        // Example: 4 reviews → (5+3+1+4)/4 = 3.25
        Order oA  = deliveredOrder(ALICE);
        Order oB  = deliveredOrder(BOB);
        Order oC  = deliveredOrder(CHARLIE);
        Order oA2 = deliveredOrder(ALICE);
        submissionService.submit(new Review(null, oA.orderId(),  ALICE,   5, "Loved it!"));
        submissionService.submit(new Review(null, oB.orderId(),  BOB,     3, "It was okay."));
        submissionService.submit(new Review(null, oC.orderId(),  CHARLIE, 1, "Disappointed."));
        submissionService.submit(new Review(null, oA2.orderId(), ALICE,   4, "Better!"));

        RestaurantReviewSummary summary =
                restaurantReviewService.getSummary(restaurant.restaurantId());

        assertEquals(restaurant.restaurantId(), summary.restaurantId());
        assertEquals("Campus Bites",            summary.restaurantName());
        assertEquals(4,                          summary.totalReviews());
        assertEquals(3.25, summary.averageRating(), 0.01);
    }

    @Test
    void getSummary_shouldReturnZeroAverage_whenNoReviewsExist() {
        RestaurantReviewSummary summary =
                restaurantReviewService.getSummary(restaurant.restaurantId());

        assertEquals(0,   summary.totalReviews());
        assertEquals(0.0, summary.averageRating(), 0.001);
        assertTrue(summary.reviews().isEmpty());
    }

    @Test
    void listReviews_shouldThrow_whenRestaurantDoesNotExist() {
        assertThrows(IllegalArgumentException.class, () ->
                restaurantReviewService.listReviews("RST-doesnotexist"));
    }

    @Test
    void averageRating_shouldThrow_whenRestaurantDoesNotExist() {
        assertThrows(IllegalArgumentException.class, () ->
                restaurantReviewService.averageRating("RST-doesnotexist"));
    }

    @Test
    void getSummary_shouldThrow_whenRestaurantDoesNotExist() {
        assertThrows(IllegalArgumentException.class, () ->
                restaurantReviewService.getSummary("RST-doesnotexist"));
    }

    // =========================================================================
    // STUDENT C — CustomerReviewService
    // =========================================================================

    @Test
    void getMyReviews_shouldReturnTwoForAliceAndOneForBob() {
        // Example: Alice reviewed twice, Bob reviewed once
        Order oA1 = deliveredOrder(ALICE);
        Order oA2 = deliveredOrder(ALICE);
        Order oB  = deliveredOrder(BOB);
        submissionService.submit(new Review(null, oA1.orderId(), ALICE, 5, "Amazing!"));
        submissionService.submit(new Review(null, oA2.orderId(), ALICE, 4, "Good again."));
        submissionService.submit(new Review(null, oB.orderId(),  BOB,   3, "Average."));

        List<Review> aliceReviews = customerReviewService.getMyReviews(ALICE);
        List<Review> bobReviews   = customerReviewService.getMyReviews(BOB);

        assertEquals(2, aliceReviews.size());
        assertEquals(1, bobReviews.size());
        assertTrue(aliceReviews.stream().allMatch(r -> r.customerId().equals(ALICE)));
    }

    @Test
    void getMyReviews_shouldReturnEmptyList_whenCharlieHasNoReviews() {
        List<Review> reviews = customerReviewService.getMyReviews(CHARLIE);

        assertNotNull(reviews);
        assertTrue(reviews.isEmpty());
    }

    @Test
    void getReviewForOrder_shouldReturnBobsReview_forHisOrder() {
        Order order = deliveredOrder(BOB);
        submissionService.submit(
                new Review(null, order.orderId(), BOB, 3, "Food was okay."));

        Review found = customerReviewService.getReviewForOrder(order.orderId(), BOB);

        assertNotNull(found);
        assertEquals(BOB,             found.customerId());
        assertEquals(order.orderId(), found.orderId());
        assertEquals(3,               found.rating());
    }

    @Test
    void getReviewForOrder_shouldReturnNull_whenOrderNotYetReviewed() {
        Order order = deliveredOrder(ALICE);

        Review found = customerReviewService.getReviewForOrder(order.orderId(), ALICE);

        assertNull(found, "Should return null — Alice has not reviewed this order yet");
    }

    @Test
    void hasReviewedOrder_shouldReturnFalse_beforeAliceSubmitsReview() {
        Order order = deliveredOrder(ALICE);

        assertFalse(customerReviewService.hasReviewedOrder(order.orderId(), ALICE));
    }

    @Test
    void hasReviewedOrder_shouldReturnTrue_afterAliceSubmitsReview() {
        Order order = deliveredOrder(ALICE);
        submissionService.submit(new Review(null, order.orderId(), ALICE, 5, "Great!"));

        assertTrue(customerReviewService.hasReviewedOrder(order.orderId(), ALICE));
    }

    @Test
    void getReviewById_shouldReturnReview_whenAliceFetchesHerOwnReview() {
        Order order = deliveredOrder(ALICE);
        Review saved = submissionService.submit(
                new Review(null, order.orderId(), ALICE, 5, "Loved it!"));

        Review fetched = customerReviewService.getReviewById(saved.reviewId(), ALICE);

        assertEquals(saved.reviewId(), fetched.reviewId());
        assertEquals(ALICE,            fetched.customerId());
    }

    @Test
    void deleteReview_shouldMarkAsDeleted_whenAliceRetractsHerReview() {
        // Example: Alice has 2 reviews, deletes 1 — only 1 active remains
        Order o1 = deliveredOrder(ALICE);
        Order o2 = deliveredOrder(ALICE);
        submissionService.submit(new Review(null, o1.orderId(), ALICE, 5, "Keep this one."));
        Review r2 = submissionService.submit(
                new Review(null, o2.orderId(), ALICE, 2, "Delete this one."));

        customerReviewService.deleteReview(r2.reviewId(), ALICE);

        long active = customerReviewService.getMyReviews(ALICE).stream()
                .filter(r -> !r.comment().equals("__DELETED__"))
                .count();
        assertEquals(1, active, "Only 1 active review should remain after delete");
    }

    @Test
    void getReviewById_shouldThrow_whenBobTriesToFetchAlicesReview() {
        Order order = deliveredOrder(ALICE);
        Review saved = submissionService.submit(
                new Review(null, order.orderId(), ALICE, 5, "Alice's review"));

        assertThrows(IllegalArgumentException.class, () ->
                customerReviewService.getReviewById(saved.reviewId(), BOB));
    }

    @Test
    void getReviewById_shouldThrow_whenReviewDoesNotExist() {
        assertThrows(ReviewNotFoundException.class, () ->
                customerReviewService.getReviewById("REV-ghost", ALICE));
    }

    @Test
    void deleteReview_shouldThrow_whenBobTriesToDeleteAlicesReview() {
        Order order = deliveredOrder(ALICE);
        Review saved = submissionService.submit(
                new Review(null, order.orderId(), ALICE, 5, "Alice's review"));

        assertThrows(IllegalArgumentException.class, () ->
                customerReviewService.deleteReview(saved.reviewId(), BOB));
    }

    @Test
    void getReviewForOrder_shouldThrow_whenOrderDoesNotExist() {
        assertThrows(IllegalArgumentException.class, () ->
                customerReviewService.getReviewForOrder("ORD-ghost", ALICE));
    }

    // =========================================================================
    // STUDENT D — ReviewModerationService
    // =========================================================================

    @Test
    void flagReview_shouldAddCharliesSpamReview_toFlaggedQueue() {
        Order order = deliveredOrder(CHARLIE);
        Review r = submissionService.submit(
                new Review(null, order.orderId(), CHARLIE, 1, "SPAM BUY NOW!!!"));

        moderationService.flagReview(r.reviewId(), "spam");

        List<FlaggedReview> flagged = moderationService.listFlaggedReviews();
        assertEquals(1,            flagged.size());
        assertEquals(r.reviewId(), flagged.get(0).review().reviewId());
        assertEquals("spam",       flagged.get(0).reason());
    }

    @Test
    void getReviewForModeration_shouldShowFlaggedTrueAndHiddenFalse_afterFlagging() {
        Order order = deliveredOrder(BOB);
        Review r = submissionService.submit(
                new Review(null, order.orderId(), BOB, 1, "Offensive content"));
        moderationService.flagReview(r.reviewId(), "offensive language");

        ModerationView view = moderationService.getReviewForModeration(r.reviewId());

        assertTrue(view.isFlagged());
        assertEquals("offensive language", view.flagReason());
        assertFalse(view.isHidden());
    }

    @Test
    void hideReview_shouldHideReview_andClearItFromFlagQueue() {
        Order order = deliveredOrder(CHARLIE);
        Review r = submissionService.submit(
                new Review(null, order.orderId(), CHARLIE, 1, "Inappropriate review"));
        moderationService.flagReview(r.reviewId(), "inappropriate");

        moderationService.hideReview(r.reviewId());

        assertTrue(moderationService.isHidden(r.reviewId()),
                "Review should be marked hidden");
        assertEquals(0, moderationService.listFlaggedReviews().size(),
                "Flag queue should be empty after hiding");
    }

    @Test
    void unhideReview_shouldRestoreHiddenReview_toVisible() {
        Order order = deliveredOrder(ALICE);
        Review r = submissionService.submit(
                new Review(null, order.orderId(), ALICE, 2, "Controversial review"));
        moderationService.flagReview(r.reviewId(), "disputed");
        moderationService.hideReview(r.reviewId());

        moderationService.unhideReview(r.reviewId());

        assertFalse(moderationService.isHidden(r.reviewId()));
    }

    @Test
    void listFlaggedReviews_shouldReturnBothReviews_whenTwoAreFlagged() {
        Order oB = deliveredOrder(BOB);
        Order oC = deliveredOrder(CHARLIE);
        Review rB = submissionService.submit(
                new Review(null, oB.orderId(), BOB,     1, "Spam review"));
        Review rC = submissionService.submit(
                new Review(null, oC.orderId(), CHARLIE, 1, "Offensive review"));
        moderationService.flagReview(rB.reviewId(), "spam");
        moderationService.flagReview(rC.reviewId(), "offensive");

        assertEquals(2, moderationService.listFlaggedReviews().size());
    }

    @Test
    void isHidden_shouldReturnFalse_forReviewThatWasNeverHidden() {
        Order order = deliveredOrder(ALICE);
        Review r = submissionService.submit(
                new Review(null, order.orderId(), ALICE, 5, "Good review"));

        assertFalse(moderationService.isHidden(r.reviewId()));
    }

    @Test
    void flagReview_shouldThrow_whenReviewDoesNotExist() {
        assertThrows(ReviewNotFoundException.class, () ->
                moderationService.flagReview("REV-ghost", "spam"));
    }

    @Test
    void flagReview_shouldThrow_whenReviewIsAlreadyFlagged() {
        Order order = deliveredOrder(BOB);
        Review r = submissionService.submit(
                new Review(null, order.orderId(), BOB, 1, "Bad review"));
        moderationService.flagReview(r.reviewId(), "spam");

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                moderationService.flagReview(r.reviewId(), "spam again"));

        assertTrue(ex.getMessage().contains("already flagged"));
    }

    @Test
    void flagReview_shouldThrow_whenReasonIsBlank() {
        Order order = deliveredOrder(ALICE);
        Review r = submissionService.submit(
                new Review(null, order.orderId(), ALICE, 5, "Good review"));

        assertThrows(IllegalArgumentException.class, () ->
                moderationService.flagReview(r.reviewId(), ""));
    }

    @Test
    void hideReview_shouldThrow_whenReviewIsAlreadyHidden() {
        Order order = deliveredOrder(CHARLIE);
        Review r = submissionService.submit(
                new Review(null, order.orderId(), CHARLIE, 1, "Bad"));
        moderationService.flagReview(r.reviewId(), "reason");
        moderationService.hideReview(r.reviewId());

        assertThrows(IllegalStateException.class, () ->
                moderationService.hideReview(r.reviewId()));
    }

    @Test
    void unhideReview_shouldThrow_whenReviewIsNotHidden() {
        Order order = deliveredOrder(ALICE);
        Review r = submissionService.submit(
                new Review(null, order.orderId(), ALICE, 5, "Good"));

        assertThrows(IllegalStateException.class, () ->
                moderationService.unhideReview(r.reviewId()));
    }

    @Test
    void hideReview_shouldThrow_whenReviewDoesNotExist() {
        assertThrows(ReviewNotFoundException.class, () ->
                moderationService.hideReview("REV-ghost"));
    }

    @Test
    void flaggedReviewRecord_shouldThrow_whenReviewIsNull() {
        assertThrows(IllegalArgumentException.class, () ->
                new ReviewModerationDTOs.FlaggedReview(null, "reason"));
    }

    @Test
    void flaggedReviewRecord_shouldThrow_whenReasonIsNull() {
        Order order = deliveredOrder(ALICE);
        Review r = submissionService.submit(
                new Review(null, order.orderId(), ALICE, 5, "Good"));

        assertThrows(IllegalArgumentException.class, () ->
                new ReviewModerationDTOs.FlaggedReview(r, null));
    }
}