package com.felix.model.event;

/**
 * Thrown when an action is not allowed in the event's current lifecycle state,
 * for example an RSVP to a cancelled event.
 */
public class ActionNotAllowedException extends IllegalStateException {

    private final String action;
    private final String stateName;

    public ActionNotAllowedException(String action, String stateName) {
        super("Cannot " + action + ": the event is " + stateName);
        this.action = action;
        this.stateName = stateName;
    }

     
    public String getAction() {
        return action;
    }

   
    public String getStateName() {
        return stateName;
    }
}
