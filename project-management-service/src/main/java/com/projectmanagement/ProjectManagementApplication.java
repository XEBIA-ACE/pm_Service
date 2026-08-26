package com.projectmanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Project Management Service.
 *
 * <p>This service follows the Hexagonal Architecture (Ports and Adapters) pattern:
 * <ul>
 *   <li><b>Domain</b>  — pure business logic, no framework dependencies</li>
 *   <li><b>Application</b> — use-case orchestration (input/output ports)</li>
 *   <li><b>Adapters (in)</b>  — REST controllers that drive the application</li>
 *   <li><b>Adapters (out)</b> — JPA persistence that the application drives</li>
 * </ul>
 */
@SpringBootApplication
public class ProjectManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProjectManagementApplication.class, args);
    }
}
