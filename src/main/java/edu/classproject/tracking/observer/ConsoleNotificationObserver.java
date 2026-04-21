package edu.classproject.tracking.observer;

import edu.classproject.tracking.domain.TimelineEvent;

/**
 * Console-based observer that prints a notification whenever an order reaches
 * a key milestone.
 *
 * <p>Syllabus concepts demonstrated:</p>
 * <ul>
 *   <li><b>Unit 4 – Observer (Behavioural Pattern):</b> Concrete observer implementation.
 *       Registered with the subject ({@code TrackingServiceImpl}) at runtime.</li>
 *   <li><b>Unit 3 – Single Responsibility Principle:</b> This class only handles the
 *       console notification concern; business logic lives in the service.</li>
 *   <li><b>Unit 2 – Polymorphism / Method Overriding:</b> Provides its own
 *       {@code onEventRecorded} behaviour, resolved at runtime via dynamic dispatch.</li>
 * </ul>
 */
public class ConsoleNotificationObserver implements TrackingEventObserver {

    @Override
    public void onEventRecorded(TimelineEvent event) {
        System.out.printf(
            "[NOTIFICATION] Order %-20s | %-20s | %s%n",
            event.getOrderId(),
            event.getMilestone().getLabel(),
            event.getMessage()
        );
    }
}
