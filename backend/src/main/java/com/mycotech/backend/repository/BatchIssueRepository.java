package com.mycotech.backend.repository;

import com.mycotech.backend.domain.BatchIssue;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the BatchIssue entity.
 */
@Repository
public interface BatchIssueRepository extends JpaRepository<BatchIssue, Long> {
    @Query("select batchIssue from BatchIssue batchIssue where batchIssue.reportedBy.login = ?#{authentication.name}")
    List<BatchIssue> findByReportedByIsCurrentUser();

    default Optional<BatchIssue> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<BatchIssue> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<BatchIssue> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select batchIssue from BatchIssue batchIssue left join fetch batchIssue.farm left join fetch batchIssue.batch left join fetch batchIssue.room left join fetch batchIssue.reportedBy",
        countQuery = "select count(batchIssue) from BatchIssue batchIssue"
    )
    Page<BatchIssue> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select batchIssue from BatchIssue batchIssue left join fetch batchIssue.farm left join fetch batchIssue.batch left join fetch batchIssue.room left join fetch batchIssue.reportedBy"
    )
    List<BatchIssue> findAllWithToOneRelationships();

    @Query(
        "select batchIssue from BatchIssue batchIssue left join fetch batchIssue.farm left join fetch batchIssue.batch left join fetch batchIssue.room left join fetch batchIssue.reportedBy where batchIssue.id =:id"
    )
    Optional<BatchIssue> findOneWithToOneRelationships(@Param("id") Long id);
}
