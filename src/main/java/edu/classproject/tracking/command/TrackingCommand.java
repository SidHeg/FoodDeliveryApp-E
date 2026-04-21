package edu.classproject.tracking.command;

/**
 * Command interface — the abstraction in the Command Pattern.
 *
 * <p>Syllabus concepts demonstrated:</p>
 * <ul>
 *   <li><b>Unit 4 – Command (Behavioural Pattern):</b> Declares the single
 *       {@code execute()} contract. All concrete commands implement this.</li>
 *   <li><b>Unit 3 – Interface Segregation Principle:</b> Minimal, focused interface
 *       with a single method.</li>
 * </ul>
 */
public interface TrackingCommand {
    void execute();
}
