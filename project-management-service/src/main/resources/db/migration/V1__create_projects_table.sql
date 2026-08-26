-- =============================================================================
-- V1__create_projects_table.sql
-- Flyway migration: initial schema for the Project Management Service
-- =============================================================================

CREATE TABLE IF NOT EXISTS projects (
    id          UUID         NOT NULL,
    name        VARCHAR(255) NOT NULL,
    description VARCHAR(2000),
    owner_id    UUID         NOT NULL,
    status      VARCHAR(50)  NOT NULL DEFAULT 'ACTIVE',
    created_at  TIMESTAMPTZ  NOT NULL,
    updated_at  TIMESTAMPTZ  NOT NULL,

    CONSTRAINT pk_projects PRIMARY KEY (id),
    CONSTRAINT chk_projects_status CHECK (status IN ('ACTIVE', 'ARCHIVED', 'DELETED'))
);

-- Index to speed up the common query: list all projects for a given owner
CREATE INDEX IF NOT EXISTS idx_projects_owner_id ON projects (owner_id);

-- Index to speed up filtering by status (e.g., excluding DELETED)
CREATE INDEX IF NOT EXISTS idx_projects_status ON projects (status);

-- Composite index for the most common combined query pattern
CREATE INDEX IF NOT EXISTS idx_projects_owner_status ON projects (owner_id, status);

COMMENT ON TABLE  projects              IS 'Stores all project records managed by the Project Management Service.';
COMMENT ON COLUMN projects.id          IS 'Universally unique identifier for the project (UUID v4).';
COMMENT ON COLUMN projects.name        IS 'Human-readable display name of the project.';
COMMENT ON COLUMN projects.description IS 'Optional free-text description of the project.';
COMMENT ON COLUMN projects.owner_id    IS 'UUID of the user who owns this project.';
COMMENT ON COLUMN projects.status      IS 'Lifecycle status: ACTIVE | ARCHIVED | DELETED.';
COMMENT ON COLUMN projects.created_at  IS 'UTC timestamp when the project was first created.';
COMMENT ON COLUMN projects.updated_at  IS 'UTC timestamp of the most recent update to the project.';
