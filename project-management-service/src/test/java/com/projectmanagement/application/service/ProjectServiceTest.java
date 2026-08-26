package com.projectmanagement.application.service;

import com.projectmanagement.application.exception.ProjectNotFoundException;
import com.projectmanagement.domain.model.Project;
import com.projectmanagement.domain.model.ProjectStatus;
import com.projectmanagement.domain.port.in.CreateProjectCommand;
import com.projectmanagement.domain.port.in.UpdateProjectCommand;
import com.projectmanagement.domain.port.out.ProjectRepository;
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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link ProjectService}.
 *
 * <p>All dependencies are mocked with Mockito so that these tests run without
 * a Spring context or a database.
 */
@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private ProjectService projectService;

    // -------------------------------------------------------------------------
    // Shared test fixtures
    // -------------------------------------------------------------------------

    private static final UUID PROJECT_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID OWNER_ID   = UUID.fromString("22222222-2222-2222-2222-222222222222");

    private Project existingProject;

    @BeforeEach
    void setUp() {
        existingProject = Project.builder()
                .id(PROJECT_ID)
                .name("Test Project")
                .description("A test project")
                .ownerId(OWNER_ID)
                .status(ProjectStatus.ACTIVE)
                .createdAt(Instant.parse("2024-01-01T00:00:00Z"))
                .updatedAt(Instant.parse("2024-01-01T00:00:00Z"))
                .build();
    }

    // =========================================================================
    // createProject
    // =========================================================================

    @Nested
    @DisplayName("createProject")
    class CreateProject {

        @Test
        @DisplayName("should create and return a new project with ACTIVE status")
        void createProject_success() {
            // Arrange
            CreateProjectCommand command = new CreateProjectCommand("New Project", "Description", OWNER_ID);
            when(projectRepository.save(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

            // Act
            Project result = projectService.createProject(command);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getId()).isNotNull();
            assertThat(result.getName()).isEqualTo("New Project");
            assertThat(result.getDescription()).isEqualTo("Description");
            assertThat(result.getOwnerId()).isEqualTo(OWNER_ID);
            assertThat(result.getStatus()).isEqualTo(ProjectStatus.ACTIVE);
            assertThat(result.getCreatedAt()).isNotNull();
            assertThat(result.getUpdatedAt()).isNotNull();

            ArgumentCaptor<Project> captor = ArgumentCaptor.forClass(Project.class);
            verify(projectRepository).save(captor.capture());
            assertThat(captor.getValue().getName()).isEqualTo("New Project");
        }

        @Test
        @DisplayName("should persist a project with null description when description is omitted")
        void createProject_nullDescription() {
            // Arrange
            CreateProjectCommand command = new CreateProjectCommand("Minimal", null, OWNER_ID);
            when(projectRepository.save(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

            // Act
            Project result = projectService.createProject(command);

            // Assert
            assertThat(result.getDescription()).isNull();
        }
    }

    // =========================================================================
    // getProject
    // =========================================================================

    @Nested
    @DisplayName("getProject")
    class GetProject {

        @Test
        @DisplayName("should return the project when it exists")
        void getProject_found() {
            // Arrange
            when(projectRepository.findById(PROJECT_ID)).thenReturn(Optional.of(existingProject));

            // Act
            Project result = projectService.getProject(PROJECT_ID);

            // Assert
            assertThat(result).isEqualTo(existingProject);
            verify(projectRepository).findById(PROJECT_ID);
        }

        @Test
        @DisplayName("should throw ProjectNotFoundException when project does not exist")
        void getProject_notFound() {
            // Arrange
            UUID unknownId = UUID.randomUUID();
            when(projectRepository.findById(unknownId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> projectService.getProject(unknownId))
                    .isInstanceOf(ProjectNotFoundException.class)
                    .hasMessageContaining(unknownId.toString());
        }
    }

    // =========================================================================
    // updateProject
    // =========================================================================

    @Nested
    @DisplayName("updateProject")
    class UpdateProject {

        @Test
        @DisplayName("should update and return the modified project")
        void updateProject_success() {
            // Arrange
            UpdateProjectCommand command = new UpdateProjectCommand("Updated Name", "Updated Desc", ProjectStatus.ARCHIVED);
            when(projectRepository.findById(PROJECT_ID)).thenReturn(Optional.of(existingProject));
            when(projectRepository.save(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

            // Act
            Project result = projectService.updateProject(PROJECT_ID, command);

            // Assert
            assertThat(result.getName()).isEqualTo("Updated Name");
            assertThat(result.getDescription()).isEqualTo("Updated Desc");
            assertThat(result.getStatus()).isEqualTo(ProjectStatus.ARCHIVED);
            assertThat(result.getUpdatedAt()).isAfterOrEqualTo(existingProject.getCreatedAt());
        }

        @Test
        @DisplayName("should throw ProjectNotFoundException when project does not exist")
        void updateProject_notFound() {
            // Arrange
            UUID unknownId = UUID.randomUUID();
            UpdateProjectCommand command = new UpdateProjectCommand("X", null, ProjectStatus.ACTIVE);
            when(projectRepository.findById(unknownId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> projectService.updateProject(unknownId, command))
                    .isInstanceOf(ProjectNotFoundException.class);
            verify(projectRepository, never()).save(any());
        }
    }

    // =========================================================================
    // deleteProject
    // =========================================================================

    @Nested
    @DisplayName("deleteProject")
    class DeleteProject {

        @Test
        @DisplayName("should soft-delete the project by setting status to DELETED")
        void deleteProject_success() {
            // Arrange
            when(projectRepository.findById(PROJECT_ID)).thenReturn(Optional.of(existingProject));
            when(projectRepository.save(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

            // Act
            projectService.deleteProject(PROJECT_ID);

            // Assert
            ArgumentCaptor<Project> captor = ArgumentCaptor.forClass(Project.class);
            verify(projectRepository).save(captor.capture());
            assertThat(captor.getValue().getStatus()).isEqualTo(ProjectStatus.DELETED);
        }

        @Test
        @DisplayName("should throw ProjectNotFoundException when project does not exist")
        void deleteProject_notFound() {
            // Arrange
            UUID unknownId = UUID.randomUUID();
            when(projectRepository.findById(unknownId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> projectService.deleteProject(unknownId))
                    .isInstanceOf(ProjectNotFoundException.class);
            verify(projectRepository, never()).save(any());
        }
    }

    // =========================================================================
    // listProjects
    // =========================================================================

    @Nested
    @DisplayName("listProjects")
    class ListProjects {

        @Test
        @DisplayName("should return all projects for the given owner")
        void listProjects_success() {
            // Arrange
            List<Project> projects = List.of(existingProject);
            when(projectRepository.findByOwnerId(OWNER_ID)).thenReturn(projects);

            // Act
            List<Project> result = projectService.listProjects(OWNER_ID);

            // Assert
            assertThat(result).hasSize(1).containsExactly(existingProject);
        }

        @Test
        @DisplayName("should return an empty list when the owner has no projects")
        void listProjects_empty() {
            // Arrange
            when(projectRepository.findByOwnerId(OWNER_ID)).thenReturn(List.of());

            // Act
            List<Project> result = projectService.listProjects(OWNER_ID);

            // Assert
            assertThat(result).isEmpty();
        }
    }
}
