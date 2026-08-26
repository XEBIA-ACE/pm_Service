package com.projectmanagement.domain.port.in;

import com.projectmanagement.domain.model.Project;

import java.util.List;
import java.util.UUID;

/**
 * Input port — use case for listing all projects belonging to a specific owner.
 */
public interface ListProjectsUseCase {

    /**
     * Returns all non-deleted projects owned by the given owner.
     *
     * @param ownerId the UUID of the owner whose projects should be listed
     * @return an unmodifiable list of {@link Project} domain objects; never {@code null}
     */
    List<Project> listProjects(UUID ownerId);
}
