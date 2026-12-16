package com.felix.model.event;

import com.felix.model.User;
import com.felix.model.invite.Friend;
import com.felix.model.invite.FriendGroup;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("State pattern: event lifecycle")
class EventStateTest {

    private final User felix = new User("felix", "Felix");
    private final User anna  = new User("anna", "Anna");
    private final User omar  = new User("omar", "Omar");
    private final User lina  = new User("lina", "Lina");

    private Event event;

    @BeforeEach
    void newDraftEvent() {
        event = Event.builder("Pizza night", LocalDateTime.now().plusDays(7), felix)
                .invite(anna).invite(omar)
                .build();
    }

    @Nested
    @DisplayName("Draft")
    class Draft {
        @Test
        @DisplayName("can be opened")
        void open() {
            event.open();
            assertEquals("Open", event.getStateName());
        }

        @Test
        @DisplayName("refuses RSVPs (nobody has been invited yet)")
        void noRsvp() {
            var ex = assertThrows(ActionNotAllowedException.class,
                    () -> event.rsvp(anna, RsvpStatus.GOING));
            assertEquals("Draft", ex.getStateName());
        }

        @Test
        @DisplayName("cannot skip straight to Confirmed")
        void noConfirm() {
            assertThrows(ActionNotAllowedException.class, event::confirm);
        }

        @Test
        @DisplayName("allows edits and inviting a group")
        void editAndInvite() {
            event.changeLocation("Napoli");
            event.invite(new FriendGroup("Gym").add(new Friend(lina)));

            assertEquals("Napoli", event.getLocation().orElseThrow());
            assertEquals(List.of(anna, omar, lina), event.getInvitees());
        }
    }

    @Nested
    @DisplayName("Open")
    class Open {
        @BeforeEach
        void openIt() {
            event.open();
        }

        @Test
        @DisplayName("records RSVPs and counts attendees")
        void rsvp() {
            event.rsvp(anna, RsvpStatus.GOING);
            event.rsvp(omar, RsvpStatus.MAYBE);

            assertEquals(RsvpStatus.GOING, event.getResponse(anna).orElseThrow());
            assertEquals(List.of(anna), event.getInviteesWith(RsvpStatus.GOING));
            assertEquals(2, event.getAttendeeCount()); // Felix + Anna
            assertTrue(event.getPendingInvitees().isEmpty());
        }

        @Test
        @DisplayName("a second answer replaces the first")
        void changeAnswer() {
            event.rsvp(anna, RsvpStatus.GOING);
            event.rsvp(anna, RsvpStatus.CANT_GO);

            assertEquals(RsvpStatus.CANT_GO, event.getResponse(anna).orElseThrow());
        }

        @Test
        @DisplayName("refuses an RSVP from someone who is not invited")
        void strangerRsvp() {
            assertThrows(IllegalArgumentException.class, () -> event.rsvp(lina, RsvpStatus.GOING));
        }

        @Test
        @DisplayName("can be confirmed")
        void confirm() {
            event.confirm();
            assertEquals("Confirmed", event.getStateName());
        }
    }

    @Nested
    @DisplayName("Confirmed")
    class Confirmed {
        @BeforeEach
        void confirmIt() {
            event.open();
            event.confirm();
        }

        @Test
        @DisplayName("still accepts RSVPs and edits")
        void rsvpAndEdit() {
            event.rsvp(anna, RsvpStatus.GOING);
            LocalDateTime later = LocalDateTime.now().plusDays(8);
            event.reschedule(later);

            assertEquals(later, event.getDateTime());
            assertEquals(RsvpStatus.GOING, event.getResponse(anna).orElseThrow());
        }

        @Test
        @DisplayName("closes the guest list")
        void noNewInvites() {
            assertThrows(ActionNotAllowedException.class, () -> event.invite(new Friend(lina)));
        }

        @Test
        @DisplayName("can be completed")
        void complete() {
            event.complete();
            assertEquals("Completed", event.getStateName());
        }
    }

    @Nested
    @DisplayName("Cancelled and Completed")
    class FinalStates {
        @Test
        @DisplayName("can be cancelled from Draft, Open and Confirmed")
        void cancelFromAnyActiveState() {
            event.cancel();
            assertEquals("Cancelled", event.getStateName());

            Event open = Event.builder("B", LocalDateTime.now().plusDays(1), felix).build();
            open.open();
            open.cancel();
            assertEquals("Cancelled", open.getStateName());

            Event confirmed = Event.builder("C", LocalDateTime.now().plusDays(1), felix).build();
            confirmed.open();
            confirmed.confirm();
            confirmed.cancel();
            assertEquals("Cancelled", confirmed.getStateName());
        }

        @Test
        @DisplayName("a cancelled event refuses every action")
        void cancelledRefusesAll() {
            event.open();
            event.cancel();

            assertThrows(ActionNotAllowedException.class, () -> event.rsvp(anna, RsvpStatus.GOING));
            assertThrows(ActionNotAllowedException.class, () -> event.changeLocation("Elsewhere"));
            assertThrows(ActionNotAllowedException.class, event::open);
            assertThrows(ActionNotAllowedException.class, event::cancel);
        }

        @Test
        @DisplayName("a completed event cannot be changed or cancelled")
        void completedRefusesAll() {
            event.open();
            event.confirm();
            event.complete();

            assertThrows(ActionNotAllowedException.class, event::cancel);
            assertThrows(ActionNotAllowedException.class, () -> event.rsvp(anna, RsvpStatus.MAYBE));
        }

        @Test
        @DisplayName("a refused action leaves the event unchanged")
        void refusedActionHasNoEffect() {
            event.open();
            event.cancel();

            assertThrows(ActionNotAllowedException.class, () -> event.changeLocation("Elsewhere"));
            assertTrue(event.getLocation().isEmpty());
        }
    }
}
