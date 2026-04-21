package edu.classproject.tracking.service;

import edu.classproject.tracking.domain.OrderMilestone;

/**
 * Thrown when an attempt is made to record a milestone that violates the
 * order-lifecycle state machine rules.
 *
 * <p>Syllabus concepts demonstrated:</p>
 * <ul>
 *   <li><b>Unit 1 – UML State Machine / Protected Variations (Unit 3 GRASP):</b>
 *       Encapsulates the variation point of invalid state transitions behind a
 *       dedicated exception type, shielding callers from raw runtime errors.</li>
 *   <li><b>Unit 2 – Inheritance:</b> Extends {@link RuntimeException} — part of Java's
 *       single-rooted hierarchy under {@code Object}.</li>
 * </ul>
 */
public class InvalidMilestoneTransitionException extends RuntimeException {

    private final String orderId;
    private final OrderMilestone from;
    private final OrderMilestone to;

    public InvalidMilestoneTransitionException(String orderId,
                                               OrderMilestone from,
                                               OrderMilestone to) {
        super(String.format(
                "Invalid milestone transition for order '%s': %s → %s",
                orderId, from == null ? "<none>" : from.getLabel(), to.getLabel()));
        this.orderId = orderId;
        this.from    = from;
        this.to      = to;
    }

    public String getOrderId() { return orderId; }
    public OrderMilestone getFrom() { return from; }
    public OrderMilestone getTo()   { return to;   }
}
