package edu.classproject.tracking;

import edu.classproject.tracking.adapter.DispatchToTrackingAdapter;
import edu.classproject.tracking.domain.OrderMilestone;
import edu.classproject.tracking.domain.TimelineEvent;
import edu.classproject.tracking.facade.TrackingFacade;
import edu.classproject.tracking.iterator.TimelineIterator;
import edu.classproject.tracking.observer.AnalyticsObserver;
import edu.classproject.tracking.repository.InMemoryTrackingRepository;
import edu.classproject.tracking.service.InvalidMilestoneTransitionException;
import edu.classproject.tracking.service.TrackingServiceImpl;
import org.junit.jupiter.api.*;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Live Tracking Timeline module.
 *
 * <p>Covers happy-path flows, edge cases, and all acceptance criteria
 * defined in {@code docs/TEAM_MODULE_SPLIT.md} for Team 13.</p>
 */
@DisplayName("Live Tracking Timeline — Unit Tests")
class TrackingModuleTest {

    private InMemoryTrackingRepository repo;
    private TrackingServiceImpl service;
    private AnalyticsObserver analytics;

    @BeforeEach
    void setUp() {
        InMemoryTrackingRepository.resetInstance();
        repo      = InMemoryTrackingRepository.getInstance();
        service   = new TrackingServiceImpl(repo);
        analytics = new AnalyticsObserver();
        service.addObserver(analytics);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Happy-path: full lifecycle
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Full happy-path: ORDER_PLACED → DELIVERED produces 5 ordered events")
    void fullLifecycle_producesOrderedTimeline() {
        String orderId = "ORD-001";
        service.recordEvent(orderId, OrderMilestone.ORDER_PLACED,     "Placed",        Instant.ofEpochMilli(1000), "system");
        service.recordEvent(orderId, OrderMilestone.ORDER_CONFIRMED,  "Confirmed",     Instant.ofEpochMilli(2000), "system");
        service.recordEvent(orderId, OrderMilestone.ORDER_PREPARED,   "Prepared",      Instant.ofEpochMilli(3000), "system");
        service.recordEvent(orderId, OrderMilestone.OUT_FOR_DELIVERY, "Out",           Instant.ofEpochMilli(4000), "DRV-1");
        service.recordEvent(orderId, OrderMilestone.DELIVERED,        "Delivered",     Instant.ofEpochMilli(5000), "DRV-1");

        List<TimelineEvent> timeline = service.getTimeline(orderId);

        assertEquals(5, timeline.size());
        assertEquals(OrderMilestone.ORDER_PLACED,     timeline.get(0).getMilestone());
        assertEquals(OrderMilestone.DELIVERED,        timeline.get(4).getMilestone());
        // Verify chronological ordering
        for (int i = 1; i < timeline.size(); i++) {
            assertTrue(timeline.get(i).getTimestamp().isAfter(timeline.get(i - 1).getTimestamp()));
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Acceptance criterion: empty timeline for unknown order
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Querying unknown order returns empty list, not null")
    void unknownOrder_returnsEmptyList() {
        List<TimelineEvent> timeline = service.getTimeline("UNKNOWN-999");
        assertNotNull(timeline);
        assertTrue(timeline.isEmpty());
    }

    @Test
    @DisplayName("hasTimeline returns false for order with no events")
    void hasTimeline_falseForUnknownOrder() {
        assertFalse(service.hasTimeline("NO-SUCH-ORDER"));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // State-machine transition validation
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("First event must be ORDER_PLACED; anything else throws")
    void firstEvent_mustBeOrderPlaced() {
        assertThrows(InvalidMilestoneTransitionException.class, () ->
            service.recordEvent("ORD-002", OrderMilestone.ORDER_CONFIRMED, "Skipped placed")
        );
    }

    @Test
    @DisplayName("Illegal forward jump (PLACED → OUT_FOR_DELIVERY) throws")
    void illegalJump_throws() {
        service.recordEvent("ORD-003", OrderMilestone.ORDER_PLACED, "Placed");
        assertThrows(InvalidMilestoneTransitionException.class, () ->
            service.recordEvent("ORD-003", OrderMilestone.OUT_FOR_DELIVERY, "Skip ahead")
        );
    }

    @Test
    @DisplayName("Cancellation is valid from any non-terminal state")
    void cancellation_validFromAnyState() {
        service.recordEvent("ORD-004", OrderMilestone.ORDER_PLACED, "Placed");
        service.recordEvent("ORD-004", OrderMilestone.ORDER_CONFIRMED, "Confirmed");
        assertDoesNotThrow(() ->
            service.recordEvent("ORD-004", OrderMilestone.CANCELLED, "Customer cancelled")
        );
    }

    @Test
    @DisplayName("Recording event on a DELIVERED order throws")
    void recordAfterDelivery_throws() {
        String orderId = "ORD-005";
        service.recordEvent(orderId, OrderMilestone.ORDER_PLACED,     "p", Instant.ofEpochMilli(1), "s");
        service.recordEvent(orderId, OrderMilestone.ORDER_CONFIRMED,  "c", Instant.ofEpochMilli(2), "s");
        service.recordEvent(orderId, OrderMilestone.ORDER_PREPARED,   "p", Instant.ofEpochMilli(3), "s");
        service.recordEvent(orderId, OrderMilestone.OUT_FOR_DELIVERY, "o", Instant.ofEpochMilli(4), "d");
        service.recordEvent(orderId, OrderMilestone.DELIVERED,        "d", Instant.ofEpochMilli(5), "d");

        assertThrows(InvalidMilestoneTransitionException.class, () ->
            service.recordEvent(orderId, OrderMilestone.OUT_FOR_DELIVERY, "invalid repeat")
        );
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Observer pattern tests
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("AnalyticsObserver counts milestones correctly")
    void analyticsObserver_countsCorrectly() {
        service.recordEvent("ORD-006", OrderMilestone.ORDER_PLACED,    "p");
        service.recordEvent("ORD-007", OrderMilestone.ORDER_PLACED,    "p");
        service.recordEvent("ORD-007", OrderMilestone.ORDER_CONFIRMED, "c");

        assertEquals(2, analytics.getCount(OrderMilestone.ORDER_PLACED));
        assertEquals(1, analytics.getCount(OrderMilestone.ORDER_CONFIRMED));
        assertEquals(0, analytics.getCount(OrderMilestone.DELIVERED));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Iterator pattern tests
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("TimelineIterator with no filter traverses all events")
    void timelineIterator_noFilter_traversesAll() {
        String orderId = "ORD-008";
        service.recordEvent(orderId, OrderMilestone.ORDER_PLACED,    "p", Instant.ofEpochMilli(1), "s");
        service.recordEvent(orderId, OrderMilestone.ORDER_CONFIRMED, "c", Instant.ofEpochMilli(2), "s");

        TimelineIterator iter = new TimelineIterator(service.getTimeline(orderId));
        int count = 0;
        while (iter.hasNext()) { iter.next(); count++; }
        assertEquals(2, count);
    }

    @Test
    @DisplayName("TimelineIterator with milestone filter returns only matching events")
    void timelineIterator_milestoneFilter_returnsOnlyMatching() {
        String orderId = "ORD-009";
        service.recordEvent(orderId, OrderMilestone.ORDER_PLACED,    "p", Instant.ofEpochMilli(1), "s");
        service.recordEvent(orderId, OrderMilestone.ORDER_CONFIRMED, "c", Instant.ofEpochMilli(2), "s");

        TimelineIterator iter = new TimelineIterator(
                service.getTimeline(orderId), OrderMilestone.ORDER_PLACED);
        assertTrue(iter.hasNext());
        assertEquals(OrderMilestone.ORDER_PLACED, iter.next().getMilestone());
        assertFalse(iter.hasNext());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Adapter pattern tests
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("DispatchToTrackingAdapter translates PICKED_UP to OUT_FOR_DELIVERY")
    void adapter_pickedUp_mapsToOutForDelivery() {
        // Precondition: order must be in PREPARED state
        service.recordEvent("ORD-010", OrderMilestone.ORDER_PLACED,    "p", Instant.ofEpochMilli(1), "s");
        service.recordEvent("ORD-010", OrderMilestone.ORDER_CONFIRMED, "c", Instant.ofEpochMilli(2), "s");
        service.recordEvent("ORD-010", OrderMilestone.ORDER_PREPARED,  "r", Instant.ofEpochMilli(3), "s");

        DispatchToTrackingAdapter adapter = new DispatchToTrackingAdapter(service);
        var dispatchEvent = DispatchToTrackingAdapter.createDispatchEvent(
                "ORD-010", "DRV-42", 4000L, "PICKED_UP");
        TimelineEvent result = adapter.adapt(dispatchEvent);

        assertNotNull(result);
        assertEquals(OrderMilestone.OUT_FOR_DELIVERY, result.getMilestone());
        assertEquals("DRV-42", result.getActorId());
    }

    @Test
    @DisplayName("Adapter returns null for unrecognised dispatch status")
    void adapter_unknownStatus_returnsNull() {
        DispatchToTrackingAdapter adapter = new DispatchToTrackingAdapter(service);
        var dispatchEvent = DispatchToTrackingAdapter.createDispatchEvent(
                "ORD-999", "DRV-99", 1000L, "UNKNOWN_STATUS");
        assertNull(adapter.adapt(dispatchEvent));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Facade smoke test
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("TrackingFacade full lifecycle produces 5-event timeline")
    void facade_fullLifecycle_works() {
        InMemoryTrackingRepository.resetInstance();
        TrackingFacade facade = TrackingFacade.create();
        String orderId = "ORD-FACADE-01";

        facade.orderPlaced(orderId);
        facade.orderConfirmed(orderId);
        facade.orderPrepared(orderId);
        facade.outForDelivery(orderId, "DRV-7");
        facade.delivered(orderId, "DRV-7");

        List<TimelineEvent> timeline = facade.getTimeline(orderId);
        assertEquals(5, timeline.size());
        assertEquals(OrderMilestone.DELIVERED, timeline.get(4).getMilestone());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Builder pattern test
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("TimelineEvent.Builder produces correct immutable entity")
    void builder_producesCorrectEvent() {
        Instant now = Instant.now();
        TimelineEvent event = new TimelineEvent.Builder()
                .orderId("ORD-B01")
                .milestone(OrderMilestone.ORDER_PLACED)
                .message("Test message")
                .timestamp(now)
                .actorId("test-actor")
                .build();

        assertEquals("ORD-B01",                  event.getOrderId());
        assertEquals(OrderMilestone.ORDER_PLACED, event.getMilestone());
        assertEquals("Test message",              event.getMessage());
        assertEquals(now,                         event.getTimestamp());
        assertEquals("test-actor",                event.getActorId());
    }

    @Test
    @DisplayName("TimelineEvent.Builder throws NullPointerException for missing required fields")
    void builder_missingOrderId_throws() {
        assertThrows(NullPointerException.class, () ->
            new TimelineEvent.Builder()
                .milestone(OrderMilestone.ORDER_PLACED)
                .message("msg")
                .build()
        );
    }
}
