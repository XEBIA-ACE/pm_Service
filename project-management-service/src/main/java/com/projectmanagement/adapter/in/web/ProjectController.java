package com.projectmanagement.adapter.in.web;

import com.projectmanagement.adapter.in.web.dto.CreateProjectRequest;
import com.projectmanagement.adapter.in.web.dto.ProjectResponse;
import com.projectmanagement.adapter.in.web.dto.UpdateProjectRequest;
import com.projectmanagement.application.exception.ProjectNotFoundException;
import com.projectmanagement.domain.model.Project;
import com.projectmanagement.domain.port.in.CreateProjectCommand;
import com.projectmanagement.domain.port.in.CreateProjectUseCase;
import com.projectmanagement.domain.port.in.DeleteProjectUseCase;
import com.projectmanagement.domain.port.in.GetProjectUseCase;
import com.projectmanagement.domain.port.in.ListProjectsUseCase;
import com.projectmanagement.domain.port.in.UpdateProjectCommand;
import com.projectmanagement.domain.port.in.UpdateProjectUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/**
 * REST adapter (inbound) for all project-related HTTP endpoints.
 *
 * <p>This controller translates HTTP requests into use-case commands and maps
 * domain results back to HTTP responses. It has no business logic of its own.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final CreateProjectUseCase createProjectUseCase;
    private final GetProjectUseCase getProjectUseCase;
    private final UpdateProjectUseCase updateProjectUseCase;
    private final DeleteProjectUseCase deleteProjectUseCase;
    private final ListProjectsUseCase listProjectsUseCase;

    // -------------------------------------------------------------------------
    // POST /api/v1/projects
    // -------------------------------------------------------------------------

    /**
     * Creates a new project.
     *
     * @param request the validated creation payload
     * @return 201 Created with the new project in the body and a Location header
     */
    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(
            @Valid @RequestBody CreateProjectRequest request) {

        log.info("POST /api/v1/projects — name='{}'", request.name());

        CreateProjectCommand command = new CreateProjectCommand(
                request.name(),
                request.description(),
                request.ownerId());

        Project project = createProjectUseCase.createProject(command);
        ProjectResponse response = ProjectResponse.from(project);

        URI location = URI.create("/api/v1/projects/" + project.getId());
        return ResponseEntity.created(location).body(response);
    }

    // -------------------------------------------------------------------------
    // GET /api/v1/projects/{id}
    // -------------------------------------------------------------------------

    /**
     * Retrieves a single project by its UUID.
     *
     * @param id the project UUID
     * @return 200 OK with the project, or 404 if not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getProject(@PathVariable UUID id) {
        log.debug("GET /api/v1/projects/{}", id);
        Project project = getProjectUseCase.getProject(id);
        return ResponseEntity.ok(ProjectResponse.from(project));
    }

    // -------------------------------------------------------------------------
    // PUT /api/v1/projects/{id}
    // -------------------------------------------------------------------------

    /**
     * Fully updates an existing project.
     *
     * @param id      the project UUID
     * @param request the validated update payload
     * @return 200 OK with the updated project
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponse> updateProject(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateProjectRequest request) {

        log.info("PUT /api/v1/projects/{}", id);

        UpdateProjectCommand command = new UpdateProjectCommand(
                request.name(),
                request.description(),
                request.status());

        Project project = updateProjectUseCase.updateProject(id, command);
        return ResponseEntity.ok(ProjectResponse.from(project));
    }

    // -------------------------------------------------------------------------
    // DELETE /api/v1/projects/{id}
    // -------------------------------------------------------------------------

    /**
     * Soft-deletes a project (marks it as DELETED).
     *
     * @param id the project UUID
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProject(@PathVariable UUID id) {
        log.info("DELETE /api/v1/projects/{}", id);
        deleteProjectUseCase.deleteProject(id);
    }

    // -------------------------------------------------------------------------
    // GET /api/v1/projects?ownerId=
    // -------------------------------------------------------------------------

    /**
     * Lists all projects belonging to the specified owner.
     *
     * @param ownerId the UUID of the owner
     * @return 200 OK with the list of projects (may be empty)
     */
    @GetMapping
    public ResponseEntity<List<ProjectResponse>> listProjects(
            @RequestParam UUID ownerId) {

        log.debug("GET /api/v1/projects?ownerId={}", ownerId);
        List<ProjectResponse> responses = listProjectsUseCase.listProjects(ownerId)
                .stream()
                .map(ProjectResponse::from)
                .toList();
        return ResponseEntity.ok(responses);
    }

    // -------------------------------------------------------------------------
    // Exception handlers
    // -------------------------------------------------------------------------

    /**
     * Translates {@link ProjectNotFoundException} into an RFC 9457 Problem Detail response.
     */
    @ExceptionHandler(ProjectNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleProjectNotFound(ProjectNotFoundException ex) {
        log.warn("Project not found: {}", ex.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Project Not Found");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem);
    }
}
