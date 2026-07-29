package com.mycotech.backend.repository;

import com.mycotech.backend.domain.MushroomStrain;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the MushroomStrain entity.
 */
@Repository
public interface MushroomStrainRepository extends JpaRepository<MushroomStrain, Long> {
    default Optional<MushroomStrain> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<MushroomStrain> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<MushroomStrain> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select mushroomStrain from MushroomStrain mushroomStrain left join fetch mushroomStrain.farm",
        countQuery = "select count(mushroomStrain) from MushroomStrain mushroomStrain"
    )
    Page<MushroomStrain> findAllWithToOneRelationships(Pageable pageable);

    @Query("select mushroomStrain from MushroomStrain mushroomStrain left join fetch mushroomStrain.farm")
    List<MushroomStrain> findAllWithToOneRelationships();

    @Query("select mushroomStrain from MushroomStrain mushroomStrain left join fetch mushroomStrain.farm where mushroomStrain.id =:id")
    Optional<MushroomStrain> findOneWithToOneRelationships(@Param("id") Long id);
}
