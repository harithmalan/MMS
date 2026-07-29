package com.mycotech.backend.repository;

import com.mycotech.backend.domain.ScanEvent;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ScanEvent entity.
 */
@Repository
public interface ScanEventRepository extends JpaRepository<ScanEvent, Long> {
    @Query("select scanEvent from ScanEvent scanEvent where scanEvent.createdBy.login = ?#{authentication.name}")
    List<ScanEvent> findByCreatedByIsCurrentUser();

    default Optional<ScanEvent> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<ScanEvent> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<ScanEvent> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select scanEvent from ScanEvent scanEvent left join fetch scanEvent.farm left join fetch scanEvent.batch left join fetch scanEvent.inventoryItem left join fetch scanEvent.createdBy",
        countQuery = "select count(scanEvent) from ScanEvent scanEvent"
    )
    Page<ScanEvent> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select scanEvent from ScanEvent scanEvent left join fetch scanEvent.farm left join fetch scanEvent.batch left join fetch scanEvent.inventoryItem left join fetch scanEvent.createdBy"
    )
    List<ScanEvent> findAllWithToOneRelationships();

    @Query(
        "select scanEvent from ScanEvent scanEvent left join fetch scanEvent.farm left join fetch scanEvent.batch left join fetch scanEvent.inventoryItem left join fetch scanEvent.createdBy where scanEvent.id =:id"
    )
    Optional<ScanEvent> findOneWithToOneRelationships(@Param("id") Long id);
}
