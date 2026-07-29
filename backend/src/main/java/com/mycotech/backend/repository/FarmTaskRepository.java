package com.mycotech.backend.repository;

import com.mycotech.backend.domain.FarmTask;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the FarmTask entity.
 */
@Repository
public interface FarmTaskRepository extends JpaRepository<FarmTask, Long> {
    @Query("select farmTask from FarmTask farmTask where farmTask.assignedTo.login = ?#{authentication.name}")
    List<FarmTask> findByAssignedToIsCurrentUser();

    @Query("select farmTask from FarmTask farmTask where farmTask.createdBy.login = ?#{authentication.name}")
    List<FarmTask> findByCreatedByIsCurrentUser();

    default Optional<FarmTask> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<FarmTask> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<FarmTask> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select farmTask from FarmTask farmTask left join fetch farmTask.farm left join fetch farmTask.room left join fetch farmTask.batch left join fetch farmTask.assignedTo left join fetch farmTask.createdBy",
        countQuery = "select count(farmTask) from FarmTask farmTask"
    )
    Page<FarmTask> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select farmTask from FarmTask farmTask left join fetch farmTask.farm left join fetch farmTask.room left join fetch farmTask.batch left join fetch farmTask.assignedTo left join fetch farmTask.createdBy"
    )
    List<FarmTask> findAllWithToOneRelationships();

    @Query(
        "select farmTask from FarmTask farmTask left join fetch farmTask.farm left join fetch farmTask.room left join fetch farmTask.batch left join fetch farmTask.assignedTo left join fetch farmTask.createdBy where farmTask.id =:id"
    )
    Optional<FarmTask> findOneWithToOneRelationships(@Param("id") Long id);
}
