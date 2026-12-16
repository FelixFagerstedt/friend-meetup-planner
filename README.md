# Friend Meetup & Event Planner

A desktop application that lets a group of friends organize get-togethers in one place instead of across scattered chat messages. An organizer creates an event, invites friends and tracks who is coming. Participants respond, suggest and vote on places or activities, and are notified when plans change. Past meetups are kept so a similar gathering can be set up again in a few clicks.

**Course:** CS 442/542 Software Design, term project (individual)
**Author:** Felix Fagerstedt

> **Status: work in progress.** The project is built one design pattern at a time. Each step adds a pattern together with its tests and a small console demo. **3 of 7 patterns are done.** See [Progress](#progress).

---

## Contents

- [Progress](#progress)
- [What works so far](#what-works-so-far)
- [Planned features](#planned-features)
- [Technologies](#technologies)
- [Getting started](#getting-started)
- [Project structure](#project-structure)
- [Design patterns](#design-patterns)
  - [1. Builder](#1-builder-creational)
  - [2. Composite](#2-composite-structural)
  - [3. State](#3-state-behavioral)
  - [How the remaining patterns plug in](#how-the-remaining-patterns-plug-in)
- [Development log](#development-log)

---

## Progress

The project implements seven GoF design patterns (an individual project needs at least six).

| # | Pattern   | Category    | Used for                                      | Status         |
|---|-----------|-------------|-----------------------------------------------|----------------|
| 1 | Builder   | Creational  | Creating and validating events                | ✅ Done        |
| 2 | Composite | Structural  | Inviting single friends or whole groups       | ✅ Done        |
| 3 | State     | Behavioral  | Event lifecycle (Draft → Open → Confirmed …)  | ✅ Done        |
| 4 | Proxy     | Structural  | Only the organizer may edit or cancel         | ⏳ Not started |
| 5 | Observer  | Behavioral  | Notifications and the live attendee list      | ⏳ Not started |
| 6 | Strategy  | Behavioral  | Different rules for picking a poll winner     | ⏳ Not started |
| 7 | Prototype | Creational  | Reusing a past meetup as a new event          | ⏳ Not started |

The order differs from the proposal on purpose: each pattern builds on the ones before it. For example, Prototype copies an event, so it comes last, once events have invitees, a lifecycle and polls.

**Tests:** 30 JUnit tests, all passing.

---

## What works so far

The core model works and is covered by tests. It is used from console demos for now; the JavaFX screens come later.

- Create an event with required and optional fields; invalid events are refused with a list of every problem.
- Organize friends into groups, including groups inside groups, and invite a single friend or a whole group.
- Move an event through its lifecycle: Draft → Open → Confirmed → Completed, or Cancelled.
- Invitees answer *Going*, *Maybe* or *Can't go*, and can change their answer.
- The organizer can see every answer, who has not answered yet, and the attendee count.
- The organizer can reschedule or move the event while it is still active.
- Actions that don't fit the current stage are refused, for example an RSVP to a cancelled event.

---

## Planned features

- **User accounts and friends:** register, log in, add friends and organize them into groups (for example "Uni friends").
- **Event creation and editing:** title, date, time, location, description and invitees. The organizer can edit or cancel.
- **Invitations and RSVPs:** invite single friends or whole groups. Invitees answer *Going*, *Maybe* or *Can't go*.
- **Attendee tracking:** the organizer sees a live list of responses and the current attendee count.
- **Polls and proposals:** participants propose places or activities and vote. The winner is chosen by the selected voting rule.
- **Notifications:** updated plans, cancellations, new polls and reminders before an event.
- **Event lifecycle:** Draft, Open, Confirmed, Cancelled and Completed, with only the actions valid in the current stage allowed.
- **History and reuse:** browse past meetups and create a new event by copying an old one.

**Scope note:** this is a desktop app with a local SQLite database, so several users are simulated on one computer by logging in as different accounts.

---

## Technologies

| Purpose          | Tool                               |
|------------------|------------------------------------|
| Language         | Java 25 (JDK 25, LTS)              |
| User interface   | JavaFX 25 (OpenJFX)                |
| Persistence      | SQLite (via `sqlite-jdbc`)         |
| Build            | Maven                              |
| Testing          | JUnit 5                            |
| Editor / VCS     | Visual Studio Code, Git and GitHub |

Maven downloads JavaFX, SQLite and JUnit automatically the first time the project is built. You only need to install the JDK and Maven yourself.

---

## Getting started

### 1. Install the tools (macOS, with Homebrew)

```bash
brew install openjdk@25 maven
```

Check that both work:

```bash
java -version   # should say 25
mvn -v          # should say Java version: 25
```

If `java -version` still shows an older version, point your shell at JDK 25:

```bash
echo 'export JAVA_HOME="$(brew --prefix openjdk@25)/libexec/openjdk.jdk/Contents/Home"' >> ~/.zshrc
echo 'export PATH="$JAVA_HOME/bin:$PATH"' >> ~/.zshrc
source ~/.zshrc
```

### 2. Open the project in VS Code

1. Open the `friend-meetup-planner` folder in VS Code (**File → Open Folder…**).
2. Install the **Extension Pack for Java** (Microsoft) from the Extensions view if you don't have it.
3. Wait for the status bar to show that the Java project has loaded. The first load downloads the dependencies.

### 3. Run it

| What                       | How                                                                   |
|----------------------------|-----------------------------------------------------------------------|
| Run all tests              | `mvn test`, or the beaker (Testing) icon in VS Code's sidebar         |
| Run a pattern demo         | Open `BuilderDemo.java`, `CompositeDemo.java` or `StateDemo.java` in `demo/` and click **Run** above `main` |
| Start the desktop app      | `mvn javafx:run`                                                      |

---

## Project structure

```
friend-meetup-planner/
├── pom.xml                              Maven build file (dependencies, Java version)
├── README.md
└── src/
    ├── main/java/com/felix/meetup/
    │   ├── App.java                     JavaFX entry point (placeholder window for now)
    │   ├── model/
    │   │   ├── User.java                A person (organizer or invitee)
    │   │   ├── invite/                  ── Composite pattern ──
    │   │   │   ├── Invitee.java         Component: anything that can be invited
    │   │   │   ├── Friend.java          Leaf: one person
    │   │   │   └── FriendGroup.java     Composite: a group of friends and/or groups
    │   │   └── event/                   ── Builder + State patterns ──
    │   │       ├── Event.java           The meetup (Builder product, State context)
    │   │       ├── InvalidEventException.java
    │   │       ├── RsvpStatus.java      Going / Maybe / Can't go
    │   │       ├── EventState.java      State interface
    │   │       ├── DraftState.java      ┐
    │   │       ├── OpenState.java       │
    │   │       ├── ConfirmedState.java  ├ concrete states
    │   │       ├── CancelledState.java  │
    │   │       ├── CompletedState.java  ┘
    │   │       └── ActionNotAllowedException.java
    │   └── demo/
    │       ├── BuilderDemo.java         Console demos, one per pattern
    │       ├── CompositeDemo.java
    │       └── StateDemo.java
    └── test/java/com/felix/meetup/model/
        ├── invite/FriendGroupTest.java
        └── event/
            ├── EventBuilderTest.java
            └── EventStateTest.java
```

New packages (for example `notification`, `poll`, `access`) are added as their patterns are implemented.

---

## Design patterns

### 1. Builder (creational)

**Problem.** An event has three required fields (title, date and time, organizer) and several optional ones (location, description, invitees, and later polls and reminders). With constructors alone, there are two bad options:

- One big constructor, `new Event("Pizza", date, felix, null, null, List.of())`, where it is easy to pass arguments in the wrong order and the `null`s say nothing.
- Many overloaded constructors for every combination of optional fields (the *telescoping constructor* problem).

On top of that, an event must never exist in an invalid state, for example with a date in the past.

**Solution.** `Event` has a private constructor. The only way to create one is through its nested `Event.Builder`:

```java
Event pizza = Event.builder("Pizza night", nextFriday, felix) // required fields
        .location("Napoli Pizzeria")                           // optional steps
        .description("Bring board games!")
        .invite(uniFriends)                                    // a whole group (Composite)
        .invite(omar)                                          // or one person
        .build();                                              // validates, then creates a Draft
```

**Participants.**

| Role in the pattern | Class in this project | Responsibility                                                         |
|---------------------|-----------------------|------------------------------------------------------------------------|
| Product             | `Event`               | The finished object. Private constructor, so it is always valid.       |
| Builder             | `Event.Builder`       | Collects values step by step and validates them all in `build()`.      |
| Client              | the demos, tests, later the UI | Calls the builder steps it needs.                             |

There is no separate *Director* class. The client calls the steps itself, which is the usual modern form of the pattern (as in Joshua Bloch's *Effective Java*, item 2).

```mermaid
classDiagram
    class Event {
        -UUID id
        -String title
        -LocalDateTime dateTime
        -User organizer
        -String location
        -String description
        -Event(Builder b)
        +builder(title, dateTime, organizer)$ Builder
    }
    class Builder {
        -String title
        -LocalDateTime dateTime
        -User organizer
        -String location
        -String description
        -Set~User~ invitees
        +location(String) Builder
        +description(String) Builder
        +invite(Invitee) Builder
        +invite(User) Builder
        +inviteAll(Collection) Builder
        +build() Event
    }
    class InvalidEventException {
        +getProblems() List~String~
    }
    Event +-- Builder : nested
    Builder ..> Event : creates
    Builder ..> InvalidEventException : throws
```

**Validation rules in `build()`:**

- The title is required and at most 80 characters.
- The date and time are required and must be in the future.
- The organizer is required. If the organizer is in an invited group, they are left out of the guest list, since they are already the host.
- Inviting the same friend twice, or through two groups, is ignored (invitees are kept in a `LinkedHashSet`).

`build()` collects *every* broken rule and throws one `InvalidEventException` listing them all, so the UI can show the user everything to fix at once. Every new event starts in the **Draft** state (see [State](#3-state-behavioral)).

**Why it fits.** Required fields go into `Event.builder(...)`, so they cannot be forgotten. Optional fields are named method calls, so the code reads like a sentence. All validation happens in one place, and an invalid `Event` can never exist.

**Tests:** `EventBuilderTest` (8 tests).

---

### 2. Composite (structural)

**Problem.** Users want to invite either one friend or a whole group such as "Uni friends", and groups can contain smaller groups ("Board game club" inside "Uni friends"). Without a pattern, the event would need separate methods for friends and groups, and every piece of code that handles invitees would need `if (x is a group) { loop… }`, with yet more nesting for groups inside groups.

**Solution.** One interface, `Invitee`, for both a single friend and a group. A group holds a list of `Invitee`s, so it can hold friends and other groups. Asking any invitee for `getMembers()` gives the people it stands for; a group answers by asking its children, recursively.

```java
FriendGroup boardGames = new FriendGroup("Board game club").add(omar).add(lina);
FriendGroup uni        = new FriendGroup("Uni friends").add(anna).add(boardGames);

uni.getMembers();   // [Anna, Omar, Lina]
sara.getMembers();  // [Sara]  same call on a single friend
```

**Participants.**

| Role in the pattern | Class in this project | Responsibility                                                    |
|---------------------|-----------------------|-------------------------------------------------------------------|
| Component           | `Invitee`             | Common interface: `getName()`, `getMembers()`, `describe()`.      |
| Leaf                | `Friend`              | One person. `getMembers()` returns only them.                     |
| Composite           | `FriendGroup`         | Holds child invitees. `getMembers()` combines its children's members. |
| Client              | `Event`, `Event.Builder` | Invite any `Invitee` without knowing which kind it is.         |

```mermaid
classDiagram
    class Invitee {
        <<interface>>
        +getName() String
        +getMembers() Set~User~
        +describe(String indent) String
    }
    class Friend {
        -User user
        +getMembers() Set~User~
    }
    class FriendGroup {
        -String name
        -List~Invitee~ children
        +add(Invitee) FriendGroup
        +remove(Invitee)
        +contains(Invitee) boolean
        +getMembers() Set~User~
    }
    Invitee <|.. Friend
    Invitee <|.. FriendGroup
    FriendGroup o--> "0..*" Invitee : children
    Event ..> Invitee : invites
```

**Details worth knowing:**

- A friend in two subgroups is listed once, because `getMembers()` returns a set.
- A group cannot be added to itself, directly or through another group. `add()` checks this, because a loop would make `getMembers()` recurse forever.
- The event stores the people (`User`s), not the group. Inviting a group is a snapshot: if someone joins the group later, they are not automatically invited to old events.

**Why it fits.** Inviting, counting and listing work the same for one person and for a group of groups, and the event code stays free of type checks. New kinds of invitee (for example "everyone who came to my last meetup") can be added by implementing `Invitee`, without changing the event.

**Tests:** `FriendGroupTest` (7 tests).

---

### 3. State (behavioral)

**Problem.** What an event allows depends on its stage. Nobody can RSVP to a draft that hasn't been sent, nothing can change on a cancelled event, and only a confirmed event can be completed. Putting this in `Event` as a `status` field would mean a `switch` or a chain of `if`s in every method, and every new stage would mean editing all of them.

**Solution.** Each stage is its own class implementing `EventState`. `Event` keeps a reference to its current state and hands every action to it. The state either performs the action (possibly switching the event to another state) or refuses it with an `ActionNotAllowedException`.

```
           open()           confirm()            complete()
  Draft ----------> Open -------------> Confirmed ------------> Completed
    |                 |                     |
    +-----------------+---------------------+---- cancel() ---> Cancelled
```

**What each state allows:**

| Action               | Draft | Open | Confirmed | Cancelled | Completed |
|----------------------|:-----:|:----:|:---------:|:---------:|:---------:|
| `open()`             | ✅ → Open |   |           |           |           |
| `confirm()`          |       | ✅ → Confirmed |  |           |           |
| `complete()`         |       |      | ✅ → Completed |      |           |
| `cancel()`           | ✅ → Cancelled | ✅ → Cancelled | ✅ → Cancelled | | |
| `invite(...)`        | ✅    | ✅   |           |           |           |
| `rsvp(...)`          |       | ✅   | ✅        |           |           |
| `reschedule`, `changeLocation` | ✅ | ✅ | ✅    |           |           |

**How the code is arranged:**

- `EventState` gives every action a **default that refuses it**. A concrete state overrides only what it allows, so `CancelledState` and `CompletedState` are almost empty: they allow nothing. Reading one state class tells you exactly what is possible in that stage.
- `Event` has no `if (status == ...)` anywhere. For example, `rsvp()` checks that the person is invited (a rule that holds in every stage) and then calls `state.rsvp(this, user, status)`.
- The methods that really change the event (`changeState`, `addInvitees`, `recordRsvp`) are **package-private**. Only the state classes, which live in the same package, can call them, so code outside cannot skip the lifecycle rules.

```java
public void rsvp(User user, RsvpStatus status) {   // in Event (the context)
    if (!invitees.contains(user)) throw new IllegalArgumentException(...);
    state.rsvp(this, user, status);                 // the state decides
}

final class OpenState implements EventState {      // allowed here
    public void rsvp(Event e, User u, RsvpStatus s) { e.recordRsvp(u, s); }
    public void confirm(Event e) { e.changeState(new ConfirmedState()); }
    ...
}

final class CancelledState implements EventState { // allows nothing
    public String getName() { return "Cancelled"; }
}
```

**Participants.**

| Role in the pattern | Class in this project | Responsibility                                               |
|---------------------|-----------------------|--------------------------------------------------------------|
| Context             | `Event`               | Holds the current state and forwards actions to it.          |
| State               | `EventState`          | One method per action; each refuses by default.              |
| Concrete states     | `DraftState`, `OpenState`, `ConfirmedState`, `CancelledState`, `CompletedState` | Allow some actions and decide the next state. |

```mermaid
classDiagram
    class Event {
        -EventState state
        +open()
        +confirm()
        +cancel()
        +complete()
        +invite(Invitee)
        +rsvp(User, RsvpStatus)
        +reschedule(LocalDateTime)
        +changeLocation(String)
        +getStateName() String
        ~changeState(EventState)
        ~addInvitees(Collection)
        ~recordRsvp(User, RsvpStatus)
    }
    class EventState {
        <<interface>>
        +getName() String
        +open(Event)
        +confirm(Event)
        +cancel(Event)
        +complete(Event)
        +invite(Event, Invitee)
        +rsvp(Event, User, RsvpStatus)
        +edit(Event, Runnable)
    }
    Event o--> EventState : current state
    EventState <|.. DraftState
    EventState <|.. OpenState
    EventState <|.. ConfirmedState
    EventState <|.. CancelledState
    EventState <|.. CompletedState
```

**Why it fits.** The lifecycle rules live in five small classes instead of being spread over every method of `Event`. Adding a stage (for example "Postponed") means adding one class and the transitions into it, without touching the others.

**Tests:** `EventStateTest` (15 tests), grouped by state.

---

### How the remaining patterns plug in

The first three patterns were built so the next ones can be added on top without rewriting them:

| Pattern   | Where it plugs in |
|-----------|-------------------|
| **Observer**  | Every change to an event already goes through a few methods in `Event` (`changeState`, `recordRsvp`, the edit methods). Each of these gets one `notifyObservers(...)` call, and invitees subscribe to the event. |
| **Proxy**     | `Event`'s public actions are extracted into an interface. A protection proxy implements it, checks *who* is calling (only the organizer may edit, cancel or confirm), then forwards to the real event. State still checks *when* an action is allowed, so the two checks stay separate. |
| **Strategy**  | A poll is added to `Event` (allowed in Draft and Open, through the states). `VotingStrategy` implementations pick the winner. |
| **Prototype** | A completed event is copied into a new **Draft** with a new id, the same title, place and guest list, and no date or RSVPs. The builder validates it again once a new date is set. |

---

## Development log

| Step | Date        | Change                                                                     |
|------|-------------|----------------------------------------------------------------------------|
| 0    | 2026-12-16  | Project set up: Maven, JavaFX, SQLite, JUnit 5                             |
| 1    | 2026-12-16  | Builder pattern: `Event`, `Event.Builder`, validation, tests and demo      |
| 2    | 2026-12-16  | Composite pattern: `Invitee`, `Friend`, `FriendGroup`; events invite groups |
| 3    | 2026-12-16  | State pattern: event lifecycle with five states, RSVPs, edits; `Event` moved to `model.event` |
