package com.mycotech.backend.repository;

import com.mycotech.backend.domain.CultivationLog;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the CultivationLog entity.
 */
@Repository
public interface CultivationLogRepository extends JpaRepository<CultivationLog, Long> {
    @Query("select cultivationLog from CultivationLog cultivationLog where cultivationLog.createdBy.login = ?#{authentication.name}")
    List<CultivationLog> findByCreatedByIsCurrentUser();

    default Optional<CultivationLog> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<CultivationLog> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<CultivationLog> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select cultivationLog from CultivationLog cultivationLog left join fetch cultivationLog.farm left join fetch cultivationLog.batch left join fetch cultivationLog.room left join fetch cultivationLog.createdBy",
        countQuery = "select count(cultivationLog) from CultivationLog cultivationLog"
    )
    Page<CultivationLog> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select cultivationLog from CultivationLog cultivationLog left join fetch cultivationLog.farm left join fetch cultivationLog.batch left join fetch cultivationLog.room left join fetch cultivationLog.createdBy"
    )
    List<CultivationLog> findAllWithToOneRelationships();

    @Query(
        "select cultivationLog from CultivationLog cultivationLog left join fetch cultivationLog.farm left join fetch cultivationLog.batch left join fetch cultivationLog.room left join fetch cultivationLog.createdBy where cultivationLog.id =:id"
    )
    Optional<CultivationLog> findOneWithToOneRelationships(@Param("id") Long id);
}
