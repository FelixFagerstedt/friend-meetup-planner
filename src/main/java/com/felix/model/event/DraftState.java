package com.felix.model.event;

import com.felix.model.invite.Invitee;

/**
 * The organizer is still preparing the event. Nobody has been notified yet, so
 * the event can be edited, invitees added, and then opened (or cancelled).
 * RSVPs are not possible yet.
 */
final class DraftState implements EventState {

    @Override
    public String getName() {
        return "Draft";
    }

    @Override
    public void open(Event event) {
        event.changeState(new OpenState());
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
    public void edit(Event event, Runnable change) {
        change.run();
    }
}
