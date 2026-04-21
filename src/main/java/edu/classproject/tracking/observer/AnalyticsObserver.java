package edu.classproject.tracking.observer;

import edu.classproject.tracking.domain.OrderMilestone;
import edu.classproject.tracking.domain.TimelineEvent;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Observer that collects aggregate milestone-frequency statistics for analytics.
 *
 * <p>Syllabus concepts demonstrated:</p>
 * <ul>
 *   <li><b>Unit 4 – Observer (Behavioural Pattern):</b> Second concrete observer;
 *       demonstrates that multiple observers with different behaviours can be
 *       registered on the same subject simultaneously.</li>
 *   <li><b>Unit 2 – Collections (Map / EnumMap):</b> Uses an {@code EnumMap} for
 *       O(1) keyed access by milestone type.</li>
 *   <li><b>Unit 3 – Single Responsibility Principle:</b> Handles only the analytics
 *       counting concern — isolated from notification or persistence logic.</li>
 * </ul>
 */
public class AnalyticsObserver implements TrackingEventObserver {

    private final Map<OrderMilestone, AtomicInteger> counts = new EnumMap<>(OrderMilestone.class);

    public AnalyticsObserver() {
        for (OrderMilestone m : OrderMilestone.values()) {
            counts.put(m, new AtomicInteger(0));
        }
    }

    @Override
    public void onEventRecorded(TimelineEvent event) {
        counts.get(event.getMilestone()).incrementAndGet();
    }

    /** Returns an unmodifiable snapshot of milestone counts. */
    public Map<OrderMilestone, Integer> getSnapshot() {
        Map<OrderMilestone, Integer> snapshot = new EnumMap<>(OrderMilestone.class);
        counts.forEach((milestone, count) -> snapshot.put(milestone, count.get()));
        return Collections.unmodifiableMap(snapshot);
    }

    public int getCount(OrderMilestone milestone) {
        return counts.get(milestone).get();
    }
}
