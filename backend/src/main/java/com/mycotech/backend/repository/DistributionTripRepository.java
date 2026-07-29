package com.mycotech.backend.repository;

import com.mycotech.backend.domain.DistributionTrip;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the DistributionTrip entity.
 */
@Repository
public interface DistributionTripRepository extends JpaRepository<DistributionTrip, Long> {
    default Optional<DistributionTrip> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<DistributionTrip> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<DistributionTrip> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select distributionTrip from DistributionTrip distributionTrip left join fetch distributionTrip.farm",
        countQuery = "select count(distributionTrip) from DistributionTrip distributionTrip"
    )
    Page<DistributionTrip> findAllWithToOneRelationships(Pageable pageable);

    @Query("select distributionTrip from DistributionTrip distributionTrip left join fetch distributionTrip.farm")
    List<DistributionTrip> findAllWithToOneRelationships();

    @Query(
        "select distributionTrip from DistributionTrip distributionTrip left join fetch distributionTrip.farm where distributionTrip.id =:id"
    )
    Optional<DistributionTrip> findOneWithToOneRelationships(@Param("id") Long id);
}
