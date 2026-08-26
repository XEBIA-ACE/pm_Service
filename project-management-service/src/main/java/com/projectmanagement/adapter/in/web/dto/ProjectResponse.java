package com.projectmanagement.adapter.in.web.dto;

import com.projectmanagement.domain.model.Project;
import com.projectmanagement.domain.model.ProjectStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO returned by all project endpoints.
 *
 * <p>This record is a pure data carrier — it has no dependency on JPA or any
 * other infrastructure concern.
 *
 * @param id          unique identifier of the project
 * @param name        display name
 * @param description optional description
 * @param ownerId     UUID of the owning user
 * @param status      current lifecycle status
 * @param createdAt   creation timestamp (UTC)
 * @param updatedAt   last-update timestamp (UTC)
 */
public record ProjectResponse(
        UUID id,
        String name,
        String description,
        UUID ownerId,
        ProjectStatus status,
        Instant createdAt,
        Instant updatedAt) {

    /**
     * Convenience factory method that maps a domain {@link Project} to this DTO.
     *
     * @param project the domain object to map
     * @return a new {@link ProjectResponse}
     */
    public static ProjectResponse from(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getOwnerId(),
                project.getStatus(),
                project.getCreatedAt(),
                project.getUpdatedAt());
    }
}
