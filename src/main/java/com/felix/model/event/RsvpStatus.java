package com.felix.model.event;

/** An invitee's answer to an invitation. */
public enum RsvpStatus {
    GOING("Going"),
    MAYBE("Maybe"),
    CANT_GO("Can't go");

    private final String label;

    RsvpStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
