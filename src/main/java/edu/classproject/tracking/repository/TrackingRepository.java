package edu.classproject.tracking.repository;

import edu.classproject.tracking.domain.OrderMilestone;
import edu.classproject.tracking.domain.TimelineEvent;

import java.util.List;
import java.util.Optional;

/**
 * Persistence abstraction for timeline events.
 *
 * <p>Syllabus concepts demonstrated:</p>
 * <ul>
 *   <li><b>Unit 2 – Interface and Implementation / Abstraction:</b> Decouples the
 *       service layer from any specific storage mechanism.</li>
 *   <li><b>Unit 3 – Dependency Inversion Principle:</b> {@code TrackingServiceImpl}
 *       depends on this interface, not on {@code InMemoryTrackingRepository}.</li>
 *   <li><b>Unit 3 – Open-Closed Principle:</b> New repository implementations (JPA,
 *       Redis, etc.) can be added without modifying the service.</li>
 * </ul>
 */
public interface TrackingRepository {

    /** Persists a new event. Returns the saved event. */
    TimelineEvent save(TimelineEvent event);

    /**
     * Returns all events for the given order in ascending timestamp order.
     * Returns an empty list (never null) if the order is unknown.
     */
    List<TimelineEvent> findByOrderId(String orderId);

    /**
     * Returns the most recent event for an order, or empty if none exist.
     */
    Optional<TimelineEvent> findLatestByOrderId(String orderId);

    /**
     * Returns true if at least one event exists for the given order.
     */
    boolean existsByOrderId(String orderId);

    /**
     * Returns all events with the given milestone across all orders.
     * Useful for analytics queries.
     */
    List<TimelineEvent> findByMilestone(OrderMilestone milestone);
}
