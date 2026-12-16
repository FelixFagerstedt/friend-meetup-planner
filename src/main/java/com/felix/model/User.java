package com.felix.model;

import java.util.Objects;

/**
 * A person who uses the app: an organizer or an invited friend.
 *
 * <p>Kept deliberately small for now. Accounts, passwords and friend lists
 * are added in a later step.</p>
 *
 * @param username   unique login name, e.g. "felix"
 * @param displayName name shown in the UI, e.g. "Felix"
 */
public record User(String username, String displayName) {

    public User {
        Objects.requireNonNull(username, "username must not be null");
        if (username.isBlank()) {
            throw new IllegalArgumentException("username must not be blank");
        }
        if (displayName == null || displayName.isBlank()) {
            displayName = username;
        }
    }

    @Override
    public String toString() {
        return displayName;
    }
}
