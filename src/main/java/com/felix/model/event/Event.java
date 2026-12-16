package com.felix.model.event;

import com.felix.model.User;
import com.felix.model.invite.Friend;
import com.felix.model.invite.Invitee;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * A meetup that an organizer plans with friends.
 *
 * <p>This class takes part in three patterns:</p>
 * <ul>
 *   <li><b>Builder</b>: it is the <em>Product</em>. It can only be created through
 *       {@link Event.Builder}, which checks every rule before the event exists.</li>
 *   <li><b>Composite</b>: it invites any {@link Invitee} (a friend or a group of
 *       groups) and only asks it for {@link Invitee#getMembers()}.</li>
 *   <li><b>State</b>: it is the <em>Context</em>. Every action that depends on the
 *       lifecycle stage (open, RSVP, edit, cancel ...) is handed to the current
 *       {@link EventState}, which either performs it or refuses it.</li>
 * </ul>
 *
 * <h2>Builder</h2>
 * <pre>{@code
 * Event pizza = Event.builder("Pizza night", nextFriday, felix)   // required
 *         .location("Napoli Pizzeria")                             // optional
 *         .invite(uniFriends)                                      // a whole group
 *         .invite(omar)                                            // or one person
 *         .build();                                                // validates
 * }</pre>
 *
 * <h2>State</h2>
 * <pre>
 *            open()           confirm()            complete()
 *   Draft ----------> Open -------------> Confirmed ------------> Completed
 *     |                 |                     |
 *     +-----------------+---------------------+---- cancel() ---> Cancelled
 * </pre>
 */
public final class Event {

    private final UUID id;
    private final String title;
    private final User organizer;
    private LocalDateTime dateTime;
    private String location;     // optional, may be null
    private String description;  // optional, may be null

    private final Set<User> invitees;                               // the guest list, in invite order
    private final Map<User, RsvpStatus> responses = new LinkedHashMap<>();

    private EventState state = new DraftState();                    // every event starts as a draft

    /** Private: the only way in is {@link #builder(String, LocalDateTime, User)}. */
    private Event(Builder b) {
        this.id = UUID.randomUUID();
        this.title = b.title.strip();
        this.dateTime = b.dateTime;
        this.organizer = b.organizer;
        this.location = b.location;
        this.description = b.description;
        this.invitees = new LinkedHashSet<>(b.invitees);
    }

    /**
     * Starts building an event. The three arguments are the required fields,
     * so they cannot be forgotten.
     */
    public static Builder builder(String title, LocalDateTime dateTime, User organizer) {
        return new Builder(title, dateTime, organizer);
    }

    // =====================================================================
    //  Actions. Each one is handed to the current state (State pattern).
    // =====================================================================

    /** Sends the invitations: Draft &rarr; Open. */
    public void open()     { state.open(this); }

    /** Fixes the plan: Open &rarr; Confirmed. */
    public void confirm()  { state.confirm(this); }

    /** Calls the event off from Draft, Open or Confirmed. */
    public void cancel()   { state.cancel(this); }

    /** Marks a confirmed event as done: Confirmed &rarr; Completed. */
    public void complete() { state.complete(this); }

    /** Invites one friend or a whole group (allowed in Draft and Open). */
    public void invite(Invitee invitee) {
        Objects.requireNonNull(invitee, "invitee must not be null");
        state.invite(this, invitee);
    }

    /**
     * Records an invitee's answer (allowed in Open and Confirmed). Answering
     * again replaces the earlier answer.
     *
     * @throws IllegalArgumentException if {@code user} was not invited
     */
    public void rsvp(User user, RsvpStatus status) {
        Objects.requireNonNull(status, "status must not be null");
        if (!invitees.contains(user)) {
            throw new IllegalArgumentException(user + " is not invited to '" + title + "'");
        }
        state.rsvp(this, user, status);
    }

    /** Moves the event to a new time (allowed in Draft, Open and Confirmed). */
    public void reschedule(LocalDateTime newDateTime) {
        if (newDateTime == null || !newDateTime.isAfter(LocalDateTime.now())) {
            throw new InvalidEventException(List.of("the date must be in the future"));
        }
        state.edit(this, () -> this.dateTime = newDateTime);
    }

    /** Moves the event to a new place (allowed in Draft, Open and Confirmed). */
    public void changeLocation(String newLocation) {
        String cleaned = blankToNull(newLocation);
        state.edit(this, () -> this.location = cleaned);
    }

    // =====================================================================
    //  Package-private hooks. Only the state classes call these, so the
    //  lifecycle rules cannot be bypassed from outside this package.
    // =====================================================================

    void changeState(EventState newState) {
        this.state = newState;
    }

    void addInvitees(Collection<User> people) {
        for (User person : people) {
            if (!person.equals(organizer)) { // the organizer is never their own guest
                invitees.add(person);
            }
        }
    }

    void recordRsvp(User user, RsvpStatus status) {
        responses.put(user, status);
    }

    // =====================================================================
    //  Queries
    // =====================================================================

    public UUID getId()                      { return id; }
    public String getTitle()                 { return title; }
    public LocalDateTime getDateTime()       { return dateTime; }
    public User getOrganizer()               { return organizer; }
    public Optional<String> getLocation()    { return Optional.ofNullable(location); }
    public Optional<String> getDescription() { return Optional.ofNullable(description); }

    /** The name of the current lifecycle stage, e.g. "Open". */
    public String getStateName()             { return state.getName(); }

    /** Everyone invited, in the order they were invited (read-only). */
    public List<User> getInvitees() {
        return List.copyOf(invitees);
    }

    /** Every answer so far, in the order they arrived (read-only). */
    public Map<User, RsvpStatus> getResponses() {
        return Collections.unmodifiableMap(responses);
    }

    /** The answer of one invitee, or empty if they have not answered yet. */
    public Optional<RsvpStatus> getResponse(User user) {
        return Optional.ofNullable(responses.get(user));
    }

    /** Invitees who gave this answer. */
    public List<User> getInviteesWith(RsvpStatus status) {
        List<User> result = new ArrayList<>();
        responses.forEach((user, answer) -> {
            if (answer == status) {
                result.add(user);
            }
        });
        return result;
    }

    /** Invitees who have not answered yet. */
    public List<User> getPendingInvitees() {
        List<User> result = new ArrayList<>();
        for (User user : invitees) {
            if (!responses.containsKey(user)) {
                result.add(user);
            }
        }
        return result;
    }

    /** How many people will be there: the organizer plus everyone who answered Going. */
    public int getAttendeeCount() {
        return 1 + getInviteesWith(RsvpStatus.GOING).size();
    }

    @Override
    public String toString() {
        return "Event{title='" + title + "', state=" + getStateName()
                + ", when=" + dateTime
                + ", organizer=" + organizer
                + ", location=" + getLocation().orElse("-")
                + ", invitees=" + invitees + "}";
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.strip();
    }

    // =====================================================================
    //  Builder
    // =====================================================================

    /**
     * Collects an event's fields step by step. Each optional step returns
     * {@code this}, so calls can be chained. Nothing is checked until
     * {@link #build()}, which validates everything at once.
     */
    public static final class Builder {

        // required
        private final String title;
        private final LocalDateTime dateTime;
        private final User organizer;

        // optional, with defaults
        private String location;
        private String description;
        private final Set<User> invitees = new LinkedHashSet<>(); // keeps order, ignores duplicates

        private Builder(String title, LocalDateTime dateTime, User organizer) {
            this.title = title;
            this.dateTime = dateTime;
            this.organizer = organizer;
        }

        public Builder location(String location) {
            this.location = blankToNull(location);
            return this;
        }

        public Builder description(String description) {
            this.description = blankToNull(description);
            return this;
        }

        /**
         * Invites a friend or a whole group (Composite pattern). Groups are
         * expanded into their members right away. Inviting the same person
         * twice, or through two groups, has no effect.
         */
        public Builder invite(Invitee invitee) {
            Objects.requireNonNull(invitee, "invitee must not be null");
            this.invitees.addAll(invitee.getMembers());
            return this;
        }

        /** Shortcut for inviting one person: same as {@code invite(new Friend(user))}. */
        public Builder invite(User user) {
            return invite(new Friend(user));
        }

        /** Invites several friends or groups at once. */
        public Builder inviteAll(Collection<? extends Invitee> invitees) {
            invitees.forEach(this::invite);
            return this;
        }

        /**
         * Checks every rule, then creates the event in the Draft state. If the
         * organizer is a member of an invited group, they are left out of the
         * guest list (they are already the host).
         *
         * @throws InvalidEventException listing every rule that was broken
         */
        public Event build() {
            List<String> problems = new ArrayList<>();

            if (title == null || title.isBlank()) {
                problems.add("the title is required");
            } else if (title.strip().length() > 80) {
                problems.add("the title must be at most 80 characters");
            }

            if (dateTime == null) {
                problems.add("the date and time are required");
            } else if (!dateTime.isAfter(LocalDateTime.now())) {
                problems.add("the date must be in the future");
            }

            if (organizer == null) {
                problems.add("the organizer is required");
            }

            if (!problems.isEmpty()) {
                throw new InvalidEventException(problems);
            }
            invitees.remove(organizer);
            return new Event(this);
        }
    }
}
