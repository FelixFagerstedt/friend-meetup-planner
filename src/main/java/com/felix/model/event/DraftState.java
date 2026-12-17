package com.felix.model.event;

final class DraftState implements EventState {

    @Override public String getName() { return "Draft"; }

    @Override
    public void open(Event event) { event.changeState(new OpenState()); }

    @Override
    public void cancel(Event event) { event.changeState(new CancelledState()); }
}
