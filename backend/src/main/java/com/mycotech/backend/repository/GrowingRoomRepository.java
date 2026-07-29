package com.mycotech.backend.repository;

import com.mycotech.backend.domain.GrowingRoom;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the GrowingRoom entity.
 */
@Repository
public interface GrowingRoomRepository extends JpaRepository<GrowingRoom, Long> {
    default Optional<GrowingRoom> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<GrowingRoom> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<GrowingRoom> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select growingRoom from GrowingRoom growingRoom left join fetch growingRoom.farm",
        countQuery = "select count(growingRoom) from GrowingRoom growingRoom"
    )
    Page<GrowingRoom> findAllWithToOneRelationships(Pageable pageable);

    @Query("select growingRoom from GrowingRoom growingRoom left join fetch growingRoom.farm")
    List<GrowingRoom> findAllWithToOneRelationships();

    @Query("select growingRoom from GrowingRoom growingRoom left join fetch growingRoom.farm where growingRoom.id =:id")
    Optional<GrowingRoom> findOneWithToOneRelationships(@Param("id") Long id);
}
