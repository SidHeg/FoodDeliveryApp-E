package edu.classproject.tracking.service;

import edu.classproject.tracking.domain.OrderMilestone;
import edu.classproject.tracking.domain.TimelineEvent;

import java.time.Instant;
import java.util.List;

/**
 * Public contract for the Live Tracking Timeline module.
 *
 * <p>All inter-module interaction with the tracking module passes through this interface.
 * Consuming modules (order, dispatch, notification, analytics) depend <em>only</em> on
 * this abstraction — never on the concrete implementation.</p>
 *
 * <p>Syllabus concepts demonstrated:</p>
 * <ul>
 *   <li><b>Unit 2 – Interface and Implementation:</b> Defines the role (what) without
 *       prescribing the implementation (how).</li>
 *   <li><b>Unit 3 – Dependency Inversion Principle (SOLID):</b> High-level modules
 *       (order, dispatch) depend on this abstraction; the low-level
 *       {@code TrackingServiceImpl} depends on it too — both point inward toward the
 *       interface, never toward each other.</li>
 *   <li><b>Unit 3 – Interface Segregation Principle:</b> This interface exposes only the
 *       methods required by consumers. Internal repo operations are hidden behind
 *       {@link edu.classproject.tracking.repository.TrackingRepository}.</li>
 *   <li><b>Unit 3 – GRASP Information Expert:</b> The tracking service is the rightful
 *       owner of timeline querying and recording responsibilities because it holds
 *       (or delegates to the holder of) the required information.</li>
 * </ul>
 */
public interface TrackingService {

    /**
     * Records a new milestone event on the timeline for the given order.
     *
     * @param orderId   unique identifier of the order
     * @param milestone the milestone reached
     * @param message   human-readable description of the event
     * @param timestamp the moment the event occurred
     * @param actorId   identifier of the actor triggering the event (e.g., "system", driver ID)
     * @return the persisted {@link TimelineEvent}
     * @throws IllegalArgumentException if orderId or milestone is null
     * @throws InvalidMilestoneTransitionException if the transition violates the state machine
     */
    TimelineEvent recordEvent(String orderId,
                              OrderMilestone milestone,
                              String message,
                              Instant timestamp,
                              String actorId);

    /**
     * Convenience overload using {@code Instant.now()} and {@code "system"} as actor.
     */
    default TimelineEvent recordEvent(String orderId, OrderMilestone milestone, String message) {
        return recordEvent(orderId, milestone, message, Instant.now(), "system");
    }

    /**
     * Returns the complete, chronologically ordered timeline for the given order.
     *
     * @param orderId unique identifier of the order
     * @return immutable list of events ordered by timestamp ascending;
     *         an <em>empty</em> list (never {@code null}) if no events exist for this order
     */
    List<TimelineEvent> getTimeline(String orderId);

    /**
     * Returns only the most recent event for the given order.
     *
     * @param orderId unique identifier of the order
     * @return the latest {@link TimelineEvent}, or {@code null} if the timeline is empty
     */
    TimelineEvent getLatestEvent(String orderId);

    /**
     * Returns true if any events have been recorded for the given order.
     */
    boolean hasTimeline(String orderId);
}
