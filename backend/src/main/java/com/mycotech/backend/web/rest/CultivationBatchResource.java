package com.mycotech.backend.web.rest;

import com.mycotech.backend.repository.CultivationBatchRepository;
import com.mycotech.backend.service.CultivationBatchService;
import com.mycotech.backend.service.dto.CultivationBatchDTO;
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
 * REST controller for managing {@link com.mycotech.backend.domain.CultivationBatch}.
 */
@RestController
@RequestMapping("/api/cultivation-batches")
public class CultivationBatchResource {

    private static final Logger LOG = LoggerFactory.getLogger(CultivationBatchResource.class);

    private static final String ENTITY_NAME = "cultivationBatch";

    @Value("${jhipster.clientApp.name:mycotechBackend}")
    private String applicationName;

    private final CultivationBatchService cultivationBatchService;

    private final CultivationBatchRepository cultivationBatchRepository;

    public CultivationBatchResource(
        CultivationBatchService cultivationBatchService,
        CultivationBatchRepository cultivationBatchRepository
    ) {
        this.cultivationBatchService = cultivationBatchService;
        this.cultivationBatchRepository = cultivationBatchRepository;
    }

    /**
     * {@code POST  /cultivation-batches} : Create a new cultivationBatch.
     *
     * @param cultivationBatchDTO the cultivationBatchDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new cultivationBatchDTO, or with status {@code 400 (Bad Request)} if the cultivationBatch has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<CultivationBatchDTO> createCultivationBatch(@Valid @RequestBody CultivationBatchDTO cultivationBatchDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save CultivationBatch : {}", cultivationBatchDTO);
        if (cultivationBatchDTO.getId() != null) {
            throw new BadRequestAlertException("A new cultivationBatch cannot already have an ID", ENTITY_NAME, "idexists");
        }
        cultivationBatchDTO = cultivationBatchService.save(cultivationBatchDTO);
        return ResponseEntity.created(new URI("/api/cultivation-batches/" + cultivationBatchDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, cultivationBatchDTO.getId().toString()))
            .body(cultivationBatchDTO);
    }

    /**
     * {@code PUT  /cultivation-batches/:id} : Updates an existing cultivationBatch.
     *
     * @param id the id of the cultivationBatchDTO to save.
     * @param cultivationBatchDTO the cultivationBatchDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated cultivationBatchDTO,
     * or with status {@code 400 (Bad Request)} if the cultivationBatchDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the cultivationBatchDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<CultivationBatchDTO> updateCultivationBatch(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody CultivationBatchDTO cultivationBatchDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update CultivationBatch : {}, {}", id, cultivationBatchDTO);
        if (cultivationBatchDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, cultivationBatchDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!cultivationBatchRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        cultivationBatchDTO = cultivationBatchService.update(cultivationBatchDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, cultivationBatchDTO.getId().toString()))
            .body(cultivationBatchDTO);
    }

    /**
     * {@code PATCH  /cultivation-batches/:id} : Partial updates given fields of an existing cultivationBatch, field will ignore if it is null
     *
     * @param id the id of the cultivationBatchDTO to save.
     * @param cultivationBatchDTO the cultivationBatchDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated cultivationBatchDTO,
     * or with status {@code 400 (Bad Request)} if the cultivationBatchDTO is not valid,
     * or with status {@code 404 (Not Found)} if the cultivationBatchDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the cultivationBatchDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<CultivationBatchDTO> partialUpdateCultivationBatch(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody CultivationBatchDTO cultivationBatchDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update CultivationBatch partially : {}, {}", id, cultivationBatchDTO);
        if (cultivationBatchDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, cultivationBatchDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!cultivationBatchRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<CultivationBatchDTO> result = cultivationBatchService.partialUpdate(cultivationBatchDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, cultivationBatchDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /cultivation-batches} : get all the Cultivation Batches.
     *
     * @param pageable the pagination information.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Cultivation Batches in body.
     */
    @GetMapping("")
    public ResponseEntity<List<CultivationBatchDTO>> getAllCultivationBatches(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get a page of CultivationBatches");
        Page<CultivationBatchDTO> page;
        if (eagerload) {
            page = cultivationBatchService.findAllWithEagerRelationships(pageable);
        } else {
            page = cultivationBatchService.findAll(pageable);
        }
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /cultivation-batches/:id} : get the "id" cultivationBatch.
     *
     * @param id the id of the cultivationBatchDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the cultivationBatchDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<CultivationBatchDTO> getCultivationBatch(@PathVariable("id") Long id) {
        LOG.debug("REST request to get CultivationBatch : {}", id);
        Optional<CultivationBatchDTO> cultivationBatchDTO = cultivationBatchService.findOne(id);
        return ResponseUtil.wrapOrNotFound(cultivationBatchDTO);
    }

    /**
     * {@code DELETE  /cultivation-batches/:id} : delete the "id" cultivationBatch.
     *
     * @param id the id of the cultivationBatchDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCultivationBatch(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete CultivationBatch : {}", id);
        cultivationBatchService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
