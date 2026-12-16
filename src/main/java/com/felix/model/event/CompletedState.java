package com.felix.model.event;

/**
 * The meetup has happened and is now part of the history. This is a final
 * state: nothing can be changed any more. (Reusing it as a template for a new
 * event comes with the Prototype pattern, which creates a <em>new</em> event.)
 */
final class CompletedState implements EventState {

    @Override
    public String getName() {
        return "Completed";
    }
}
