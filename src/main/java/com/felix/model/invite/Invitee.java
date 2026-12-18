package com.felix.model.invite;

import com.felix.model.User;

import java.util.Set;

/**
 * Something that can be invited to an event: one friend, or a whole group.

 */
public interface Invitee {

    /** The name of this invitee, either a friend's name or a group's name. */
    String getName();

    /**
     * Every person this invitee stands for. A friend returns only themselves. A
     * group returns all its members, also those in nested groups, with each
     * person listed once.
     */
    Set<User> getMembers();

}
