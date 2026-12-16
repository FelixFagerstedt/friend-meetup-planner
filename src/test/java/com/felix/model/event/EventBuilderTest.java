package com.felix.model.event;

import com.felix.model.User;
import com.felix.model.invite.FriendGroup;
import com.felix.model.invite.Friend;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Builder pattern: Event.Builder")
class EventBuilderTest {

    private final User felix = new User("felix", "Felix");
    private final User anna  = new User("anna", "Anna");
    private final User omar  = new User("omar", "Omar");
    private final LocalDateTime nextWeek = LocalDateTime.now().plusDays(7);

    @Test
    @DisplayName("builds an event from the required fields only")
    void requiredFieldsOnly() {
        Event e = Event.builder("Coffee", nextWeek, felix).build();

        assertEquals("Coffee", e.getTitle());
        assertEquals(nextWeek, e.getDateTime());
        assertEquals(felix, e.getOrganizer());
        assertTrue(e.getLocation().isEmpty());
        assertTrue(e.getDescription().isEmpty());
        assertTrue(e.getInvitees().isEmpty());
        assertNotNull(e.getId());
    }

    @Test
    @DisplayName("a new event always starts in the Draft state")
    void startsAsDraft() {
        Event e = Event.builder("Coffee", nextWeek, felix).build();

        assertEquals("Draft", e.getStateName());
    }

    @Test
    @DisplayName("sets optional fields step by step")
    void optionalFields() {
        Event e = Event.builder("Pizza night", nextWeek, felix)
                .location("Napoli Pizzeria")
                .description("Bring board games")
                .invite(anna)
                .invite(omar)
                .build();

        assertEquals("Napoli Pizzeria", e.getLocation().orElseThrow());
        assertEquals("Bring board games", e.getDescription().orElseThrow());
        assertEquals(List.of(anna, omar), e.getInvitees());
    }

    @Test
    @DisplayName("ignores a friend invited twice")
    void duplicateInvitees() {
        Event e = Event.builder("Pizza night", nextWeek, felix)
                .invite(anna).invite(anna).inviteAll(List.of(new Friend(anna), new Friend(omar)))
                .build();

        assertEquals(List.of(anna, omar), e.getInvitees());
    }

    @Test
    @DisplayName("leaves the organizer out when they are in an invited group")
    void organizerNotOwnGuest() {
        FriendGroup uni = new FriendGroup("Uni friends")
                .add(new Friend(felix)).add(new Friend(anna));

        Event e = Event.builder("Pizza night", nextWeek, felix).invite(uni).build();

        assertEquals(List.of(anna), e.getInvitees());
    }

    @Test
    @DisplayName("rejects a date in the past")
    void pastDate() {
        var b = Event.builder("Coffee", LocalDateTime.now().minusHours(1), felix);

        var ex = assertThrows(InvalidEventException.class, b::build);
        assertTrue(ex.getProblems().contains("the date must be in the future"));
    }

    @Test
    @DisplayName("reports every problem at once, not just the first")
    void allProblemsReported() {
        var b = Event.builder(" ", null, null);

        var ex = assertThrows(InvalidEventException.class, b::build);
        assertEquals(List.of(
                "the title is required",
                "the date and time are required",
                "the organizer is required"), ex.getProblems());
    }

    @Test
    @DisplayName("the guest list cannot be changed from outside")
    void inviteeListIsUnmodifiable() {
        Event e = Event.builder("Coffee", nextWeek, felix).invite(anna).build();

        assertThrows(UnsupportedOperationException.class, () -> e.getInvitees().add(omar));
    }
}
