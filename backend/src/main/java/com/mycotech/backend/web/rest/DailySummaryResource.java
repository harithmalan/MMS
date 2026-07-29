package com.mycotech.backend.web.rest;

import com.mycotech.backend.repository.DailySummaryRepository;
import com.mycotech.backend.service.DailySummaryService;
import com.mycotech.backend.service.dto.DailySummaryDTO;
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
 * REST controller for managing {@link com.mycotech.backend.domain.DailySummary}.
 */
@RestController
@RequestMapping("/api/daily-summaries")
public class DailySummaryResource {

    private static final Logger LOG = LoggerFactory.getLogger(DailySummaryResource.class);

    private static final String ENTITY_NAME = "dailySummary";

    @Value("${jhipster.clientApp.name:mycotechBackend}")
    private String applicationName;

    private final DailySummaryService dailySummaryService;

    private final DailySummaryRepository dailySummaryRepository;

    public DailySummaryResource(DailySummaryService dailySummaryService, DailySummaryRepository dailySummaryRepository) {
        this.dailySummaryService = dailySummaryService;
        this.dailySummaryRepository = dailySummaryRepository;
    }

    /**
     * {@code POST  /daily-summaries} : Create a new dailySummary.
     *
     * @param dailySummaryDTO the dailySummaryDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new dailySummaryDTO, or with status {@code 400 (Bad Request)} if the dailySummary has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<DailySummaryDTO> createDailySummary(@Valid @RequestBody DailySummaryDTO dailySummaryDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save DailySummary : {}", dailySummaryDTO);
        if (dailySummaryDTO.getId() != null) {
            throw new BadRequestAlertException("A new dailySummary cannot already have an ID", ENTITY_NAME, "idexists");
        }
        dailySummaryDTO = dailySummaryService.save(dailySummaryDTO);
        return ResponseEntity.created(new URI("/api/daily-summaries/" + dailySummaryDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, dailySummaryDTO.getId().toString()))
            .body(dailySummaryDTO);
    }

    /**
     * {@code PUT  /daily-summaries/:id} : Updates an existing dailySummary.
     *
     * @param id the id of the dailySummaryDTO to save.
     * @param dailySummaryDTO the dailySummaryDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated dailySummaryDTO,
     * or with status {@code 400 (Bad Request)} if the dailySummaryDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the dailySummaryDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<DailySummaryDTO> updateDailySummary(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody DailySummaryDTO dailySummaryDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update DailySummary : {}, {}", id, dailySummaryDTO);
        if (dailySummaryDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, dailySummaryDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!dailySummaryRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        dailySummaryDTO = dailySummaryService.update(dailySummaryDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, dailySummaryDTO.getId().toString()))
            .body(dailySummaryDTO);
    }

    /**
     * {@code PATCH  /daily-summaries/:id} : Partial updates given fields of an existing dailySummary, field will ignore if it is null
     *
     * @param id the id of the dailySummaryDTO to save.
     * @param dailySummaryDTO the dailySummaryDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated dailySummaryDTO,
     * or with status {@code 400 (Bad Request)} if the dailySummaryDTO is not valid,
     * or with status {@code 404 (Not Found)} if the dailySummaryDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the dailySummaryDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<DailySummaryDTO> partialUpdateDailySummary(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody DailySummaryDTO dailySummaryDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update DailySummary partially : {}, {}", id, dailySummaryDTO);
        if (dailySummaryDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, dailySummaryDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!dailySummaryRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<DailySummaryDTO> result = dailySummaryService.partialUpdate(dailySummaryDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, dailySummaryDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /daily-summaries} : get all the Daily Summaries.
     *
     * @param pageable the pagination information.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Daily Summaries in body.
     */
    @GetMapping("")
    public ResponseEntity<List<DailySummaryDTO>> getAllDailySummaries(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get a page of DailySummaries");
        Page<DailySummaryDTO> page;
        if (eagerload) {
            page = dailySummaryService.findAllWithEagerRelationships(pageable);
        } else {
            page = dailySummaryService.findAll(pageable);
        }
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /daily-summaries/:id} : get the "id" dailySummary.
     *
     * @param id the id of the dailySummaryDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the dailySummaryDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<DailySummaryDTO> getDailySummary(@PathVariable("id") Long id) {
        LOG.debug("REST request to get DailySummary : {}", id);
        Optional<DailySummaryDTO> dailySummaryDTO = dailySummaryService.findOne(id);
        return ResponseUtil.wrapOrNotFound(dailySummaryDTO);
    }

    /**
     * {@code DELETE  /daily-summaries/:id} : delete the "id" dailySummary.
     *
     * @param id the id of the dailySummaryDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDailySummary(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete DailySummary : {}", id);
        dailySummaryService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
