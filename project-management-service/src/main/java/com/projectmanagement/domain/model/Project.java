package com.projectmanagement.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Core domain entity representing a Project.
 *
 * <p>This is a pure Java class with no framework annotations, keeping the domain
 * layer independent of any infrastructure concerns (hexagonal architecture).
 */
public final class Project {

    private final UUID id;
    private String name;
    private String description;
    private final UUID ownerId;
    private ProjectStatus status;
    private final Instant createdAt;
    private Instant updatedAt;

    /**
     * Full constructor used when reconstituting a project from persistence.
     */
    public Project(
            UUID id,
            String name,
            String description,
            UUID ownerId,
            ProjectStatus status,
            Instant createdAt,
            Instant updatedAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.description = description;
        this.ownerId = Objects.requireNonNull(ownerId, "ownerId must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
    }

    /**
     * Factory method for creating a brand-new project.
     * Assigns a random UUID and sets timestamps to now.
     */
    public static Project create(String name, String description, UUID ownerId) {
        Instant now = Instant.now();
        return new Project(UUID.randomUUID(), name, description, ownerId, ProjectStatus.ACTIVE, now, now);
    }

    /**
     * Returns a new {@link Builder} for constructing {@link Project} instances.
     *
     * <p>Useful in tests and in the application/persistence layers where all
     * fields need to be set explicitly.
     */
    public static Builder builder() {
        return new Builder();
    }

    // ── Builder ───────────────────────────────────────────────────────────────

    /**
     * Fluent builder for {@link Project}.
     */
    public static final class Builder {

        private UUID id;
        private String name;
        private String description;
        private UUID ownerId;
        private ProjectStatus status;
        private Instant createdAt;
        private Instant updatedAt;

        private Builder() {}

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder ownerId(UUID ownerId) {
            this.ownerId = ownerId;
            return this;
        }

        public Builder status(ProjectStatus status) {
            this.status = status;
            return this;
        }

        public Builder createdAt(Instant createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder updatedAt(Instant updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public Project build() {
            return new Project(id, name, description, ownerId, status, createdAt, updatedAt);
        }
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    // ── Domain behaviour ─────────────────────────────────────────────────────

    /**
     * Updates mutable fields of the project and refreshes the {@code updatedAt} timestamp.
     *
     * @param name        new name (must not be null or blank)
     * @param description new description (may be null)
     * @param status      new status (must not be null)
     */
    public void update(String name, String description, ProjectStatus status) {
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.description = description;
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.updatedAt = Instant.now();
    }

    /**
     * Soft-deletes the project by setting its status to {@link ProjectStatus#DELETED}.
     */
    public void markDeleted() {
        this.status = ProjectStatus.DELETED;
        this.updatedAt = Instant.now();
    }

    // ── equals / hashCode / toString ─────────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Project project)) return false;
        return Objects.equals(id, project.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Project{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", ownerId=" + ownerId +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
