package com.mycotech.backend.repository;

import com.mycotech.backend.domain.DatasetFile;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the DatasetFile entity.
 */
@Repository
public interface DatasetFileRepository extends JpaRepository<DatasetFile, Long> {
    @Query("select datasetFile from DatasetFile datasetFile where datasetFile.uploadedBy.login = ?#{authentication.name}")
    List<DatasetFile> findByUploadedByIsCurrentUser();

    default Optional<DatasetFile> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<DatasetFile> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<DatasetFile> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select datasetFile from DatasetFile datasetFile left join fetch datasetFile.farm left join fetch datasetFile.uploadedBy",
        countQuery = "select count(datasetFile) from DatasetFile datasetFile"
    )
    Page<DatasetFile> findAllWithToOneRelationships(Pageable pageable);

    @Query("select datasetFile from DatasetFile datasetFile left join fetch datasetFile.farm left join fetch datasetFile.uploadedBy")
    List<DatasetFile> findAllWithToOneRelationships();

    @Query(
        "select datasetFile from DatasetFile datasetFile left join fetch datasetFile.farm left join fetch datasetFile.uploadedBy where datasetFile.id =:id"
    )
    Optional<DatasetFile> findOneWithToOneRelationships(@Param("id") Long id);
}
