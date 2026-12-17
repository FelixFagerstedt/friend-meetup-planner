package com.felix.model.event;

import com.felix.model.User;
import com.felix.model.invite.Friend;
import com.felix.model.invite.Invitee;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class Event {

    private final String title;
    private final User organizer;
    private final LocalDateTime dateTime;

    private final Set<User> invitees;
    private final Map<User, RsvpStatus> responses = new LinkedHashMap<>();

    private EventState state = new DraftState();

    private Event(Builder b) {
        this.title     = b.title.strip();
        this.dateTime  = b.dateTime;
        this.organizer = b.organizer;
        this.invitees  = new LinkedHashSet<>(b.invitees);
    }

    public static Builder builder(String title, LocalDateTime dateTime, User organizer) {
        return new Builder(title, dateTime, organizer);
    }

    // ── actions ───────────────────────────────────────────────────────────────

    public void open()     { state.open(this); }
    public void confirm()  { state.confirm(this); }
    public void cancel()   { state.cancel(this); }
    public void complete() { state.complete(this); }

    public void rsvp(User user, RsvpStatus status) {
        Objects.requireNonNull(status, "status must not be null");
        if (!invitees.contains(user)) {
            throw new IllegalArgumentException(user + " is not invited to '" + title + "'");
        }
        state.rsvp(this, user, status);
    }

    // ── package-private hooks (only state classes call these) ─────────────────

    void changeState(EventState newState) { this.state = newState; }

    void recordRsvp(User user, RsvpStatus status) { responses.put(user, status); }

    // ── queries ───────────────────────────────────────────────────────────────

    public String getTitle()           { return title; }
    public LocalDateTime getDateTime() { return dateTime; }
    public String getStateName()       { return state.getName(); }

    public List<User> getInvitees() {
        return List.copyOf(invitees);
    }

    public Optional<RsvpStatus> getResponse(User user) {
        return Optional.ofNullable(responses.get(user));
    }

    public List<User> getInviteesWith(RsvpStatus status) {
        List<User> result = new ArrayList<>();
        responses.forEach((user, answer) -> { if (answer == status) result.add(user); });
        return result;
    }

    public List<User> getPendingInvitees() {
        List<User> result = new ArrayList<>();
        for (User user : invitees) {
            if (!responses.containsKey(user)) result.add(user);
        }
        return result;
    }

    public int getAttendeeCount() {
        return 1 + getInviteesWith(RsvpStatus.GOING).size();
    }

    @Override
    public String toString() {
        return "Event{title='" + title + "', state=" + getStateName()
                + ", when=" + dateTime + ", organizer=" + organizer
                + ", invitees=" + invitees + "}";
    }

    // ── builder ───────────────────────────────────────────────────────────────

    public static final class Builder {

        private final String title;
        private final LocalDateTime dateTime;
        private final User organizer;
        private final Set<User> invitees = new LinkedHashSet<>();

        private Builder(String title, LocalDateTime dateTime, User organizer) {
            this.title     = title;
            this.dateTime  = dateTime;
            this.organizer = organizer;
        }

        public Builder invite(Invitee invitee) {
            Objects.requireNonNull(invitee, "invitee must not be null");
            this.invitees.addAll(invitee.getMembers());
            return this;
        }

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

            if (!problems.isEmpty()) throw new InvalidEventException(problems);
            invitees.remove(organizer);
            return new Event(this);
        }
    }
}
