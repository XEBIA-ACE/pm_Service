package com.projectmanagement.domain.model;

/**
 * Represents the lifecycle status of a {@link Project}.
 */
public enum ProjectStatus {

    /** The project is currently active and visible to all participants. */
    ACTIVE,

    /** The project has been archived and is read-only. */
    ARCHIVED,

    /** The project has been soft-deleted and should not appear in normal queries. */
    DELETED
}
