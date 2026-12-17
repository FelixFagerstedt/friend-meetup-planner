package com.felix.model.event;

import com.felix.model.User;

final class ConfirmedState implements EventState {

    @Override public String getName() { return "Confirmed"; }

    @Override
    public void cancel(Event event) { event.changeState(new CancelledState()); }

    @Override
    public void complete(Event event) { event.changeState(new CompletedState()); }

    @Override
    public void rsvp(Event event, User user, RsvpStatus status) {
        event.recordRsvp(user, status);
    }
}
