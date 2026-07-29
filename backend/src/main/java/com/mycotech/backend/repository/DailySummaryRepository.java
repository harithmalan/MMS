package com.mycotech.backend.repository;

import com.mycotech.backend.domain.DailySummary;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the DailySummary entity.
 */
@Repository
public interface DailySummaryRepository extends JpaRepository<DailySummary, Long> {
    default Optional<DailySummary> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<DailySummary> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<DailySummary> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select dailySummary from DailySummary dailySummary left join fetch dailySummary.farm",
        countQuery = "select count(dailySummary) from DailySummary dailySummary"
    )
    Page<DailySummary> findAllWithToOneRelationships(Pageable pageable);

    @Query("select dailySummary from DailySummary dailySummary left join fetch dailySummary.farm")
    List<DailySummary> findAllWithToOneRelationships();

    @Query("select dailySummary from DailySummary dailySummary left join fetch dailySummary.farm where dailySummary.id =:id")
    Optional<DailySummary> findOneWithToOneRelationships(@Param("id") Long id);
}
