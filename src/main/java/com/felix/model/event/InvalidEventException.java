package com.felix.model.event;

import java.util.List;

/**
 * Thrown by {@link Event.Builder#build()} when the event being built is not valid.
 *
 * <p>It carries <em>every</em> problem found, not just the first one, so the UI
 * can show the user everything they need to fix in one go.</p>
 */
public class InvalidEventException extends RuntimeException {

    private final List<String> problems;

    public InvalidEventException(List<String> problems) {
        super("Invalid event: " + String.join("; ", problems));
        this.problems = List.copyOf(problems);
    }

    /** The individual validation problems, e.g. "the date must be in the future". */
    public List<String> getProblems() {
        return problems;
    }
}
