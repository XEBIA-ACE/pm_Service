package com.projectmanagement.domain.port.in;

import com.projectmanagement.domain.model.ProjectStatus;

import java.util.Objects;

/**
 * Immutable command object carrying the data required to update an existing project.
 *
 * <p>Uses a Java 21 record for concise, value-based semantics.
 *
 * @param name        the new display name of the project (must not be blank)
 * @param description the new description (may be null to clear it)
 * @param status      the new lifecycle status (must not be null)
 */
public record UpdateProjectCommand(
        String name,
        String description,
        ProjectStatus status) {

    /**
     * Compact canonical constructor with validation.
     */
    public UpdateProjectCommand {
        Objects.requireNonNull(name, "name must not be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        Objects.requireNonNull(status, "status must not be null");
    }
}
