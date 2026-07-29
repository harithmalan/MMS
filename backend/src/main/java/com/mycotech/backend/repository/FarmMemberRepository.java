package com.mycotech.backend.repository;

import com.mycotech.backend.domain.FarmMember;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the FarmMember entity.
 */
@Repository
public interface FarmMemberRepository extends JpaRepository<FarmMember, Long> {
    @Query("select farmMember from FarmMember farmMember where farmMember.user.login = ?#{authentication.name}")
    List<FarmMember> findByUserIsCurrentUser();

    default Optional<FarmMember> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<FarmMember> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<FarmMember> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select farmMember from FarmMember farmMember left join fetch farmMember.farm left join fetch farmMember.user",
        countQuery = "select count(farmMember) from FarmMember farmMember"
    )
    Page<FarmMember> findAllWithToOneRelationships(Pageable pageable);

    @Query("select farmMember from FarmMember farmMember left join fetch farmMember.farm left join fetch farmMember.user")
    List<FarmMember> findAllWithToOneRelationships();

    @Query(
        "select farmMember from FarmMember farmMember left join fetch farmMember.farm left join fetch farmMember.user where farmMember.id =:id"
    )
    Optional<FarmMember> findOneWithToOneRelationships(@Param("id") Long id);
}
