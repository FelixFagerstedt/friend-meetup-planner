package com.felix.model.invite;

import com.felix.model.User;

import java.util.Objects;
import java.util.Set;

/**
 * Composite pattern: the <b>Leaf</b>. One friend, who can be invited on their own
 * or be part of a {@link FriendGroup}.
 *
 * @param user the person this friend is
 */
public record Friend(User user) implements Invitee {

    public Friend {
        Objects.requireNonNull(user, "user must not be null");
    }

    @Override
    public String getName() {
        return user.displayName();
    }

    /** A leaf has no children, so its only member is itself. */
    @Override
    public Set<User> getMembers() {
        return Set.of(user);
    }

    @Override
    public String describe(String indent) {
        return indent + "- " + getName();
    }
}
