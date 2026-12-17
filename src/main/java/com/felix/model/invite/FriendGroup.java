package com.felix.model.invite;

import com.felix.model.User;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Composite pattern: the <b>Composite</b>. A named group of invitees, for example
 * "Uni friends". A group can hold single friends <em>and</em> other groups:
 *
 * <pre>
 * Uni friends
 *   - Anna
 *   Board game club
 *     - Omar
 *     - Lina
 * </pre>
 *
 */
public final class FriendGroup implements Invitee {

    private final String name;
    private final List<Invitee> children = new ArrayList<>();

    public FriendGroup(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("a group needs a name");
        }
        this.name = name.strip();
    }

    /**
     * Adds a friend or a group to this group.
     *
     * @throws IllegalArgumentException if adding it would put the group inside
     *         itself (directly or through another group), which would make
     *         {@link #getMembers()} loop forever
     */
    public FriendGroup add(Invitee child) {
        Objects.requireNonNull(child, "child must not be null");
        if (child == this || (child instanceof FriendGroup group && group.contains(this))) {
            throw new IllegalArgumentException(
                    "cannot add '" + child.getName() + "' to '" + name + "': a group cannot contain itself");
        }
        if (!children.contains(child)) {
            children.add(child);
        }
        return this;
    }

    public void remove(Invitee child) {
        children.remove(child);
    }


    public List<Invitee> getChildren() {
        return Collections.unmodifiableList(children);
    }

    /** Check to see if invitee is inside group */
    public boolean contains(Invitee invitee) {
        for (Invitee child : children) {
            if (child.equals(invitee)
                    || (child instanceof FriendGroup group && group.contains(invitee))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String getName() {
        return name;
    }

    /**
     * The key Composite operation: ask every child for its members and combine
     * the answers. A friend in two subgroups is still listed only once, because
     * the result is a set.
     */
    @Override
    public Set<User> getMembers() {
        Set<User> members = new LinkedHashSet<>();
        for (Invitee child : children) {
            members.addAll(child.getMembers()); // a Friend or another FriendGroup: same call
        }
        return Collections.unmodifiableSet(members);
    }

}
