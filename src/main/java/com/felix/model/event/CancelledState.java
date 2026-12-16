package com.felix.model.event;

/**
 * The event was called off. This is a final state: it overrides nothing, so
 * every action falls back to the default in {@link EventState} and is refused.
 */
final class CancelledState implements EventState {

    @Override
    public String getName() {
        return "Cancelled";
    }
}
