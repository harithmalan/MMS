package com.mycotech.backend.repository;

import com.mycotech.backend.domain.CultivationBatch;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the CultivationBatch entity.
 */
@Repository
public interface CultivationBatchRepository extends JpaRepository<CultivationBatch, Long> {
    default Optional<CultivationBatch> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<CultivationBatch> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<CultivationBatch> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select cultivationBatch from CultivationBatch cultivationBatch left join fetch cultivationBatch.farm left join fetch cultivationBatch.room left join fetch cultivationBatch.strain",
        countQuery = "select count(cultivationBatch) from CultivationBatch cultivationBatch"
    )
    Page<CultivationBatch> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select cultivationBatch from CultivationBatch cultivationBatch left join fetch cultivationBatch.farm left join fetch cultivationBatch.room left join fetch cultivationBatch.strain"
    )
    List<CultivationBatch> findAllWithToOneRelationships();

    @Query(
        "select cultivationBatch from CultivationBatch cultivationBatch left join fetch cultivationBatch.farm left join fetch cultivationBatch.room left join fetch cultivationBatch.strain where cultivationBatch.id =:id"
    )
    Optional<CultivationBatch> findOneWithToOneRelationships(@Param("id") Long id);
}
