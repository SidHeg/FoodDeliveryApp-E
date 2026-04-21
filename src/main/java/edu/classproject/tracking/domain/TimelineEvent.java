package edu.classproject.tracking.domain;

import java.time.Instant;
import java.util.Objects;

/**
 * Immutable domain entity representing a single milestone event on an order's timeline.
 *
 * <p>Syllabus concepts demonstrated:</p>
 * <ul>
 *   <li><b>Unit 2 – Encapsulation:</b> All fields are private and final; no setters are
 *       exposed. State is set exclusively through the constructor.</li>
 *   <li><b>Unit 2 – Value Type vs Reference Type:</b> Although a class (reference type),
 *       TimelineEvent behaves as a value type — equality is structural, not identity-based.</li>
 *   <li><b>Unit 3 – Single Responsibility Principle:</b> This class only models the data
 *       of an event. It contains no persistence, formatting, or business-rule logic.</li>
 *   <li><b>Unit 3 – Builder Pattern (Creational):</b> A nested static Builder provides a
 *       fluent, readable construction API and guards against partial initialisation.</li>
 *   <li><b>Unit 1 – Class Diagram entity:</b> Represents the TimelineEvent node in the
 *       module's UML class diagram.</li>
 * </ul>
 */
public final class TimelineEvent implements Comparable<TimelineEvent> {

    private final String orderId;
    private final OrderMilestone milestone;
    private final String message;
    private final Instant timestamp;
    private final String actorId; // who triggered the event (system, driver ID, etc.)

    // ── Private constructor: only the Builder may instantiate ──────────────────
    private TimelineEvent(Builder builder) {
        this.orderId   = Objects.requireNonNull(builder.orderId,   "orderId must not be null");
        this.milestone = Objects.requireNonNull(builder.milestone, "milestone must not be null");
        this.message   = Objects.requireNonNull(builder.message,   "message must not be null");
        this.timestamp = builder.timestamp != null ? builder.timestamp : Instant.now();
        this.actorId   = builder.actorId != null ? builder.actorId : "system";
    }

    // ── Accessors ──────────────────────────────────────────────────────────────
    public String          getOrderId()   { return orderId;   }
    public OrderMilestone  getMilestone() { return milestone; }
    public String          getMessage()   { return message;   }
    public Instant         getTimestamp() { return timestamp; }
    public String          getActorId()   { return actorId;   }

    // ── Comparable: natural order is chronological ─────────────────────────────
    @Override
    public int compareTo(TimelineEvent other) {
        return this.timestamp.compareTo(other.timestamp);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TimelineEvent)) return false;
        TimelineEvent that = (TimelineEvent) o;
        return orderId.equals(that.orderId)
                && milestone == that.milestone
                && timestamp.equals(that.timestamp);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId, milestone, timestamp);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s — %s (actor=%s)", timestamp, milestone.getLabel(), message, actorId);
    }

    // ── Builder (Creational Pattern – Unit 3) ─────────────────────────────────

    /**
     * Fluent builder for {@link TimelineEvent}.
     *
     * <p><b>Design Pattern:</b> Builder (GoF Creational). Separates the construction
     * of a complex object from its representation, allowing the same construction
     * process to create different representations.</p>
     */
    public static final class Builder {
        private String orderId;
        private OrderMilestone milestone;
        private String message;
        private Instant timestamp;
        private String actorId;

        public Builder orderId(String orderId)         { this.orderId = orderId;     return this; }
        public Builder milestone(OrderMilestone m)     { this.milestone = m;         return this; }
        public Builder message(String message)         { this.message = message;     return this; }
        public Builder timestamp(Instant timestamp)    { this.timestamp = timestamp; return this; }
        public Builder actorId(String actorId)         { this.actorId = actorId;     return this; }

        public TimelineEvent build() { return new TimelineEvent(this); }
    }
}
