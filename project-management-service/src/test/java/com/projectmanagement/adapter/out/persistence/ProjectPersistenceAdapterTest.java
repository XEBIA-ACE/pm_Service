package com.projectmanagement.adapter.out.persistence;

import com.projectmanagement.domain.model.Project;
import com.projectmanagement.domain.model.ProjectStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link ProjectPersistenceAdapter}.
 *
 * <p>All JPA interactions are mocked with Mockito so that these tests run
 * without a Spring context or a real database.
 */
@ExtendWith(MockitoExtension.class)
class ProjectPersistenceAdapterTest {

    @Mock
    private ProjectJpaRepository jpaRepository;

    @Mock
    private ProjectMapper mapper;

    @InjectMocks
    private ProjectPersistenceAdapter adapter;

    // -------------------------------------------------------------------------
    // Shared test fixtures
    // -------------------------------------------------------------------------

    private static final UUID PROJECT_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private static final UUID OWNER_ID   = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");

    private Project domainProject;
    private ProjectJpaEntity jpaEntity;

    @BeforeEach
    void setUp() {
        domainProject = Project.builder()
                .id(PROJECT_ID)
                .name("Adapter Test Project")
                .description("Testing the persistence adapter")
                .ownerId(OWNER_ID)
                .status(ProjectStatus.ACTIVE)
                .createdAt(Instant.parse("2024-06-01T12:00:00Z"))
                .updatedAt(Instant.parse("2024-06-01T12:00:00Z"))
                .build();

        jpaEntity = ProjectJpaEntity.builder()
                .id(PROJECT_ID)
                .name("Adapter Test Project")
                .description("Testing the persistence adapter")
                .ownerId(OWNER_ID)
                .status(ProjectStatus.ACTIVE)
                .createdAt(Instant.parse("2024-06-01T12:00:00Z"))
                .updatedAt(Instant.parse("2024-06-01T12:00:00Z"))
                .build();
    }

    // =========================================================================
    // save
    // =========================================================================

    @Nested
    @DisplayName("save")
    class Save {

        @Test
        @DisplayName("should map domain to JPA entity, persist it, and return the mapped domain object")
        void save_success() {
            // Arrange
            when(mapper.toJpaEntity(domainProject)).thenReturn(jpaEntity);
            when(jpaRepository.save(jpaEntity)).thenReturn(jpaEntity);
            when(mapper.toDomain(jpaEntity)).thenReturn(domainProject);

            // Act
            Project result = adapter.save(domainProject);

            // Assert
            assertThat(result).isEqualTo(domainProject);
            verify(mapper).toJpaEntity(domainProject);
            verify(jpaRepository).save(jpaEntity);
            verify(mapper).toDomain(jpaEntity);
        }
    }

    // =========================================================================
    // findById
    // =========================================================================

    @Nested
    @DisplayName("findById")
    class FindById {

        @Test
        @DisplayName("should return Optional containing the domain project when found")
        void findById_found() {
            // Arrange
            when(jpaRepository.findById(PROJECT_ID)).thenReturn(Optional.of(jpaEntity));
            when(mapper.toDomain(jpaEntity)).thenReturn(domainProject);

            // Act
            Optional<Project> result = adapter.findById(PROJECT_ID);

            // Assert
            assertThat(result).isPresent().contains(domainProject);
        }

        @Test
        @DisplayName("should return empty Optional when project is not found")
        void findById_notFound() {
            // Arrange
            UUID unknownId = UUID.randomUUID();
            when(jpaRepository.findById(unknownId)).thenReturn(Optional.empty());

            // Act
            Optional<Project> result = adapter.findById(unknownId);

            // Assert
            assertThat(result).isEmpty();
        }
    }

    // =========================================================================
    // findByOwnerId
    // =========================================================================

    @Nested
    @DisplayName("findByOwnerId")
    class FindByOwnerId {

        @Test
        @DisplayName("should return mapped domain projects for the given owner")
        void findByOwnerId_success() {
            // Arrange
            when(jpaRepository.findByOwnerIdAndStatusNot(OWNER_ID, ProjectStatus.DELETED))
                    .thenReturn(List.of(jpaEntity));
            when(mapper.toDomain(jpaEntity)).thenReturn(domainProject);

            // Act
            List<Project> result = adapter.findByOwnerId(OWNER_ID);

            // Assert
            assertThat(result).hasSize(1).containsExactly(domainProject);
        }

        @Test
        @DisplayName("should return an empty list when the owner has no projects")
        void findByOwnerId_empty() {
            // Arrange
            when(jpaRepository.findByOwnerIdAndStatusNot(OWNER_ID, ProjectStatus.DELETED))
                    .thenReturn(List.of());

            // Act
            List<Project> result = adapter.findByOwnerId(OWNER_ID);

            // Assert
            assertThat(result).isEmpty();
        }
    }

    // =========================================================================
    // deleteById
    // =========================================================================

    @Nested
    @DisplayName("deleteById")
    class DeleteById {

        @Test
        @DisplayName("should delegate to jpaRepository.deleteById with the correct id")
        void deleteById_success() {
            // Act
            adapter.deleteById(PROJECT_ID);

            // Assert
            ArgumentCaptor<UUID> captor = ArgumentCaptor.forClass(UUID.class);
            verify(jpaRepository).deleteById(captor.capture());
            assertThat(captor.getValue()).isEqualTo(PROJECT_ID);
        }
    }
}
