package com.projectmanagement.application.service;

import com.projectmanagement.application.exception.ProjectNotFoundException;
import com.projectmanagement.domain.model.Project;
import com.projectmanagement.domain.model.ProjectStatus;
import com.projectmanagement.domain.port.in.CreateProjectCommand;
import com.projectmanagement.domain.port.in.CreateProjectUseCase;
import com.projectmanagement.domain.port.in.DeleteProjectUseCase;
import com.projectmanagement.domain.port.in.GetProjectUseCase;
import com.projectmanagement.domain.port.in.ListProjectsUseCase;
import com.projectmanagement.domain.port.in.UpdateProjectCommand;
import com.projectmanagement.domain.port.in.UpdateProjectUseCase;
import com.projectmanagement.domain.port.out.ProjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Application service that orchestrates all project-related use cases.
 *
 * <p>This class sits at the centre of the hexagonal architecture: it depends only
 * on domain objects and port interfaces — never on infrastructure details.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ProjectService implements
        CreateProjectUseCase,
        GetProjectUseCase,
        UpdateProjectUseCase,
        DeleteProjectUseCase,
        ListProjectsUseCase {

    private final ProjectRepository projectRepository;

    // -------------------------------------------------------------------------
    // CreateProjectUseCase
    // -------------------------------------------------------------------------

    @Override
    public Project createProject(CreateProjectCommand command) {
        log.info("Creating project with name='{}' for ownerId={}", command.name(), command.ownerId());

        Instant now = Instant.now();
        Project project = Project.builder()
                .id(UUID.randomUUID())
                .name(command.name())
                .description(command.description())
                .ownerId(command.ownerId())
                .status(ProjectStatus.ACTIVE)
                .createdAt(now)
                .updatedAt(now)
                .build();

        Project saved = projectRepository.save(project);
        log.info("Project created with id={}", saved.getId());
        return saved;
    }

    // -------------------------------------------------------------------------
    // GetProjectUseCase
    // -------------------------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public Project getProject(UUID projectId) {
        log.debug("Fetching project id={}", projectId);
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));
    }

    // -------------------------------------------------------------------------
    // UpdateProjectUseCase
    // -------------------------------------------------------------------------

    @Override
    public Project updateProject(UUID projectId, UpdateProjectCommand command) {
        log.info("Updating project id={}", projectId);

        Project existing = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));

        Project updated = Project.builder()
                .id(existing.getId())
                .name(command.name())
                .description(command.description())
                .ownerId(existing.getOwnerId())
                .status(command.status())
                .createdAt(existing.getCreatedAt())
                .updatedAt(Instant.now())
                .build();

        Project saved = projectRepository.save(updated);
        log.info("Project id={} updated successfully", projectId);
        return saved;
    }

    // -------------------------------------------------------------------------
    // DeleteProjectUseCase
    // -------------------------------------------------------------------------

    @Override
    public void deleteProject(UUID projectId) {
        log.info("Soft-deleting project id={}", projectId);

        Project existing = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));

        Project deleted = Project.builder()
                .id(existing.getId())
                .name(existing.getName())
                .description(existing.getDescription())
                .ownerId(existing.getOwnerId())
                .status(ProjectStatus.DELETED)
                .createdAt(existing.getCreatedAt())
                .updatedAt(Instant.now())
                .build();

        projectRepository.save(deleted);
        log.info("Project id={} marked as DELETED", projectId);
    }

    // -------------------------------------------------------------------------
    // ListProjectsUseCase
    // -------------------------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<Project> listProjects(UUID ownerId) {
        log.debug("Listing projects for ownerId={}", ownerId);
        return projectRepository.findByOwnerId(ownerId);
    }
}
