package com.mycotech.backend.web.rest;

import com.mycotech.backend.repository.BatchIssueRepository;
import com.mycotech.backend.service.BatchIssueService;
import com.mycotech.backend.service.dto.BatchIssueDTO;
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
 * REST controller for managing {@link com.mycotech.backend.domain.BatchIssue}.
 */
@RestController
@RequestMapping("/api/batch-issues")
public class BatchIssueResource {

    private static final Logger LOG = LoggerFactory.getLogger(BatchIssueResource.class);

    private static final String ENTITY_NAME = "batchIssue";

    @Value("${jhipster.clientApp.name:mycotechBackend}")
    private String applicationName;

    private final BatchIssueService batchIssueService;

    private final BatchIssueRepository batchIssueRepository;

    public BatchIssueResource(BatchIssueService batchIssueService, BatchIssueRepository batchIssueRepository) {
        this.batchIssueService = batchIssueService;
        this.batchIssueRepository = batchIssueRepository;
    }

    /**
     * {@code POST  /batch-issues} : Create a new batchIssue.
     *
     * @param batchIssueDTO the batchIssueDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new batchIssueDTO, or with status {@code 400 (Bad Request)} if the batchIssue has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<BatchIssueDTO> createBatchIssue(@Valid @RequestBody BatchIssueDTO batchIssueDTO) throws URISyntaxException {
        LOG.debug("REST request to save BatchIssue : {}", batchIssueDTO);
        if (batchIssueDTO.getId() != null) {
            throw new BadRequestAlertException("A new batchIssue cannot already have an ID", ENTITY_NAME, "idexists");
        }
        batchIssueDTO = batchIssueService.save(batchIssueDTO);
        return ResponseEntity.created(new URI("/api/batch-issues/" + batchIssueDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, batchIssueDTO.getId().toString()))
            .body(batchIssueDTO);
    }

    /**
     * {@code PUT  /batch-issues/:id} : Updates an existing batchIssue.
     *
     * @param id the id of the batchIssueDTO to save.
     * @param batchIssueDTO the batchIssueDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated batchIssueDTO,
     * or with status {@code 400 (Bad Request)} if the batchIssueDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the batchIssueDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<BatchIssueDTO> updateBatchIssue(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody BatchIssueDTO batchIssueDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update BatchIssue : {}, {}", id, batchIssueDTO);
        if (batchIssueDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, batchIssueDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!batchIssueRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        batchIssueDTO = batchIssueService.update(batchIssueDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, batchIssueDTO.getId().toString()))
            .body(batchIssueDTO);
    }

    /**
     * {@code PATCH  /batch-issues/:id} : Partial updates given fields of an existing batchIssue, field will ignore if it is null
     *
     * @param id the id of the batchIssueDTO to save.
     * @param batchIssueDTO the batchIssueDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated batchIssueDTO,
     * or with status {@code 400 (Bad Request)} if the batchIssueDTO is not valid,
     * or with status {@code 404 (Not Found)} if the batchIssueDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the batchIssueDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<BatchIssueDTO> partialUpdateBatchIssue(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody BatchIssueDTO batchIssueDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update BatchIssue partially : {}, {}", id, batchIssueDTO);
        if (batchIssueDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, batchIssueDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!batchIssueRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<BatchIssueDTO> result = batchIssueService.partialUpdate(batchIssueDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, batchIssueDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /batch-issues} : get all the Batch Issues.
     *
     * @param pageable the pagination information.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Batch Issues in body.
     */
    @GetMapping("")
    public ResponseEntity<List<BatchIssueDTO>> getAllBatchIssues(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get a page of BatchIssues");
        Page<BatchIssueDTO> page;
        if (eagerload) {
            page = batchIssueService.findAllWithEagerRelationships(pageable);
        } else {
            page = batchIssueService.findAll(pageable);
        }
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /batch-issues/:id} : get the "id" batchIssue.
     *
     * @param id the id of the batchIssueDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the batchIssueDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<BatchIssueDTO> getBatchIssue(@PathVariable("id") Long id) {
        LOG.debug("REST request to get BatchIssue : {}", id);
        Optional<BatchIssueDTO> batchIssueDTO = batchIssueService.findOne(id);
        return ResponseUtil.wrapOrNotFound(batchIssueDTO);
    }

    /**
     * {@code DELETE  /batch-issues/:id} : delete the "id" batchIssue.
     *
     * @param id the id of the batchIssueDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBatchIssue(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete BatchIssue : {}", id);
        batchIssueService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
