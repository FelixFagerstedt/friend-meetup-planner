package com.felix.model.event;

import com.felix.model.User;

final class OpenState implements EventState {

    @Override public String getName() { return "Open"; }

    @Override
    public void confirm(Event event) { event.changeState(new ConfirmedState()); }

    @Override
    public void cancel(Event event) { event.changeState(new CancelledState()); }

    @Override
    public void rsvp(Event event, User user, RsvpStatus status) {
        event.recordRsvp(user, status);
    }
}
