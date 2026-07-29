package com.mycotech.backend.repository;

import com.mycotech.backend.domain.HarvestRecord;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the HarvestRecord entity.
 */
@Repository
public interface HarvestRecordRepository extends JpaRepository<HarvestRecord, Long> {
    @Query("select harvestRecord from HarvestRecord harvestRecord where harvestRecord.recordedBy.login = ?#{authentication.name}")
    List<HarvestRecord> findByRecordedByIsCurrentUser();

    default Optional<HarvestRecord> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<HarvestRecord> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<HarvestRecord> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select harvestRecord from HarvestRecord harvestRecord left join fetch harvestRecord.farm left join fetch harvestRecord.batch left join fetch harvestRecord.product left join fetch harvestRecord.recordedBy",
        countQuery = "select count(harvestRecord) from HarvestRecord harvestRecord"
    )
    Page<HarvestRecord> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select harvestRecord from HarvestRecord harvestRecord left join fetch harvestRecord.farm left join fetch harvestRecord.batch left join fetch harvestRecord.product left join fetch harvestRecord.recordedBy"
    )
    List<HarvestRecord> findAllWithToOneRelationships();

    @Query(
        "select harvestRecord from HarvestRecord harvestRecord left join fetch harvestRecord.farm left join fetch harvestRecord.batch left join fetch harvestRecord.product left join fetch harvestRecord.recordedBy where harvestRecord.id =:id"
    )
    Optional<HarvestRecord> findOneWithToOneRelationships(@Param("id") Long id);
}
