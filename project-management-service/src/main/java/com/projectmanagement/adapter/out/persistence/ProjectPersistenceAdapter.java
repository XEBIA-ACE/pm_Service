package com.projectmanagement.adapter.out.persistence;

import com.projectmanagement.domain.model.Project;
import com.projectmanagement.domain.model.ProjectStatus;
import com.projectmanagement.domain.port.out.ProjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Outbound persistence adapter that implements the {@link ProjectRepository} output port
 * using Spring Data JPA.
 *
 * <p>This class is the only place in the codebase that knows about JPA. The domain
 * and application layers interact with it exclusively through the
 * {@link ProjectRepository} interface.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProjectPersistenceAdapter implements ProjectRepository {

    private final ProjectJpaRepository jpaRepository;
    private final ProjectMapper mapper;

    /**
     * {@inheritDoc}
     */
    @Override
    public Project save(Project project) {
        log.debug("Persisting project id={}", project.getId());
        ProjectJpaEntity entity = mapper.toJpaEntity(project);
        ProjectJpaEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Project> findById(UUID id) {
        log.debug("Looking up project id={}", id);
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    /**
     * {@inheritDoc}
     *
     * <p>Only returns projects whose status is not {@link ProjectStatus#DELETED}.
     */
    @Override
    public List<Project> findByOwnerId(UUID ownerId) {
        log.debug("Listing projects for ownerId={}", ownerId);
        return jpaRepository
                .findByOwnerIdAndStatusNot(ownerId, ProjectStatus.DELETED)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteById(UUID id) {
        log.debug("Deleting project id={}", id);
        jpaRepository.deleteById(id);
    }
}
