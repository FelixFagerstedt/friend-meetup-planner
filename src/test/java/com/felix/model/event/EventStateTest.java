package com.felix.model.event;

import com.felix.model.User;
import com.felix.model.invite.Friend;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("State pattern: event lifecycle")
class EventStateTest {

    private final User felix = new User("Felix");
    private final User anna  = new User("Anna");
    private final User omar  = new User("Omar");
    private final User lina  = new User("Lina");

    private Event event;

    @BeforeEach
    void newDraftEvent() {
        event = Event.builder("Pizza night", LocalDateTime.now().plusDays(7), felix)
                .invite(new Friend(anna)).invite(new Friend(omar))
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
        @DisplayName("refuses RSVPs before the event is opened")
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
    }

    @Nested
    @DisplayName("Open")
    class Open {
        @BeforeEach
        void openIt() { event.open(); }

        @Test
        @DisplayName("records RSVPs and counts attendees")
        void rsvp() {
            event.rsvp(anna, RsvpStatus.GOING);
            event.rsvp(omar, RsvpStatus.MAYBE);

            assertEquals(RsvpStatus.GOING, event.getResponse(anna).orElseThrow());
            assertEquals(List.of(anna), event.getInviteesWith(RsvpStatus.GOING));
            assertEquals(2, event.getAttendeeCount());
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
        @DisplayName("refuses an RSVP from someone not invited")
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
        void confirmIt() { event.open(); event.confirm(); }

        @Test
        @DisplayName("still accepts RSVPs")
        void rsvpStillWorks() {
            event.rsvp(anna, RsvpStatus.GOING);
            assertEquals(RsvpStatus.GOING, event.getResponse(anna).orElseThrow());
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
    }
}
