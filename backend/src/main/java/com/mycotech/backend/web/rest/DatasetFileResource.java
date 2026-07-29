package com.mycotech.backend.web.rest;

import com.mycotech.backend.repository.DatasetFileRepository;
import com.mycotech.backend.service.DatasetFileService;
import com.mycotech.backend.service.dto.DatasetFileDTO;
import com.mycotech.backend.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.mycotech.backend.domain.DatasetFile}.
 */
@RestController
@RequestMapping("/api/dataset-files")
public class DatasetFileResource {

    private static final Logger LOG = LoggerFactory.getLogger(DatasetFileResource.class);

    private static final String ENTITY_NAME = "datasetFile";

    @Value("${jhipster.clientApp.name:mycotechBackend}")
    private String applicationName;

    private final DatasetFileService datasetFileService;

    private final DatasetFileRepository datasetFileRepository;

    public DatasetFileResource(DatasetFileService datasetFileService, DatasetFileRepository datasetFileRepository) {
        this.datasetFileService = datasetFileService;
        this.datasetFileRepository = datasetFileRepository;
    }

    /**
     * {@code POST  /dataset-files} : Create a new datasetFile.
     *
     * @param datasetFileDTO the datasetFileDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new datasetFileDTO, or with status {@code 400 (Bad Request)} if the datasetFile has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<DatasetFileDTO> createDatasetFile(@Valid @RequestBody DatasetFileDTO datasetFileDTO) throws URISyntaxException {
        LOG.debug("REST request to save DatasetFile : {}", datasetFileDTO);
        if (datasetFileDTO.getId() != null) {
            throw new BadRequestAlertException("A new datasetFile cannot already have an ID", ENTITY_NAME, "idexists");
        }
        datasetFileDTO = datasetFileService.save(datasetFileDTO);
        return ResponseEntity.created(new URI("/api/dataset-files/" + datasetFileDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, datasetFileDTO.getId().toString()))
            .body(datasetFileDTO);
    }

    /**
     * {@code PUT  /dataset-files/:id} : Updates an existing datasetFile.
     *
     * @param id the id of the datasetFileDTO to save.
     * @param datasetFileDTO the datasetFileDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated datasetFileDTO,
     * or with status {@code 400 (Bad Request)} if the datasetFileDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the datasetFileDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<DatasetFileDTO> updateDatasetFile(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody DatasetFileDTO datasetFileDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update DatasetFile : {}, {}", id, datasetFileDTO);
        if (datasetFileDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, datasetFileDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!datasetFileRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        datasetFileDTO = datasetFileService.update(datasetFileDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, datasetFileDTO.getId().toString()))
            .body(datasetFileDTO);
    }

    /**
     * {@code PATCH  /dataset-files/:id} : Partial updates given fields of an existing datasetFile, field will ignore if it is null
     *
     * @param id the id of the datasetFileDTO to save.
     * @param datasetFileDTO the datasetFileDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated datasetFileDTO,
     * or with status {@code 400 (Bad Request)} if the datasetFileDTO is not valid,
     * or with status {@code 404 (Not Found)} if the datasetFileDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the datasetFileDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<DatasetFileDTO> partialUpdateDatasetFile(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody DatasetFileDTO datasetFileDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update DatasetFile partially : {}, {}", id, datasetFileDTO);
        if (datasetFileDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, datasetFileDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!datasetFileRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<DatasetFileDTO> result = datasetFileService.partialUpdate(datasetFileDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, datasetFileDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /dataset-files} : get all the Dataset Files.
     *
     * @param pageable the pagination information.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Dataset Files in body.
     */
    @GetMapping("")
    public ResponseEntity<List<DatasetFileDTO>> getAllDatasetFiles(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get a page of DatasetFiles");
        Page<DatasetFileDTO> page;
        if (eagerload) {
            page = datasetFileService.findAllWithEagerRelationships(pageable);
        } else {
            page = datasetFileService.findAll(pageable);
        }
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /dataset-files/:id} : get the "id" datasetFile.
     *
     * @param id the id of the datasetFileDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the datasetFileDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<DatasetFileDTO> getDatasetFile(@PathVariable("id") Long id) {
        LOG.debug("REST request to get DatasetFile : {}", id);
        Optional<DatasetFileDTO> datasetFileDTO = datasetFileService.findOne(id);
        return ResponseUtil.wrapOrNotFound(datasetFileDTO);
    }

    /**
     * {@code DELETE  /dataset-files/:id} : delete the "id" datasetFile.
     *
     * @param id the id of the datasetFileDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDatasetFile(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete DatasetFile : {}", id);
        datasetFileService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
