package com.projectmanagement.domain.port.in;

import com.projectmanagement.domain.model.Project;

/**
 * Input port — use case for creating a new project.
 */
public interface CreateProjectUseCase {

    /**
     * Creates a new project from the given command.
     *
     * @param command the creation command carrying all required data
     * @return the newly created {@link Project} domain object
     */
    Project createProject(CreateProjectCommand command);
}
