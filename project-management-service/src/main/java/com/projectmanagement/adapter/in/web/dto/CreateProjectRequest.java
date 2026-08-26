package com.projectmanagement.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Request DTO for creating a new project.
 *
 * <p>Uses Jakarta Bean Validation annotations so that Spring MVC can reject
 * invalid payloads before they reach the application layer.
 */
public record CreateProjectRequest(

        @NotBlank(message = "Project name must not be blank")
        @Size(min = 1, max = 255, message = "Project name must be between 1 and 255 characters")
        String name,

        @Size(max = 2000, message = "Description must not exceed 2000 characters")
        String description,

        @NotNull(message = "ownerId must not be null")
        UUID ownerId) {
}
