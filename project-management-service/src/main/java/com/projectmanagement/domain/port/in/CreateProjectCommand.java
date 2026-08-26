package com.projectmanagement.domain.port.in;

import java.util.Objects;
import java.util.UUID;

/**
 * Immutable command object carrying the data required to create a new project.
 *
 * <p>Uses a Java 21 record for concise, value-based semantics.
 *
 * @param name        the display name of the project (must not be blank)
 * @param description an optional description of the project
 * @param ownerId     the UUID of the user who will own the project
 */
public record CreateProjectCommand(
        String name,
        String description,
        UUID ownerId) {

    /**
     * Compact canonical constructor with validation.
     */
    public CreateProjectCommand {
        Objects.requireNonNull(name, "name must not be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        Objects.requireNonNull(ownerId, "ownerId must not be null");
    }
}
