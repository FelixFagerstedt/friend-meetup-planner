package com.felix.model.event;

import com.felix.model.User;
import com.felix.model.invite.Invitee;

/**
 * One stage of an event's lifecycle.
 *
 * <h2>Design pattern: State (behavioral)</h2>
 *
 * <p>An event behaves differently depending on its stage: you can RSVP to an open
 * event but not to a cancelled one. Instead of an {@code if/switch} on a status
 * field inside every method of {@link Event}, each stage is its own class, and
 * {@code Event} hands every action to its current state object.</p>
 *
 * <ul>
 *   <li><b>Context</b>: {@link Event}. It holds the current state and forwards
 *       actions to it.</li>
 *   <li><b>State</b>: this interface.</li>
 *   <li><b>Concrete states</b>: {@link DraftState}, {@link OpenState},
 *       {@link ConfirmedState}, {@link CancelledState}, {@link CompletedState}.</li>
 * </ul>
 *
 * <p>Every action has a default that refuses it. A concrete state overrides
 * only the actions it allows, so reading a state class shows exactly what is
 * possible in that stage. Adding a new stage later means adding one class,
 * without touching the others.</p>
 */
public interface EventState {

    /** Name shown to users, e.g. "Open". */
    String getName();

    /** Draft &rarr; Open: invitations go out and RSVPs start. */
    default void open(Event event) {
        throw notAllowed("open the event");
    }

    /** Open &rarr; Confirmed: the plan is fixed. */
    default void confirm(Event event) {
        throw notAllowed("confirm the event");
    }

    /** Any active stage &rarr; Cancelled. */
    default void cancel(Event event) {
        throw notAllowed("cancel the event");
    }

    /** Confirmed &rarr; Completed: the meetup has happened. */
    default void complete(Event event) {
        throw notAllowed("complete the event");
    }

    /** Invite more friends or groups. */
    default void invite(Event event, Invitee invitee) {
        throw notAllowed("invite people");
    }

    /** An invitee answers Going, Maybe or Can't go. */
    default void rsvp(Event event, User user, RsvpStatus status) {
        throw notAllowed("RSVP");
    }

    /** Change the plan, e.g. a new time or place. */
    default void edit(Event event, Runnable change) {
        throw notAllowed("edit the event");
    }

    private ActionNotAllowedException notAllowed(String action) {
        return new ActionNotAllowedException(action, getName());
    }
}
