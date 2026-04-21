package edu.classproject.tracking.command;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Invoker in the Command Pattern — queues and executes {@link TrackingCommand} objects.
 *
 * <p>Syllabus concepts demonstrated:</p>
 * <ul>
 *   <li><b>Unit 4 – Command (Behavioural Pattern):</b> Acts as the Invoker. Decouples
 *       the sender of a request from the object that performs it. Supports history
 *       tracking for potential audit or undo extensions.</li>
 *   <li><b>Unit 2 – Collections (Stack / Deque):</b> Uses an {@code ArrayDeque}
 *       as a stack to maintain command history.</li>
 *   <li><b>Unit 3 – Single Responsibility Principle:</b> Handles only command dispatch;
 *       knows nothing about the tracking domain.</li>
 * </ul>
 */
public class TrackingCommandInvoker {

    private final Deque<TrackingCommand> history = new ArrayDeque<>();

    /**
     * Executes the given command and records it in the history stack.
     *
     * @param command the command to execute
     */
    public void invoke(TrackingCommand command) {
        command.execute();
        history.push(command);
    }

    /** Returns the number of commands executed so far. */
    public int getHistorySize() { return history.size(); }

    /** Returns the last executed command, or null if history is empty. */
    public TrackingCommand peekLast() { return history.peek(); }
}
