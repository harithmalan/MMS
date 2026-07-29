package com.mycotech.backend.repository;

import com.mycotech.backend.domain.InventoryMovement;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the InventoryMovement entity.
 */
@Repository
public interface InventoryMovementRepository extends JpaRepository<InventoryMovement, Long> {
    @Query(
        "select inventoryMovement from InventoryMovement inventoryMovement where inventoryMovement.createdBy.login = ?#{authentication.name}"
    )
    List<InventoryMovement> findByCreatedByIsCurrentUser();

    default Optional<InventoryMovement> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<InventoryMovement> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<InventoryMovement> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select inventoryMovement from InventoryMovement inventoryMovement left join fetch inventoryMovement.farm left join fetch inventoryMovement.item left join fetch inventoryMovement.batch left join fetch inventoryMovement.createdBy",
        countQuery = "select count(inventoryMovement) from InventoryMovement inventoryMovement"
    )
    Page<InventoryMovement> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select inventoryMovement from InventoryMovement inventoryMovement left join fetch inventoryMovement.farm left join fetch inventoryMovement.item left join fetch inventoryMovement.batch left join fetch inventoryMovement.createdBy"
    )
    List<InventoryMovement> findAllWithToOneRelationships();

    @Query(
        "select inventoryMovement from InventoryMovement inventoryMovement left join fetch inventoryMovement.farm left join fetch inventoryMovement.item left join fetch inventoryMovement.batch left join fetch inventoryMovement.createdBy where inventoryMovement.id =:id"
    )
    Optional<InventoryMovement> findOneWithToOneRelationships(@Param("id") Long id);
}
