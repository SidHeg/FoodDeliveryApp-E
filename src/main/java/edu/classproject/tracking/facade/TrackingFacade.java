package edu.classproject.tracking.facade;

import edu.classproject.tracking.domain.OrderMilestone;
import edu.classproject.tracking.domain.TimelineEvent;
import edu.classproject.tracking.iterator.TimelineIterator;
import edu.classproject.tracking.observer.AnalyticsObserver;
import edu.classproject.tracking.observer.ConsoleNotificationObserver;
import edu.classproject.tracking.repository.InMemoryTrackingRepository;
import edu.classproject.tracking.service.TrackingService;
import edu.classproject.tracking.service.TrackingServiceImpl;

import java.util.List;

/**
 * Simplified entry point for consuming modules (order, dispatch, notification).
 *
 * <p>The Facade wires up all internal collaborators (repository, service, observers)
 * and exposes only the operations that external teams need. Consumers have no
 * visibility into the module's internal structure.</p>
 *
 * <p>Syllabus concepts demonstrated:</p>
 * <ul>
 *   <li><b>Unit 4 – Façade (Structural Pattern):</b> Provides a unified, simplified
 *       interface to the tracking subsystem. Hides the complexity of wiring observers,
 *       the repository, and the service from external callers.</li>
 *   <li><b>Unit 3 – Low Coupling (GRASP):</b> Other modules interact with the tracking
 *       module exclusively through this facade — no direct coupling to internal classes.</li>
 *   <li><b>Unit 3 – Factory Method (Creational):</b> {@link #create()} acts as a simple
 *       factory that assembles and returns a fully configured facade instance.</li>
 *   <li><b>Unit 3 – Dependency Inversion:</b> The facade instantiates concrete classes
 *       internally so that callers only depend on this facade and the domain types.</li>
 * </ul>
 */
public class TrackingFacade {

    private final TrackingService service;
    private final AnalyticsObserver analyticsObserver;

    private TrackingFacade(TrackingService service, AnalyticsObserver analyticsObserver) {
        this.service = service;
        this.analyticsObserver = analyticsObserver;
    }

    /**
     * Factory method: assembles and returns a fully configured {@link TrackingFacade}.
     *
     * <p><b>Design Pattern:</b> Static Factory Method (GoF Creational variant). Provides
     * a named, descriptive construction point instead of a bare constructor.</p>
     */
    public static TrackingFacade create() {
        InMemoryTrackingRepository repo = InMemoryTrackingRepository.getInstance();
        TrackingServiceImpl svc = new TrackingServiceImpl(repo);

        // Register default observers
        svc.addObserver(new ConsoleNotificationObserver());
        AnalyticsObserver analytics = new AnalyticsObserver();
        svc.addObserver(analytics);

        return new TrackingFacade(svc, analytics);
    }

    // ── Simplified public API ──────────────────────────────────────────────────

    /** Records the ORDER_PLACED milestone for a new order. */
    public TimelineEvent orderPlaced(String orderId) {
        return service.recordEvent(orderId, OrderMilestone.ORDER_PLACED,
                "Order received and queued for confirmation.");
    }

    /** Records the ORDER_CONFIRMED milestone. */
    public TimelineEvent orderConfirmed(String orderId) {
        return service.recordEvent(orderId, OrderMilestone.ORDER_CONFIRMED,
                "Restaurant has confirmed the order.");
    }

    /** Records the ORDER_PREPARED milestone. */
    public TimelineEvent orderPrepared(String orderId) {
        return service.recordEvent(orderId, OrderMilestone.ORDER_PREPARED,
                "Order is ready for pickup by delivery partner.");
    }

    /** Records the OUT_FOR_DELIVERY milestone with the driver's ID. */
    public TimelineEvent outForDelivery(String orderId, String driverId) {
        return service.recordEvent(orderId, OrderMilestone.OUT_FOR_DELIVERY,
                "Order picked up by driver.", java.time.Instant.now(), driverId);
    }

    /** Records the DELIVERED milestone. */
    public TimelineEvent delivered(String orderId, String driverId) {
        return service.recordEvent(orderId, OrderMilestone.DELIVERED,
                "Order delivered to customer.", java.time.Instant.now(), driverId);
    }

    /** Records the CANCELLED milestone. */
    public TimelineEvent cancelled(String orderId, String reason) {
        return service.recordEvent(orderId, OrderMilestone.CANCELLED, reason);
    }

    /** Returns the full timeline for the given order. */
    public List<TimelineEvent> getTimeline(String orderId) {
        return service.getTimeline(orderId);
    }

    /** Returns a filtered iterator over the timeline for a given milestone. */
    public TimelineIterator iterateByMilestone(String orderId, OrderMilestone filter) {
        return new TimelineIterator(service.getTimeline(orderId), filter);
    }

    /** Returns the latest event for the order, or null. */
    public TimelineEvent getLatestEvent(String orderId) {
        return service.getLatestEvent(orderId);
    }

    /** Exposes analytics data (milestone counts). */
    public AnalyticsObserver getAnalytics() { return analyticsObserver; }
}
