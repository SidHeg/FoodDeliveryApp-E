package edu.classproject.tracking.service;

import edu.classproject.tracking.domain.OrderMilestone;
import edu.classproject.tracking.domain.TimelineEvent;
import edu.classproject.tracking.observer.TrackingEventObserver;
import edu.classproject.tracking.repository.TrackingRepository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Concrete implementation of {@link TrackingService}.
 *
 * <p>Responsibilities:</p>
 * <ol>
 *   <li>Validate milestone state-machine transitions before persisting.</li>
 *   <li>Delegate storage to the injected {@link TrackingRepository}.</li>
 *   <li>Notify registered observers after every successful event recording.</li>
 * </ol>
 *
 * <p>Syllabus concepts demonstrated:</p>
 * <ul>
 *   <li><b>Unit 2 – Abstraction / Interface and Implementation:</b> Implements
 *       {@link TrackingService}; constructor receives a {@link TrackingRepository}
 *       interface, not a concrete class.</li>
 *   <li><b>Unit 2 – Constructor Role:</b> Dependency injection is performed through
 *       the constructor, enforcing mandatory collaborators at creation time.</li>
 *   <li><b>Unit 3 – High Cohesion (GRASP):</b> This class focuses solely on
 *       coordinating validation, persistence, and notification — no storage logic
 *       leaks into it.</li>
 *   <li><b>Unit 3 – Low Coupling (GRASP):</b> The service knows only the
 *       {@link TrackingRepository} and {@link TrackingEventObserver} interfaces.</li>
 *   <li><b>Unit 4 – Observer / Behavioural Pattern:</b> Maintains a list of
 *       {@link TrackingEventObserver} instances and notifies them after each event,
 *       decoupling the tracking module from notification/analytics side-effects.</li>
 *   <li><b>Unit 1 – Sequence Diagram subject:</b> The flow
 *       {@code recordEvent → validate → save → notifyObservers} maps directly to the
 *       module's sequence diagram.</li>
 * </ul>
 */
public class TrackingServiceImpl implements TrackingService {

    private final TrackingRepository repository;

    // Observer list — supports any number of listeners (Unit 4 Observer Pattern)
    private final List<TrackingEventObserver> observers = new ArrayList<>();

    /**
     * Constructs the service with the required repository collaborator.
     *
     * @param repository the persistence abstraction (injected, never null)
     */
    public TrackingServiceImpl(TrackingRepository repository) {
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
    }

    // ── Observer registration ─────────────────────────────────────────────────

    public void addObserver(TrackingEventObserver observer) {
        if (observer != null) observers.add(observer);
    }

    public void removeObserver(TrackingEventObserver observer) {
        observers.remove(observer);
    }

    // ── TrackingService implementation ────────────────────────────────────────

    @Override
    public TimelineEvent recordEvent(String orderId,
                                     OrderMilestone milestone,
                                     String message,
                                     Instant timestamp,
                                     String actorId) {
        Objects.requireNonNull(orderId,   "orderId must not be null");
        Objects.requireNonNull(milestone, "milestone must not be null");
        Objects.requireNonNull(message,   "message must not be null");
        Objects.requireNonNull(timestamp, "timestamp must not be null");

        // ── State-machine validation (Unit 1 – State Machine) ─────────────────
        validateTransition(orderId, milestone);

        // ── Build immutable event (Unit 3 – Builder Pattern) ──────────────────
        TimelineEvent event = new TimelineEvent.Builder()
                .orderId(orderId)
                .milestone(milestone)
                .message(message)
                .timestamp(timestamp)
                .actorId(actorId)
                .build();

        // ── Persist via repository interface (Unit 3 – DIP) ───────────────────
        TimelineEvent saved = repository.save(event);

        // ── Notify observers (Unit 4 – Observer Pattern) ──────────────────────
        notifyObservers(saved);

        return saved;
    }

    @Override
    public List<TimelineEvent> getTimeline(String orderId) {
        Objects.requireNonNull(orderId, "orderId must not be null");
        return repository.findByOrderId(orderId); // empty list for unknown order
    }

    @Override
    public TimelineEvent getLatestEvent(String orderId) {
        Objects.requireNonNull(orderId, "orderId must not be null");
        return repository.findLatestByOrderId(orderId).orElse(null);
    }

    @Override
    public boolean hasTimeline(String orderId) {
        return repository.existsByOrderId(orderId);
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    /**
     * Validates that recording {@code next} milestone is a legal transition from the
     * order's current last-recorded milestone (if any).
     *
     * <p>Maps to the state machine diagram in the module's UML documentation.</p>
     */
    private void validateTransition(String orderId, OrderMilestone next) {
        TimelineEvent latest = repository.findLatestByOrderId(orderId).orElse(null);
        if (latest == null) {
            // First event: only ORDER_PLACED is legal
            if (next != OrderMilestone.ORDER_PLACED) {
                throw new InvalidMilestoneTransitionException(orderId, null, next);
            }
            return;
        }
        OrderMilestone current = latest.getMilestone();
        if (!current.canTransitionTo(next)) {
            throw new InvalidMilestoneTransitionException(orderId, current, next);
        }
    }

    private void notifyObservers(TimelineEvent event) {
        for (TrackingEventObserver observer : observers) {
            try {
                observer.onEventRecorded(event);
            } catch (Exception e) {
                // Observer failures must never crash the core tracking flow
                System.err.println("[TrackingService] Observer error: " + e.getMessage());
            }
        }
    }
}
