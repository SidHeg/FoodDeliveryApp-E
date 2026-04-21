package edu.classproject.tracking.command;

import edu.classproject.tracking.domain.OrderMilestone;
import edu.classproject.tracking.domain.TimelineEvent;
import edu.classproject.tracking.service.TrackingService;

import java.time.Instant;

/**
 * Command that encapsulates a "record timeline event" operation.
 *
 * <p>Syllabus concepts demonstrated:</p>
 * <ul>
 *   <li><b>Unit 4 – Command (Behavioural Pattern):</b> Encapsulates all data needed to
 *       perform a {@code recordEvent} request as an object. Enables deferred execution,
 *       queuing, and potential undo. The {@code TrackingCommandInvoker} plays the
 *       Invoker role; {@code TrackingService} plays the Receiver role.</li>
 *   <li><b>Unit 3 – Single Responsibility Principle:</b> This class carries only the
 *       command data and delegates execution to the service.</li>
 * </ul>
 */
public class RecordEventCommand implements TrackingCommand {

    private final TrackingService service;
    private final String orderId;
    private final OrderMilestone milestone;
    private final String message;
    private final Instant timestamp;
    private final String actorId;

    private TimelineEvent result;

    public RecordEventCommand(TrackingService service,
                              String orderId,
                              OrderMilestone milestone,
                              String message,
                              Instant timestamp,
                              String actorId) {
        this.service   = service;
        this.orderId   = orderId;
        this.milestone = milestone;
        this.message   = message;
        this.timestamp = timestamp;
        this.actorId   = actorId;
    }

    @Override
    public void execute() {
        result = service.recordEvent(orderId, milestone, message, timestamp, actorId);
    }

    public TimelineEvent getResult() { return result; }
}
