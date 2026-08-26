package com.projectmanagement.adapter.in.web.dto;

import com.projectmanagement.domain.model.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for updating an existing project.
 *
 * <p>All fields are required on an update; partial updates are not supported
 * by this endpoint (use PATCH semantics if partial updates are needed later).
 */
public record UpdateProjectRequest(

        @NotBlank(message = "Project name must not be blank")
        @Size(min = 1, max = 255, message = "Project name must be between 1 and 255 characters")
        String name,

        @Size(max = 2000, message = "Description must not exceed 2000 characters")
        String description,

        @NotNull(message = "status must not be null")
        ProjectStatus status) {
}
