package edu.classproject.tracking.repository;

import edu.classproject.tracking.domain.OrderMilestone;
import edu.classproject.tracking.domain.TimelineEvent;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-memory implementation of {@link TrackingRepository}.
 *
 * <p>Syllabus concepts demonstrated:</p>
 * <ul>
 *   <li><b>Unit 2 – Collections (Map, List):</b> Uses a {@code ConcurrentHashMap}
 *       keyed by orderId and a sorted {@code ArrayList} as the value to maintain
 *       chronological ordering.</li>
 *   <li><b>Unit 2 – Encapsulation:</b> The internal store is private; callers receive
 *       defensive copies, not direct references to mutable lists.</li>
 *   <li><b>Unit 3 – Single Responsibility Principle:</b> This class only knows how to
 *       store and retrieve events — no business logic lives here.</li>
 *   <li><b>Unit 3 – Singleton Pattern (Creational):</b> A single shared instance is
 *       provided via {@link #getInstance()}, ensuring a single in-memory store is
 *       shared across the application without global variables.</li>
 * </ul>
 */
public class InMemoryTrackingRepository implements TrackingRepository {

    // ── Singleton (Unit 3 Creational Pattern) ────────────────────────────────
    private static InMemoryTrackingRepository INSTANCE;

    private InMemoryTrackingRepository() {}

    /** Returns the single shared instance (lazy initialisation, not thread-safe for demo). */
    public static InMemoryTrackingRepository getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new InMemoryTrackingRepository();
        }
        return INSTANCE;
    }

    /** Resets the store — useful between test runs. */
    public static void resetInstance() { INSTANCE = null; }

    // ── Storage ───────────────────────────────────────────────────────────────
    // Map<orderId → sorted list of events>
    private final Map<String, List<TimelineEvent>> store = new ConcurrentHashMap<>();

    // ── TrackingRepository implementation ─────────────────────────────────────

    @Override
    public TimelineEvent save(TimelineEvent event) {
        Objects.requireNonNull(event, "event must not be null");
        store.computeIfAbsent(event.getOrderId(), id -> new ArrayList<>())
             .add(event);
        // Keep list sorted by timestamp after each insertion
        store.get(event.getOrderId()).sort(Comparator.comparing(TimelineEvent::getTimestamp));
        return event;
    }

    @Override
    public List<TimelineEvent> findByOrderId(String orderId) {
        List<TimelineEvent> events = store.get(orderId);
        if (events == null) return Collections.emptyList();
        return Collections.unmodifiableList(new ArrayList<>(events));
    }

    @Override
    public Optional<TimelineEvent> findLatestByOrderId(String orderId) {
        List<TimelineEvent> events = store.get(orderId);
        if (events == null || events.isEmpty()) return Optional.empty();
        return Optional.of(events.get(events.size() - 1));
    }

    @Override
    public boolean existsByOrderId(String orderId) {
        return store.containsKey(orderId) && !store.get(orderId).isEmpty();
    }

    @Override
    public List<TimelineEvent> findByMilestone(OrderMilestone milestone) {
        return store.values().stream()
                .flatMap(Collection::stream)
                .filter(e -> e.getMilestone() == milestone)
                .sorted(Comparator.comparing(TimelineEvent::getTimestamp))
                .collect(Collectors.toList());
    }
}
