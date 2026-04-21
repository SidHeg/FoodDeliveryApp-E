package edu.classproject.tracking.iterator;

import edu.classproject.tracking.domain.OrderMilestone;
import edu.classproject.tracking.domain.TimelineEvent;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Custom iterator that traverses a timeline and optionally filters by milestone type.
 *
 * <p>Syllabus concepts demonstrated:</p>
 * <ul>
 *   <li><b>Unit 4 – Iterator (Behavioural Pattern):</b> Implements {@link Iterator}
 *       to provide sequential access to timeline events without exposing the underlying
 *       list structure. Supports an optional milestone filter, demonstrating how the
 *       Iterator can encapsulate traversal policy.</li>
 *   <li><b>Unit 2 – Generics / Collections:</b> Implements {@code Iterator<TimelineEvent>},
 *       type-safe iteration over domain objects.</li>
 *   <li><b>Unit 3 – Single Responsibility Principle:</b> Traversal and filtering logic
 *       is encapsulated here, not scattered across the service.</li>
 * </ul>
 */
public class TimelineIterator implements Iterator<TimelineEvent> {

    private final List<TimelineEvent> events;
    private final OrderMilestone filter; // null = no filter
    private int cursor;
    private TimelineEvent nextEvent;

    public TimelineIterator(List<TimelineEvent> events) {
        this(events, null);
    }

    public TimelineIterator(List<TimelineEvent> events, OrderMilestone filter) {
        this.events = events;
        this.filter = filter;
        this.cursor = 0;
        advance();
    }

    /** Pre-fetches the next matching event for {@link #hasNext()} / {@link #next()}. */
    private void advance() {
        nextEvent = null;
        while (cursor < events.size()) {
            TimelineEvent candidate = events.get(cursor++);
            if (filter == null || candidate.getMilestone() == filter) {
                nextEvent = candidate;
                break;
            }
        }
    }

    @Override
    public boolean hasNext() { return nextEvent != null; }

    @Override
    public TimelineEvent next() {
        if (!hasNext()) throw new NoSuchElementException("No more timeline events");
        TimelineEvent current = nextEvent;
        advance();
        return current;
    }
}
