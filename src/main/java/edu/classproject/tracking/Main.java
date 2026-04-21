package edu.classproject.tracking;

import edu.classproject.tracking.adapter.DispatchEvent;
import edu.classproject.tracking.adapter.DispatchToTrackingAdapter;
import edu.classproject.tracking.command.RecordEventCommand;
import edu.classproject.tracking.command.TrackingCommandInvoker;
import edu.classproject.tracking.domain.OrderMilestone;
import edu.classproject.tracking.domain.TimelineEvent;
import edu.classproject.tracking.facade.TrackingFacade;
import edu.classproject.tracking.iterator.TimelineIterator;
import edu.classproject.tracking.repository.InMemoryTrackingRepository;
import edu.classproject.tracking.service.InvalidMilestoneTransitionException;
import edu.classproject.tracking.service.TrackingServiceImpl;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Interactive demo of the Order Tracking Module.
 *
 * Demonstrates all major design patterns in the module:
 *   - Facade        : TrackingFacade as the main entry point
 *   - Observer      : ConsoleNotificationObserver + AnalyticsObserver
 *   - Command       : TrackingCommandInvoker + RecordEventCommand
 *   - Adapter       : DispatchToTrackingAdapter translating external events
 *   - Iterator      : TimelineIterator filtering by milestone
 *   - Builder       : TimelineEvent.Builder
 *   - Repository    : InMemoryTrackingRepository
 */
public class Main {

    static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault());

    static final String DIVIDER  = "═".repeat(65);
    static final String THIN     = "─".repeat(65);

    public static void main(String[] args) throws InterruptedException {

        print(DIVIDER);
        print("  ORDER TRACKING MODULE — FULL DEMO");
        print(DIVIDER);

        // ── DEMO 1: Happy Path via Facade ─────────────────────────────────────
        section("DEMO 1: Happy Path — Order ORD-001 (via Facade)");
        print("  The Facade wires up all internal components and exposes a");
        print("  clean API. Observers fire automatically on each event.\n");

        TrackingFacade facade = TrackingFacade.create();

        step("Placing order...");
        facade.orderPlaced("ORD-001");
        pause();

        step("Restaurant confirms...");
        facade.orderConfirmed("ORD-001");
        pause();

        step("Food is prepared...");
        facade.orderPrepared("ORD-001");
        pause();

        step("Driver picks up...");
        facade.outForDelivery("ORD-001", "DRV-42");
        pause();

        step("Order delivered!");
        facade.delivered("ORD-001", "DRV-42");

        printTimeline("ORD-001", facade.getTimeline("ORD-001"));

        // ── DEMO 2: Cancellation Path ─────────────────────────────────────────
        section("DEMO 2: Cancellation — Order ORD-002");

        facade.orderPlaced("ORD-002");
        facade.orderConfirmed("ORD-002");
        pause();
        step("Customer cancels after confirmation...");
        facade.cancelled("ORD-002", "Customer requested cancellation.");

        printTimeline("ORD-002", facade.getTimeline("ORD-002"));

        // ── DEMO 3: Invalid Transition ────────────────────────────────────────
        section("DEMO 3: Invalid Milestone Transition (Exception Handling)");
        print("  Attempting to skip ORDER_CONFIRMED → jump straight to DELIVERED...\n");

        TrackingFacade facade2 = TrackingFacade.create();
        facade2.orderPlaced("ORD-003");
        try {
            // Manually use the service to attempt an illegal jump
            InMemoryTrackingRepository repo = InMemoryTrackingRepository.getInstance();
            TrackingServiceImpl svc = new TrackingServiceImpl(repo);
            svc.recordEvent("ORD-003", OrderMilestone.DELIVERED, "Skipping steps!");
        } catch (InvalidMilestoneTransitionException e) {
            print("  ✗ Caught expected exception: " + e.getMessage());
        }
        print("  ✓ Module correctly rejected the invalid transition.\n");

        // ── DEMO 4: Command Pattern ───────────────────────────────────────────
        section("DEMO 4: Command Pattern — Queued Event Recording");
        print("  Commands encapsulate event-recording requests, decouple");
        print("  the caller from execution, and maintain an audit history.\n");

        InMemoryTrackingRepository repo = InMemoryTrackingRepository.getInstance();
        TrackingServiceImpl svc = new TrackingServiceImpl(repo);
        TrackingCommandInvoker invoker = new TrackingCommandInvoker();

        invoker.invoke(new RecordEventCommand(svc, "ORD-004",
                OrderMilestone.ORDER_PLACED, "Queued: order placed.", Instant.now(), "system"));
        invoker.invoke(new RecordEventCommand(svc, "ORD-004",
                OrderMilestone.ORDER_CONFIRMED, "Queued: restaurant confirmed.", Instant.now(), "system"));
        invoker.invoke(new RecordEventCommand(svc, "ORD-004",
                OrderMilestone.ORDER_PREPARED, "Queued: food ready.", Instant.now(), "system"));

        print("  Commands executed: " + invoker.getHistorySize());
        print("  Last command: " + invoker.peekLast());
        printTimeline("ORD-004", svc.getTimeline("ORD-004"));

        // ── DEMO 5: Adapter Pattern ───────────────────────────────────────────
        section("DEMO 5: Adapter Pattern — Dispatch System Integration");
        print("  The Dispatch module speaks a different language (DispatchEvent).");
        print("  The Adapter translates it into TrackingService calls.\n");

        TrackingFacade facade3 = TrackingFacade.create();
        InMemoryTrackingRepository repo3 = InMemoryTrackingRepository.getInstance();
        TrackingServiceImpl svc3 = new TrackingServiceImpl(repo3);
        DispatchToTrackingAdapter adapter = new DispatchToTrackingAdapter(svc3);

        // Simulate Dispatch module sending raw events
        facade3.orderPlaced("ORD-005");
        facade3.orderConfirmed("ORD-005");
        facade3.orderPrepared("ORD-005");

        step("Dispatch system fires PICKED_UP event...");
        DispatchEvent pickupEvt = DispatchToTrackingAdapter.createDispatchEvent(
                "ORD-005", "DRV-99", Instant.now().toEpochMilli(), "PICKED_UP");
        TimelineEvent adapted = adapter.adapt(pickupEvt);
        print("  Adapted → " + adapted);

        step("Dispatch system fires COMPLETED event...");
        DispatchEvent completedEvt = DispatchToTrackingAdapter.createDispatchEvent(
                "ORD-005", "DRV-99", Instant.now().toEpochMilli(), "COMPLETED");
        TimelineEvent completed = adapter.adapt(completedEvt);
        print("  Adapted → " + completed + "\n");

        // ── DEMO 6: Iterator Pattern ──────────────────────────────────────────
        section("DEMO 6: Iterator Pattern — Filtering Timeline by Milestone");
        print("  Iterating ORD-001's timeline, showing only OUT_FOR_DELIVERY events.\n");

        TimelineIterator it = facade.iterateByMilestone("ORD-001", OrderMilestone.OUT_FOR_DELIVERY);
        int found = 0;
        while (it.hasNext()) {
            TimelineEvent e = it.next();
            print("  → " + e);
            found++;
        }
        if (found == 0) print("  (no matching events)");
        print("");

        // ── DEMO 7: Analytics Summary ─────────────────────────────────────────
        section("DEMO 7: Analytics Observer — Milestone Frequency Report");
        print("  The AnalyticsObserver counted every event fired through facade.\n");

        Map<OrderMilestone, Integer> snapshot = facade.getAnalytics().getSnapshot();
        print(String.format("  %-22s  %s", "Milestone", "Count"));
        print("  " + THIN.substring(0, 35));
        for (OrderMilestone m : OrderMilestone.values()) {
            int count = snapshot.getOrDefault(m, 0);
            if (count > 0) {
                print(String.format("  %-22s  %d", m.getLabel(), count));
            }
        }

        // ── DONE ──────────────────────────────────────────────────────────────
        print("\n" + DIVIDER);
        print("  ALL DEMOS COMPLETE");
        print(DIVIDER + "\n");
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    static void section(String title) {
        print("\n" + DIVIDER);
        print("  " + title);
        print(DIVIDER);
    }

    static void step(String msg) {
        print("  » " + msg);
    }

    static void print(String msg) {
        System.out.println(msg);
    }

    static void pause() throws InterruptedException {
        Thread.sleep(10); // small delay so timestamps differ
    }

    static void printTimeline(String orderId, List<TimelineEvent> events) {
        print("\n  Timeline for " + orderId + ":");
        print("  " + THIN);
        for (TimelineEvent e : events) {
            print(String.format("  [%s]  %-20s  %s",
                    FMT.format(e.getTimestamp()),
                    e.getMilestone().getLabel(),
                    e.getMessage()));
        }
        print("  " + THIN + "\n");
    }
}
