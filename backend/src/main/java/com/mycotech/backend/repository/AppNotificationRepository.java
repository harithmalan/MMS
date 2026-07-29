package com.mycotech.backend.repository;

import com.mycotech.backend.domain.AppNotification;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the AppNotification entity.
 */
@Repository
public interface AppNotificationRepository extends JpaRepository<AppNotification, Long> {
    @Query("select appNotification from AppNotification appNotification where appNotification.recipient.login = ?#{authentication.name}")
    List<AppNotification> findByRecipientIsCurrentUser();

    default Optional<AppNotification> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<AppNotification> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<AppNotification> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select appNotification from AppNotification appNotification left join fetch appNotification.farm left join fetch appNotification.recipient",
        countQuery = "select count(appNotification) from AppNotification appNotification"
    )
    Page<AppNotification> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select appNotification from AppNotification appNotification left join fetch appNotification.farm left join fetch appNotification.recipient"
    )
    List<AppNotification> findAllWithToOneRelationships();

    @Query(
        "select appNotification from AppNotification appNotification left join fetch appNotification.farm left join fetch appNotification.recipient where appNotification.id =:id"
    )
    Optional<AppNotification> findOneWithToOneRelationships(@Param("id") Long id);
}
