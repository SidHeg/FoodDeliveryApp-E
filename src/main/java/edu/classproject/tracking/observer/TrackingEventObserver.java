package edu.classproject.tracking.observer;

import edu.classproject.tracking.domain.TimelineEvent;

/**
 * Observer interface for tracking events.
 *
 * <p>Any module that needs to react to a new timeline event (e.g., Notification Team 14,
 * Analytics Team 17) implements this interface and registers with
 * {@code TrackingServiceImpl}.</p>
 *
 * <p>Syllabus concepts demonstrated:</p>
 * <ul>
 *   <li><b>Unit 4 – Observer (Behavioural Pattern):</b> Defines the observer role in the
 *       classic Subject–Observer pattern. The subject ({@code TrackingServiceImpl})
 *       notifies all registered observers without knowing their concrete types.</li>
 *   <li><b>Unit 3 – Dependency Inversion Principle:</b> Both subject and concrete
 *       observers depend on this interface abstraction.</li>
 *   <li><b>Unit 3 – Open-Closed Principle:</b> New observers can be added without
 *       modifying the subject.</li>
 * </ul>
 */
public interface TrackingEventObserver {

    /**
     * Called after a {@link TimelineEvent} has been successfully persisted.
     *
     * @param event the newly recorded event (never null)
     */
    void onEventRecorded(TimelineEvent event);
}
