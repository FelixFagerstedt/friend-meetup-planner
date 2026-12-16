package com.felix.model.event;

import com.felix.model.User;
import com.felix.model.invite.Invitee;

/**
 * Invitations are out. Invitees can answer, the organizer can still invite more
 * people and change the plan, and then confirm (or cancel) the event.
 */
final class OpenState implements EventState {

    @Override
    public String getName() {
        return "Open";
    }

    @Override
    public void confirm(Event event) {
        event.changeState(new ConfirmedState());
    }

    @Override
    public void cancel(Event event) {
        event.changeState(new CancelledState());
    }

    @Override
    public void invite(Event event, Invitee invitee) {
        event.addInvitees(invitee.getMembers());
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
