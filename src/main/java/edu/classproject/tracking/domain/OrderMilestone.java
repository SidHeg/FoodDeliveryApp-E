package edu.classproject.tracking.domain;

/**
 * Enumeration of supported order lifecycle milestones.
 *
 * <p>Syllabus concepts demonstrated:</p>
 * <ul>
 *   <li><b>Unit 1 – UML State Machine:</b> Each constant maps to a named state in the
 *       order-lifecycle state machine diagram.</li>
 *   <li><b>Unit 2 – Class Attributes / Encapsulation:</b> Each constant encapsulates a
 *       human-readable label and a fixed ordinal used for transition-order validation.</li>
 *   <li><b>Unit 3 – Open-Closed Principle:</b> New milestones can be appended without
 *       modifying existing enum constants or their consumers.</li>
 * </ul>
 */
public enum OrderMilestone {

    ORDER_PLACED(0, "Order Placed"),
    ORDER_CONFIRMED(1, "Order Confirmed"),
    ORDER_PREPARED(2, "Order Prepared"),
    OUT_FOR_DELIVERY(3, "Out for Delivery"),
    DELIVERED(4, "Delivered"),
    CANCELLED(5, "Cancelled"),
    REFUND_INITIATED(6, "Refund Initiated");

    private final int step;
    private final String label;

    OrderMilestone(int step, String label) {
        this.step = step;
        this.label = label;
    }

    public int getStep() { return step; }
    public String getLabel() { return label; }

    /** Returns true if transitioning to {@code next} is a valid forward move. */
    public boolean canTransitionTo(OrderMilestone next) {
        if (this == DELIVERED || this == CANCELLED) return false;
        if (next == CANCELLED) return true;
        if (next == REFUND_INITIATED) return this == DELIVERED || this == CANCELLED;
        return next.step == this.step + 1;
    }

    @Override
    public String toString() { return label; }
}
