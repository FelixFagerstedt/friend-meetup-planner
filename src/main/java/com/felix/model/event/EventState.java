package com.felix.model.event;

import com.felix.model.User;

/**
 * One stage of an event's lifecycle.
 *
 * Every action has a default that refuses it. A concrete state overrides only
 * the actions it allows, so reading a state class shows exactly what is possible
 * in that stage.
 */
public interface EventState {

    String getName();

    default void open(Event event)    { throw notAllowed("open the event"); }
    default void confirm(Event event) { throw notAllowed("confirm the event"); }
    default void cancel(Event event)  { throw notAllowed("cancel the event"); }
    default void complete(Event event){ throw notAllowed("complete the event"); }

    default void rsvp(Event event, User user, RsvpStatus status) {
        throw notAllowed("RSVP");
    }

    private ActionNotAllowedException notAllowed(String action) {
        return new ActionNotAllowedException(action, getName());
    }
}
