package edu.classproject.tracking.adapter;

import edu.classproject.tracking.domain.OrderMilestone;
import edu.classproject.tracking.domain.TimelineEvent;
import edu.classproject.tracking.service.TrackingService;

import java.time.Instant;

/**
 * Adapter that translates {@link DispatchEvent} objects from the Dispatch module
 * into {@link TimelineEvent} records understood by the Tracking module.
 *
 * <p>Syllabus concepts demonstrated:</p>
 * <ul>
 *   <li><b>Unit 4 – Adapter (Structural Pattern):</b> Wraps the incompatible
 *       {@code DispatchEvent} interface and translates it into calls on the
 *       {@link TrackingService} target interface. Follows the Object Adapter variant
 *       (composition over inheritance).</li>
 *   <li><b>Unit 3 – Open-Closed Principle:</b> The tracking service and dispatch
 *       module remain unchanged; only this adapter class is added.</li>
 *   <li><b>Unit 3 – Single Responsibility Principle:</b> This class only handles
 *       translation; it contains no business logic.</li>
 * </ul>
 */
public class DispatchToTrackingAdapter {

    private final TrackingService trackingService;

    public DispatchToTrackingAdapter(TrackingService trackingService) {
        this.trackingService = trackingService;
    }

    /**
     * Translates and forwards a dispatch event to the tracking module.
     *
     * @param dispatchEvent the incoming event from the dispatch module
     * @return the recorded {@link TimelineEvent}, or null if the status is unrecognised
     */
    public TimelineEvent adapt(DispatchEvent dispatchEvent) {
        OrderMilestone milestone = translateStatus(dispatchEvent.status);
        if (milestone == null) return null;

        Instant timestamp = Instant.ofEpochMilli(dispatchEvent.epochMillis);
        String message = buildMessage(dispatchEvent);

        return trackingService.recordEvent(
                dispatchEvent.orderRef,
                milestone,
                message,
                timestamp,
                dispatchEvent.driverRef
        );
    }

    // ── Translation logic ─────────────────────────────────────────────────────

    private OrderMilestone translateStatus(String status) {
        if (status == null) return null;
        switch (status.toUpperCase()) {
            case "PICKED_UP":  return OrderMilestone.OUT_FOR_DELIVERY;
            case "COMPLETED":  return OrderMilestone.DELIVERED;
            case "FAILED":     return OrderMilestone.CANCELLED;
            default:           return null;
        }
    }

    private String buildMessage(DispatchEvent e) {
        switch (e.status.toUpperCase()) {
            case "PICKED_UP":
                return String.format("Driver %s has picked up the order.", e.driverRef);
            case "COMPLETED":
                return String.format("Driver %s completed the delivery.", e.driverRef);
            case "FAILED":
                return String.format("Delivery by driver %s failed.", e.driverRef);
            default:
                return "Dispatch status update.";
        }
    }

    /** Factory method for creating DispatchEvents in tests. */
    public static DispatchEvent createDispatchEvent(String orderRef, String driverRef,
                                              long epochMillis, String status) {
        return new DispatchEvent(orderRef, driverRef, epochMillis, status);
    }
}
