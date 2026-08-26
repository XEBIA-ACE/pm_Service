package com.projectmanagement.domain.port.in;

import com.projectmanagement.domain.model.Project;

import java.util.UUID;

/**
 * Input port — use case for retrieving a single project by its identifier.
 */
public interface GetProjectUseCase {

    /**
     * Retrieves a project by its unique identifier.
     *
     * @param projectId the UUID of the project to retrieve
     * @return the found {@link Project} domain object
     * @throws com.projectmanagement.application.exception.ProjectNotFoundException if no project exists with the given id
     */
    Project getProject(UUID projectId);
}
