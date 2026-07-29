package com.mycotech.backend.repository;

import com.mycotech.backend.domain.DemandRecord;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the DemandRecord entity.
 */
@Repository
public interface DemandRecordRepository extends JpaRepository<DemandRecord, Long> {
    default Optional<DemandRecord> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<DemandRecord> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<DemandRecord> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select demandRecord from DemandRecord demandRecord left join fetch demandRecord.farm left join fetch demandRecord.product",
        countQuery = "select count(demandRecord) from DemandRecord demandRecord"
    )
    Page<DemandRecord> findAllWithToOneRelationships(Pageable pageable);

    @Query("select demandRecord from DemandRecord demandRecord left join fetch demandRecord.farm left join fetch demandRecord.product")
    List<DemandRecord> findAllWithToOneRelationships();

    @Query(
        "select demandRecord from DemandRecord demandRecord left join fetch demandRecord.farm left join fetch demandRecord.product where demandRecord.id =:id"
    )
    Optional<DemandRecord> findOneWithToOneRelationships(@Param("id") Long id);
}
