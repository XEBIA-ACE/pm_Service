package com.projectmanagement.adapter.out.persistence;

import com.projectmanagement.domain.model.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link ProjectJpaEntity}.
 *
 * <p>This interface is an infrastructure detail and is used only by
 * {@link ProjectPersistenceAdapter}. It must not be referenced from the
 * domain or application layers.
 */
public interface ProjectJpaRepository extends JpaRepository<ProjectJpaEntity, UUID> {

    /**
     * Returns all projects owned by the given owner that are not in the
     * {@link ProjectStatus#DELETED} state.
     *
     * @param ownerId the UUID of the owner
     * @return list of matching JPA entities
     */
    @Query("SELECT p FROM ProjectJpaEntity p WHERE p.ownerId = :ownerId AND p.status <> :deletedStatus")
    List<ProjectJpaEntity> findByOwnerIdAndStatusNot(
            @Param("ownerId") UUID ownerId,
            @Param("deletedStatus") ProjectStatus deletedStatus);
}
