package com.projectmanagement.adapter.out.persistence;

import com.projectmanagement.domain.model.Project;
import org.springframework.stereotype.Component;

/**
 * Stateless mapper that converts between the domain {@link Project} object and
 * the JPA {@link ProjectJpaEntity}.
 *
 * <p>Keeping the mapping logic here (rather than in the adapter or the entity)
 * makes each class easier to test in isolation.
 */
@Component
public class ProjectMapper {

    /**
     * Maps a domain {@link Project} to a {@link ProjectJpaEntity} suitable for
     * persistence.
     *
     * @param project the domain object to map
     * @return a new {@link ProjectJpaEntity}
     */
    public ProjectJpaEntity toJpaEntity(Project project) {
        return ProjectJpaEntity.builder()
                .id(project.getId())
                .name(project.getName())
                .description(project.getDescription())
                .ownerId(project.getOwnerId())
                .status(project.getStatus())
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
                .build();
    }

    /**
     * Maps a {@link ProjectJpaEntity} retrieved from the database back to a
     * domain {@link Project}.
     *
     * @param entity the JPA entity to map
     * @return a new {@link Project}
     */
    public Project toDomain(ProjectJpaEntity entity) {
        return Project.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .ownerId(entity.getOwnerId())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
