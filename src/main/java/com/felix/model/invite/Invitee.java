package com.felix.model.invite;

import com.felix.model.User;

import java.util.Set;

/**
 * Something that can be invited to an event: one friend, or a whole group.
 *
 * <h2>Design pattern: Composite (structural)</h2>
 *
 * <p>This interface is the <b>Component</b>. It has two kinds of implementations:</p>
 * <ul>
 *   <li>{@link Friend}, the <b>Leaf</b>: a single person.</li>
 *   <li>{@link FriendGroup}, the <b>Composite</b>: a named group that holds other
 *       invitees, so friends or even other groups.</li>
 * </ul>
 *
 * <p>Code that invites people (the event and its builder) only talks to
 * {@code Invitee}. It never checks whether it got one friend or a group of groups:
 * it just calls {@link #getMembers()}. That is the point of the pattern: single
 * objects and groups of objects are treated the same way.</p>
 */
public interface Invitee {

    /** The name shown in the UI, e.g. "Anna" or "Uni friends". */
    String getName();

    /**
     * Every person this invitee stands for. A friend returns only themselves. A
     * group returns all its members, also those in nested groups, with each
     * person listed once.
     */
    Set<User> getMembers();

    /**
     * Returns this invitee as an indented tree, one line per friend or group.
     * Used by the demo and, later, the UI.
     *
     * @param indent the text put before this line (grows by two spaces per level)
     */
    String describe(String indent);
}
