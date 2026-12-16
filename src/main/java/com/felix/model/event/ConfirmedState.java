package com.felix.model.event;

import com.felix.model.User;

/**
 * The plan is fixed. The guest list is closed (no new invitations), but invitees
 * can still change their answer and the organizer can still adjust the plan.
 * After the meetup it is marked as completed. It can also still be cancelled.
 */
final class ConfirmedState implements EventState {

    @Override
    public String getName() {
        return "Confirmed";
    }

    @Override
    public void cancel(Event event) {
        event.changeState(new CancelledState());
    }

    @Override
    public void complete(Event event) {
        event.changeState(new CompletedState());
    }

    @Override
    public void rsvp(Event event, User user, RsvpStatus status) {
        event.recordRsvp(user, status);
    }

    @Override
    public void edit(Event event, Runnable change) {
        change.run();
    }
}
