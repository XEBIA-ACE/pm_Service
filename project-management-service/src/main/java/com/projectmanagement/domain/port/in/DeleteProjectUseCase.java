package com.projectmanagement.domain.port.in;

import java.util.UUID;

/**
 * Input port — use case for deleting (soft-deleting) a project.
 */
public interface DeleteProjectUseCase {

    /**
     * Soft-deletes a project by marking its status as {@code DELETED}.
     *
     * @param projectId the UUID of the project to delete
     * @throws com.projectmanagement.application.exception.ProjectNotFoundException if no project exists with the given id
     */
    void deleteProject(UUID projectId);
}
