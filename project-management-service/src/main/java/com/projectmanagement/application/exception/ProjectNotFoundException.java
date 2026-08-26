package com.projectmanagement.application.exception;

import java.util.UUID;

/**
 * Thrown by the application layer when a requested project cannot be found.
 */
public class ProjectNotFoundException extends RuntimeException {

    private final UUID projectId;

    public ProjectNotFoundException(UUID projectId) {
        super("Project not found with id: " + projectId);
        this.projectId = projectId;
    }

    public UUID getProjectId() {
        return projectId;
    }
}
