package com.projectmanagement.domain.port.in;

import com.projectmanagement.domain.model.Project;

import java.util.UUID;

/**
 * Input port — use case for updating an existing project.
 */
public interface UpdateProjectUseCase {

    /**
     * Updates the mutable fields of an existing project.
     *
     * @param projectId the UUID of the project to update
     * @param command   the update command carrying the new field values
     * @return the updated {@link Project} domain object
     * @throws com.projectmanagement.application.exception.ProjectNotFoundException if no project exists with the given id
     */
    Project updateProject(UUID projectId, UpdateProjectCommand command);
}
