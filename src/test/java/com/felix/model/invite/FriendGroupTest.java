package com.felix.model.invite;

import com.felix.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Composite pattern: Invitee, Friend, FriendGroup")
class FriendGroupTest {

    private final User anna = new User("anna", "Anna");
    private final User omar = new User("omar", "Omar");
    private final User lina = new User("lina", "Lina");

    @Test
    @DisplayName("a friend (leaf) has only themselves as member")
    void leafMembers() {
        assertEquals(Set.of(anna), new Friend(anna).getMembers());
    }

    @Test
    @DisplayName("a group (composite) collects the members of nested groups")
    void nestedMembers() {
        FriendGroup boardGames = new FriendGroup("Board game club")
                .add(new Friend(omar)).add(new Friend(lina));
        FriendGroup uni = new FriendGroup("Uni friends")
                .add(new Friend(anna)).add(boardGames);

        assertEquals(List.of(anna, omar, lina), List.copyOf(uni.getMembers()));
    }

    @Test
    @DisplayName("a person in two subgroups is counted once")
    void noDuplicates() {
        FriendGroup a = new FriendGroup("A").add(new Friend(anna)).add(new Friend(omar));
        FriendGroup b = new FriendGroup("B").add(new Friend(omar)).add(new Friend(lina));
        FriendGroup all = new FriendGroup("All").add(a).add(b);

        assertEquals(3, all.getMembers().size());
    }

    @Test
    @DisplayName("friends and groups can be used through the same Invitee type")
    void uniformTreatment() {
        List<Invitee> invitees = List.of(
                new Friend(anna),
                new FriendGroup("Pair").add(new Friend(omar)).add(new Friend(lina)));

        int total = invitees.stream().mapToInt(i -> i.getMembers().size()).sum();

        assertEquals(3, total);
    }

    @Test
    @DisplayName("an empty group has no members")
    void emptyGroup() {
        assertTrue(new FriendGroup("Empty").getMembers().isEmpty());
    }

    @Test
    @DisplayName("a group cannot be put inside itself, directly or indirectly")
    void noCycles() {
        FriendGroup outer = new FriendGroup("Outer");
        FriendGroup inner = new FriendGroup("Inner");
        outer.add(inner);

        assertThrows(IllegalArgumentException.class, () -> outer.add(outer));
        assertThrows(IllegalArgumentException.class, () -> inner.add(outer));
    }

    @Test
    @DisplayName("removing a child removes its members")
    void removeChild() {
        Friend omarFriend = new Friend(omar);
        FriendGroup g = new FriendGroup("G").add(new Friend(anna)).add(omarFriend);

        g.remove(omarFriend);

        assertEquals(Set.of(anna), g.getMembers());
    }
}
