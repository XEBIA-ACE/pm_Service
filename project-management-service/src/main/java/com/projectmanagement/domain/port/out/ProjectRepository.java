package com.projectmanagement.domain.port.out;

import com.projectmanagement.domain.model.Project;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port — defines the persistence contract that the application layer
 * requires from any storage adapter.
 *
 * <p>Implementations live in the {@code adapter.out.persistence} package and
 * must not leak JPA or any other infrastructure concern into this interface.
 */
public interface ProjectRepository {

    /**
     * Persists a new project or updates an existing one.
     *
     * @param project the domain project to save
     * @return the saved project (may differ from the input if the adapter enriches it)
     */
    Project save(Project project);

    /**
     * Finds a project by its unique identifier.
     *
     * @param id the UUID of the project
     * @return an {@link Optional} containing the project if found, or empty otherwise
     */
    Optional<Project> findById(UUID id);

    /**
     * Returns all projects owned by the specified owner.
     *
     * @param ownerId the UUID of the owner
     * @return a list of projects; never {@code null}, may be empty
     */
    List<Project> findByOwnerId(UUID ownerId);

    /**
     * Removes a project from the store by its unique identifier.
     *
     * <p>If no project with the given id exists, this method is a no-op.
     *
     * @param id the UUID of the project to delete
     */
    void deleteById(UUID id);
}
