package com.mycotech.backend.repository;

import com.mycotech.backend.domain.DeliveryStop;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the DeliveryStop entity.
 */
@Repository
public interface DeliveryStopRepository extends JpaRepository<DeliveryStop, Long> {
    default Optional<DeliveryStop> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<DeliveryStop> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<DeliveryStop> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select deliveryStop from DeliveryStop deliveryStop left join fetch deliveryStop.trip left join fetch deliveryStop.salesOrder left join fetch deliveryStop.customer",
        countQuery = "select count(deliveryStop) from DeliveryStop deliveryStop"
    )
    Page<DeliveryStop> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select deliveryStop from DeliveryStop deliveryStop left join fetch deliveryStop.trip left join fetch deliveryStop.salesOrder left join fetch deliveryStop.customer"
    )
    List<DeliveryStop> findAllWithToOneRelationships();

    @Query(
        "select deliveryStop from DeliveryStop deliveryStop left join fetch deliveryStop.trip left join fetch deliveryStop.salesOrder left join fetch deliveryStop.customer where deliveryStop.id =:id"
    )
    Optional<DeliveryStop> findOneWithToOneRelationships(@Param("id") Long id);
}
